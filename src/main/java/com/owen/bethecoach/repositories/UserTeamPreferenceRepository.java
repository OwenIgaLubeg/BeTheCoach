package com.owen.bethecoach.repositories;

import com.owen.bethecoach.models.User;
import com.owen.bethecoach.models.UserTeamPreference;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface UserTeamPreferenceRepository extends JpaRepository<UserTeamPreference, Long> {
    Optional<UserTeamPreference> findByUser(User user);
}
