package com.owen.bethecoach.services;

import com.owen.bethecoach.models.*;
import com.owen.bethecoach.repositories.UserNotificationRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class NotificationService {

    @Autowired
    private UserNotificationRepository notificationRepository;

    @Autowired
    private WebSocketNotificationService webSocketService;

    @Transactional
    public void notifyMatchResult(MatchdayTeam winningTeam, String score) {
        // Notify team's fans
        String title = "Match Result";
        String message = String.format("%s wins! Final score: %s", winningTeam.getTeamId(), score);
        String link = "/matchday/" + winningTeam.getTeamId() + "/" + winningTeam.getMatchId();

        createNotificationForTeamFollowers(
            winningTeam.getTeamId(),
            title,
            message,
            "MATCH_RESULT",
            link,
            "fa-trophy"
        );

        // Special notification for winning coaches
        notifyWinningCoaches(winningTeam);
    }

    @Transactional
    public void notifyWinningCoaches(MatchdayTeam team) {
        // Notify head coach
        createNotification(
            team.getHeadCoach(),
            "Congratulations Head Coach!",
            "Your team has won the match! Great leadership!",
            "COACH_VICTORY",
            "/matchday/" + team.getTeamId() + "/" + team.getMatchId(),
            "fa-award"
        );

        // Notify assistant coach
        createNotification(
            team.getAssistantCoach(),
            "Congratulations Assistant Coach!",
            "Your team has won the match! Excellent support!",
            "COACH_VICTORY",
            "/matchday/" + team.getTeamId() + "/" + team.getMatchId(),
            "fa-award"
        );
    }

    @Transactional
    public void notifyCoachAppointment(MatchdayTeam team) {
        // Notify head coach
        createNotification(
            team.getHeadCoach(),
            "You're the Head Coach!",
            "Congratulations! You've been appointed as Head Coach based on your quiz performance!",
            "COACH_APPOINTMENT",
            "/matchday/" + team.getTeamId() + "/" + team.getMatchId(),
            "fa-user-tie"
        );

        // Notify assistant coach
        createNotification(
            team.getAssistantCoach(),
            "You're the Assistant Coach!",
            "Congratulations! You've been appointed as Assistant Coach based on your quiz performance!",
            "COACH_APPOINTMENT",
            "/matchday/" + team.getTeamId() + "/" + team.getMatchId(),
            "fa-user-tie"
        );

        // Notify team followers
        createNotificationForTeamFollowers(
            team.getTeamId(),
            "New Coaches Appointed",
            String.format("Meet your coaches for the upcoming match: %s (Head) and %s (Assistant)!",
                team.getHeadCoach().getUsername(),
                team.getAssistantCoach().getUsername()),
            "COACH_ANNOUNCEMENT",
            "/matchday/" + team.getTeamId() + "/" + team.getMatchId(),
            "fa-users"
        );
    }

    private void createNotification(User user, String title, String message, String type, String link, String iconClass) {
        UserNotification notification = UserNotification.builder()
            .user(user)
            .title(title)
            .message(message)
            .type(type)
            .link(link)
            .isRead(false)
            .iconClass(iconClass)
            .build();

        notification = notificationRepository.save(notification);

        // Send real-time notification via WebSocket
        webSocketService.notifyUser(user.getId().toString(), 
            Map.of(
                "type", "NEW_NOTIFICATION",
                "notification", notification
            ));
    }

    private void createNotificationForTeamFollowers(String teamId, String title, String message, 
                                                  String type, String link, String iconClass) {
        // In a real application, you would have a way to get team followers
        // For now, we'll just broadcast to all users subscribed to team updates
        webSocketService.notifyTeamSubscribers(teamId, 
            Map.of(
                "type", "TEAM_NOTIFICATION",
                "notification", Map.of(
                    "title", title,
                    "message", message,
                    "type", type,
                    "link", link,
                    "iconClass", iconClass
                )
            ));
    }

    public Page<UserNotification> getUserNotifications(Long userId, Pageable pageable) {
        return notificationRepository.findByUserIdOrderByCreatedAtDesc(userId, pageable);
    }

    public long getUnreadCount(Long userId) {
        return notificationRepository.countByUserIdAndIsReadFalse(userId);
    }

    @Transactional
    public void markAsRead(Long notificationId) {
        notificationRepository.findById(notificationId).ifPresent(notification -> {
            notification.setRead(true);
            notificationRepository.save(notification);
        });
    }

    @Transactional
    public void markAllAsRead(Long userId) {
        notificationRepository.findByUserIdAndIsReadFalse(userId)
            .forEach(notification -> {
                notification.setRead(true);
                notificationRepository.save(notification);
            });
    }
}
