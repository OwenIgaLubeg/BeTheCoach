package com.owen.bethecoach.dto;

import com.owen.bethecoach.models.Player;
import lombok.Data;
import java.time.LocalDateTime;

@Data
public class VoteHistoryDTO {
    private Long voteId;
    private String playerName;
    private String teamName;
    private Player.Position position;
    private LocalDateTime votedAt;
    private String formattedDate;
    private Integer matchDay;
    private boolean isActive;
    
    public static VoteHistoryDTO fromVote(com.owen.bethecoach.models.Vote vote) {
        VoteHistoryDTO dto = new VoteHistoryDTO();
        dto.setVoteId(vote.getId());
        dto.setPlayerName(vote.getPlayer().getName());
        dto.setTeamName(vote.getPlayer().getTeam().getName());
        dto.setPosition(vote.getPlayer().getPosition());
        dto.setVotedAt(vote.getCreatedAt());
        dto.setFormattedDate(vote.getCreatedAt().toString()
            .replace("T", " ")
            .substring(0, 16));
        return dto;
    }
}
