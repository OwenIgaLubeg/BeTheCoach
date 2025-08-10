package com.owen.bethecoach.websocket;

import com.owen.bethecoach.models.LiveSubstitution;
import com.owen.bethecoach.services.LiveSubstitutionService;
import lombok.Builder;
import lombok.Data;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.handler.annotation.SendTo;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Controller;

@Controller
public class LiveSubstitutionHandler {

    @Autowired
    private SimpMessagingTemplate messagingTemplate;

    @Autowired
    private LiveSubstitutionService substitutionService;

    @MessageMapping("/substitution.vote")
    @SendTo("/topic/substitution.updates")
    public LiveSubstitutionService.VotingStatus handleVote(VoteMessage message) {
        LiveSubstitutionService.VoteResult result = 
            substitutionService.vote(message.getSubstitutionId(), 
                                   message.getUserId(), 
                                   message.isApprove(), 
                                   message.getVotesToUse());

        // Send match-specific update
        LiveSubstitution sub = substitutionService.getSubstitutionById(message.getSubstitutionId());
        messagingTemplate.convertAndSend("/topic/match/" + sub.getMatchId(), result);
        
        // Send team-specific update
        messagingTemplate.convertAndSend("/topic/team/" + sub.getTeamId(), result);

        return substitutionService.getVotingStatus(message.getSubstitutionId());
    }

    @MessageMapping("/substitution.create")
    public void handleNewSubstitution(LiveSubstitution substitution) {
        LiveSubstitution created = substitutionService.createSubstitution(substitution);
        
        // Notify match subscribers
        messagingTemplate.convertAndSend("/topic/match/" + created.getMatchId(), 
            SubstitutionMessage.builder()
                .substitution(created)
                .isNew(true)
                .build());
        
        // Notify team subscribers
        messagingTemplate.convertAndSend("/topic/team/" + created.getTeamId(), 
            SubstitutionMessage.builder()
                .substitution(created)
                .isNew(true)
                .build());
    }

    @Data
    @Builder
    public static class VoteMessage {
        private Long substitutionId;
        private Long userId;
        private boolean approve;
        private int votesToUse;
    }

    @Data
    @Builder
    public static class SubstitutionMessage {
        private LiveSubstitution substitution;
        private boolean isNew;
        private boolean isDecided;
        private Boolean isApproved;
    }
}
