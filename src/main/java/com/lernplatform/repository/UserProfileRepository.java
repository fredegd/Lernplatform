package com.lernplatform.repository;


import com.lernplatform.model.auth.UserRole;
import com.lernplatform.model.user.UserProfile;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface UserProfileRepository extends JpaRepository<UserProfile, Long> {
    Optional<UserProfile> findByEmail(String loggedEmail);

    List<UserProfile> findByRole(UserRole role);
}
