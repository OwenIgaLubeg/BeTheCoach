package com.owen.bethecoach.repositories;

import com.owen.bethecoach.models.Player;
import com.owen.bethecoach.models.User;
import com.owen.bethecoach.models.Vote;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import java.util.List;

public interface VoteRepository extends JpaRepository<Vote, Long> {
    List<Vote> findByUser(User user);
    
    @Query("SELECT v FROM Vote v WHERE v.user = ?1 AND v.player.position = ?2")
    List<Vote> findByUserAndPlayerPosition(User user, Player.Position position);
    
    @Query("SELECT v.player, COUNT(v) as voteCount FROM Vote v " +
           "WHERE v.player.position = ?1 " +
           "GROUP BY v.player " +
           "ORDER BY voteCount DESC")
    List<Object[]> findTopVotedPlayersByPosition(Player.Position position);
}
