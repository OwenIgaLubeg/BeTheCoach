let stompClient = null;
const substitutionUpdates = new Map();

function connectWebSocket() {
    const socket = new SockJS('/ws');
    stompClient = Stomp.over(socket);
    
    stompClient.connect({}, function(frame) {
        console.log('Connected to WebSocket');
        
        // Subscribe to match updates
        const matchId = document.getElementById('matchId').value;
        if (matchId) {
            subscribeToMatch(matchId);
        }

        // Subscribe to team updates
        const teamId = document.getElementById('teamId').value;
        if (teamId) {
            subscribeToTeam(teamId);
        }
    });
}

function subscribeToMatch(matchId) {
    stompClient.subscribe('/topic/match/' + matchId, function(message) {
        const update = JSON.parse(message.body);
        handleSubstitutionUpdate(update);
    });
}

function subscribeToTeam(teamId) {
    stompClient.subscribe('/topic/team/' + teamId, function(message) {
        const update = JSON.parse(message.body);
        handleSubstitutionUpdate(update);
    });
}

function handleSubstitutionUpdate(update) {
    const subId = update.substitutionId;
    
    // Update voting progress
    if (update.currentVotes !== undefined) {
        updateVoteDisplay(subId, update);
    }

    // Handle substitution completion
    if (update.isDecided) {
        const card = document.getElementById('sub-' + subId);
        if (card) {
            // Add completion animation
            card.style.animation = 'fadeOut 0.5s ease';
            setTimeout(() => {
                card.remove();
                showCompletionNotification(update);
            }, 500);
        }
    }

    // Handle new substitutions
    if (update.isNew) {
        addNewSubstitution(update);
    }
}

function showCompletionNotification(update) {
    const toast = document.createElement('div');
    toast.className = 'toast';
    toast.setAttribute('role', 'alert');
    toast.setAttribute('aria-live', 'assertive');
    toast.setAttribute('aria-atomic', 'true');
    
    const header = document.createElement('div');
    header.className = 'toast-header';
    header.innerHTML = `
        <strong class="mr-auto">Substitution ${update.isApproved ? 'Approved' : 'Rejected'}</strong>
        <button type="button" class="ml-2 mb-1 close" data-dismiss="toast" aria-label="Close">
            <span aria-hidden="true">&times;</span>
        </button>
    `;

    const body = document.createElement('div');
    body.className = 'toast-body';
    body.textContent = `${update.playerOutName} → ${update.playerInName}`;

    toast.appendChild(header);
    toast.appendChild(body);
    document.getElementById('toastContainer').appendChild(toast);

    $(toast).toast({
        delay: 3000
    }).toast('show');
}

function addNewSubstitution(sub) {
    const template = document.getElementById('substitutionTemplate');
    const newCard = template.content.cloneNode(true);
    
    // Update card content
    newCard.querySelector('.card').id = 'sub-' + sub.id;
    newCard.querySelector('.minute').textContent = sub.minute;
    newCard.querySelector('.player-out').textContent = sub.playerOutName;
    newCard.querySelector('.player-in').textContent = sub.playerInName;
    
    // Initialize vote controls
    const slider = newCard.querySelector('.vote-slider');
    slider.id = 'vote-slider-' + sub.id;
    slider.max = document.getElementById('availableVotes').value;
    
    const voteButtons = newCard.querySelectorAll('.vote-button');
    voteButtons[0].onclick = () => vote(sub.id, true);
    voteButtons[1].onclick = () => vote(sub.id, false);
    
    // Add to active substitutions
    const container = document.getElementById('activeSubstitutions');
    container.insertBefore(newCard, container.firstChild);
    
    // Initialize status checker
    startStatusChecker(sub.id);
    
    // Show notification
    const notification = new Notification('New Substitution Proposal', {
        body: `${sub.playerOutName} → ${sub.playerInName}`,
        icon: '/images/logo.png'
    });
}

// Request notification permission on page load
document.addEventListener('DOMContentLoaded', function() {
    if (Notification.permission !== 'granted') {
        Notification.requestPermission();
    }
    connectWebSocket();
});
