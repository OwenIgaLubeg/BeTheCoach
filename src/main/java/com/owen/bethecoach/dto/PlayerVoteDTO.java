package com.owen.bethecoach.dto;

import com.owen.bethecoach.models.Player;
import lombok.Data;

@Data
public class PlayerVoteDTO {
    private Long id;
    private String name;
    private String teamName;
    private Integer jerseyNumber;
    private Player.Position position;
    private Long voteCount;
    private Double votePercentage;

    public static PlayerVoteDTO fromPlayer(Player player, Long voteCount, Long totalVotes) {
        PlayerVoteDTO dto = new PlayerVoteDTO();
        dto.setId(player.getId());
        dto.setName(player.getName());
        dto.setTeamName(player.getTeam().getName());
        dto.setJerseyNumber(player.getJerseyNumber());
        dto.setPosition(player.getPosition());
        dto.setVoteCount(voteCount);
        dto.setVotePercentage(totalVotes > 0 ? (voteCount.doubleValue() / totalVotes) * 100 : 0);
        return dto;
    }
}
