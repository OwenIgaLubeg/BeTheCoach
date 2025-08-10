package com.owen.bethecoach.services;

import com.owen.bethecoach.models.LiveSubstitution;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Service;

@Service
public class WebSocketNotificationService {

    @Autowired
    private SimpMessagingTemplate messagingTemplate;

    public void notifyMatchSubscribers(String matchId, Object payload) {
        messagingTemplate.convertAndSend("/topic/match/" + matchId, payload);
    }

    public void notifyTeamSubscribers(String teamId, Object payload) {
        messagingTemplate.convertAndSend("/topic/team/" + teamId, payload);
    }

    public void notifySubstitutionUpdate(LiveSubstitution substitution, Object payload) {
        // Notify both match and team subscribers
        notifyMatchSubscribers(substitution.getMatchId(), payload);
        notifyTeamSubscribers(substitution.getTeamId(), payload);
    }

    public void notifyError(String userId, String error) {
        messagingTemplate.convertAndSendToUser(
            userId,
            "/queue/errors",
            Map.of("error", error)
        );
    }
}
