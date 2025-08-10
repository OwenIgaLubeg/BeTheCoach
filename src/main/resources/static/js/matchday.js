class MatchdayManager {
    constructor() {
        this.stompClient = null;
        this.countdownIntervals = new Map();
    }

    connect() {
        const socket = new SockJS('/ws');
        this.stompClient = Stomp.over(socket);
        
        this.stompClient.connect({}, (frame) => {
            console.log('Connected to WebSocket');
            this.subscribeToUpdates();
        });
    }

    subscribeToUpdates() {
        // Subscribe to team updates
        const teamId = document.getElementById('teamId')?.value;
        if (teamId) {
            this.stompClient.subscribe('/topic/team/' + teamId, (message) => {
                const update = JSON.parse(message.body);
                this.handleTeamUpdate(update);
            });
        }

        // Subscribe to match updates
        const matchId = document.getElementById('matchId')?.value;
        if (matchId) {
            this.stompClient.subscribe('/topic/match/' + matchId, (message) => {
                const update = JSON.parse(message.body);
                this.handleMatchUpdate(update);
            });
        }
    }

    handleTeamUpdate(update) {
        switch (update.type) {
            case 'PLAYER_VOTE':
                this.updatePlayerVotes(update.playerId, update.voteCount);
                break;
            case 'TEAM_FINALIZED':
                this.handleTeamFinalization(update);
                break;
            case 'COACH_ASSIGNMENT':
                this.updateCoaches(update);
                break;
        }
    }

    handleMatchUpdate(update) {
        if (update.type === 'MATCH_STATUS') {
            this.updateMatchStatus(update);
        }
    }

    updatePlayerVotes(playerId, voteCount) {
        const voteElement = document.querySelector(`[data-player-id="${playerId}"] .vote-count span`);
        if (voteElement) {
            voteElement.textContent = voteCount;
            
            // Update progress bars if present
            const progressBar = document.querySelector(`[data-player-id="${playerId}"] .progress-bar`);
            if (progressBar) {
                const maxVotes = parseInt(progressBar.getAttribute('aria-valuemax'));
                const percentage = (voteCount / maxVotes) * 100;
                progressBar.style.width = `${percentage}%`;
                progressBar.setAttribute('aria-valuenow', voteCount);
            }
        }
    }

    handleTeamFinalization(update) {
        // Show notification
        const toast = document.createElement('div');
        toast.className = 'toast';
        toast.setAttribute('role', 'alert');
        toast.innerHTML = `
            <div class="toast-header">
                <strong class="mr-auto">Team Finalized</strong>
                <button type="button" class="ml-2 mb-1 close" data-dismiss="toast">
                    <span aria-hidden="true">&times;</span>
                </button>
            </div>
            <div class="toast-body">
                The team has been finalized based on fan votes!
            </div>
        `;
        document.getElementById('toastContainer').appendChild(toast);
        $(toast).toast({ delay: 5000 }).toast('show');

        // Reload page after a short delay
        setTimeout(() => location.reload(), 2000);
    }

    updateCoaches(update) {
        const headCoachElement = document.getElementById('headCoach');
        const assistantCoachElement = document.getElementById('assistantCoach');

        if (headCoachElement) {
            headCoachElement.querySelector('.coach-name').textContent = update.headCoach;
        }
        if (assistantCoachElement) {
            assistantCoachElement.querySelector('.coach-name').textContent = update.assistantCoach;
        }

        // Show notification
        const toast = document.createElement('div');
        toast.className = 'toast';
        toast.setAttribute('role', 'alert');
        toast.innerHTML = `
            <div class="toast-header">
                <strong class="mr-auto">Coaches Assigned</strong>
                <button type="button" class="ml-2 mb-1 close" data-dismiss="toast">
                    <span aria-hidden="true">&times;</span>
                </button>
            </div>
            <div class="toast-body">
                Congratulations to our quiz winners who will be coaching the team!
            </div>
        `;
        document.getElementById('toastContainer').appendChild(toast);
        $(toast).toast({ delay: 5000 }).toast('show');
    }

    updateMatchStatus(update) {
        const statusElement = document.getElementById('matchStatus');
        if (statusElement) {
            statusElement.textContent = update.status;
            statusElement.className = `badge badge-${update.status.toLowerCase()}`;
        }
    }

    startCountdown(elementId, targetDate, onComplete) {
        if (this.countdownIntervals.has(elementId)) {
            clearInterval(this.countdownIntervals.get(elementId));
        }

        const element = document.getElementById(elementId);
        if (!element) return;

        const updateCountdown = () => {
            const now = new Date().getTime();
            const target = new Date(targetDate).getTime();
            const diff = target - now;

            if (diff <= 0) {
                element.textContent = 'Event Started';
                clearInterval(this.countdownIntervals.get(elementId));
                this.countdownIntervals.delete(elementId);
                if (onComplete) onComplete();
                return;
            }

            const days = Math.floor(diff / (1000 * 60 * 60 * 24));
            const hours = Math.floor((diff % (1000 * 60 * 60 * 24)) / (1000 * 60 * 60));
            const minutes = Math.floor((diff % (1000 * 60 * 60)) / (1000 * 60));
            const seconds = Math.floor((diff % (1000 * 60)) / 1000);

            element.textContent = `${days}d ${hours}h ${minutes}m ${seconds}s`;
        };

        updateCountdown();
        const interval = setInterval(updateCountdown, 1000);
        this.countdownIntervals.set(elementId, interval);
    }

    voteForPlayer(teamId, matchId, playerId) {
        fetch(`/matchday/${teamId}/${matchId}/vote`, {
            method: 'POST',
            headers: {
                'Content-Type': 'application/x-www-form-urlencoded',
            },
            body: `playerId=${playerId}`
        })
        .then(response => {
            if (!response.ok) {
                return response.text().then(error => {
                    throw new Error(error);
                });
            }
            return response.json();
        })
        .then(result => {
            // Show success notification
            const toast = document.createElement('div');
            toast.className = 'toast';
            toast.setAttribute('role', 'alert');
            toast.innerHTML = `
                <div class="toast-header">
                    <strong class="mr-auto">Vote Successful</strong>
                    <button type="button" class="ml-2 mb-1 close" data-dismiss="toast">
                        <span aria-hidden="true">&times;</span>
                    </button>
                </div>
                <div class="toast-body">
                    Your vote has been recorded!
                </div>
            `;
            document.getElementById('toastContainer').appendChild(toast);
            $(toast).toast({ delay: 3000 }).toast('show');
        })
        .catch(error => {
            // Show error notification
            const toast = document.createElement('div');
            toast.className = 'toast';
            toast.setAttribute('role', 'alert');
            toast.innerHTML = `
                <div class="toast-header bg-danger text-white">
                    <strong class="mr-auto">Error</strong>
                    <button type="button" class="ml-2 mb-1 close" data-dismiss="toast">
                        <span aria-hidden="true">&times;</span>
                    </button>
                </div>
                <div class="toast-body">
                    ${error.message}
                </div>
            `;
            document.getElementById('toastContainer').appendChild(toast);
            $(toast).toast({ delay: 5000 }).toast('show');
        });
    }
}

// Initialize on page load
document.addEventListener('DOMContentLoaded', function() {
    const manager = new MatchdayManager();
    manager.connect();
    
    // Make manager available globally
    window.matchdayManager = manager;
    
    // Initialize any countdowns on the page
    const countdowns = document.querySelectorAll('[data-countdown]');
    countdowns.forEach(element => {
        const targetDate = element.getAttribute('data-countdown');
        const onComplete = element.getAttribute('data-countdown-complete');
        manager.startCountdown(element.id, targetDate, 
            onComplete ? new Function(onComplete) : null);
    });
});
