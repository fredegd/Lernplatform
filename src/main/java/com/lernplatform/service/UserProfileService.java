package com.lernplatform.service;

import com.lernplatform.model.user.UserProfile;
import com.lernplatform.repository.UserProfileRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class UserProfileService {

    private final UserProfileRepository userProfileRepository;

    @Autowired
    public UserProfileService(UserProfileRepository userProfileRepository) {
        this.userProfileRepository = userProfileRepository;
    }

    public UserProfile createUser(UserProfile userProfile) {
        return userProfileRepository.save(userProfile);
    }

    public UserProfile updateUser(UserProfile user) {
        return userProfileRepository.save(user);
    }

    public void deleteUserById(Long id) {
        userProfileRepository.deleteById(id);
    }

    public List<UserProfile> findAll() {
        return userProfileRepository.findAll();
    }


    public Optional<UserProfile> findById(Long id) {
        return userProfileRepository.findById(id);
    }

    public Optional<UserProfile> findByEmail(String email) {
        return userProfileRepository.findByEmail(email);
    }
    public Optional<UserProfile> findByMatrikelNummer(Long matrikelNummer) {
        return this.userProfileRepository.findByMatrikelNummer(matrikelNummer);
    }
}
