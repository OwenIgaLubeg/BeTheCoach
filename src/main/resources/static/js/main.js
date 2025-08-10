// Main JavaScript functionality

document.addEventListener('DOMContentLoaded', function() {
    // Initialize tooltips
    var tooltipTriggerList = [].slice.call(document.querySelectorAll('[data-toggle="tooltip"]'))
    var tooltipList = tooltipTriggerList.map(function (tooltipTriggerEl) {
        return new bootstrap.Tooltip(tooltipTriggerEl)
    });

    // Player selection functionality
    const playerCards = document.querySelectorAll('.player-card');
    playerCards.forEach(card => {
        card.addEventListener('click', function() {
            const position = this.dataset.position;
            const currentSelected = document.querySelector(`.player-card.selected[data-position="${position}"]`);
            
            if (currentSelected) {
                currentSelected.classList.remove('selected');
            }
            this.classList.add('selected');
        });
    });

    // Form validation
    const forms = document.querySelectorAll('.needs-validation');
    forms.forEach(form => {
        form.addEventListener('submit', function(event) {
            if (!form.checkValidity()) {
                event.preventDefault();
                event.stopPropagation();
            }
            form.classList.add('was-validated');
        });
    });

    // Live match updates
    function initializeMatchUpdates() {
        const matchUpdateElement = document.getElementById('match-updates');
        if (matchUpdateElement) {
            // Connect to WebSocket for live updates
            const ws = new WebSocket('ws://localhost:8080/match-updates');
            
            ws.onmessage = function(event) {
                const update = JSON.parse(event.data);
                updateMatchDisplay(update);
            };
        }
    }

    // Quiz timer functionality
    function initializeQuizTimer(duration) {
        let timer = duration;
        const timerDisplay = document.getElementById('quiz-timer');
        
        if (timerDisplay) {
            const interval = setInterval(() => {
                const minutes = parseInt(timer / 60, 10);
                const seconds = parseInt(timer % 60, 10);

                timerDisplay.textContent = minutes + ":" + (seconds < 10 ? "0" : "") + seconds;

                if (--timer < 0) {
                    clearInterval(interval);
                    document.getElementById('quiz-form').submit();
                }
            }, 1000);
        }
    }

    // Initialize features based on current page
    if (document.getElementById('quiz-timer')) {
        initializeQuizTimer(300); // 5 minutes for quiz
    }

    if (document.getElementById('match-updates')) {
        initializeMatchUpdates();
    }
});
