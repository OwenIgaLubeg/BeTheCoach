package com.owen.bethecoach.services;

import com.owen.bethecoach.models.User;
import com.owen.bethecoach.repositories.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.Random;

@Service
public class UserService implements UserDetailsService {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Override
    public UserDetails loadUserByUsername(String email) throws UsernameNotFoundException {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new UsernameNotFoundException("User not found with email: " + email));
        
        return org.springframework.security.core.userdetails.User
                .withUsername(user.getEmail())
                .password(user.getPasswordHash())
                .roles(user.getRole().name())
                .disabled(!user.getIsActive())
                .build();
    }

    public User getCurrentUser() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication != null && authentication.getPrincipal() instanceof UserDetails) {
            String email = ((UserDetails) authentication.getPrincipal()).getUsername();
            return userRepository.findByEmail(email).orElse(null);
        }
        return null;
    }

    public Optional<User> findByEmail(String email) {
        return userRepository.findByEmail(email);
    }

    public Optional<User> findByPhoneNumber(String phoneNumber) {
        return userRepository.findByPhoneNumber(phoneNumber);
    }

    public boolean existsByEmail(String email) {
        return userRepository.existsByEmail(email);
    }

    public boolean existsByPhoneNumber(String phoneNumber) {
        return userRepository.existsByPhoneNumber(phoneNumber);
    }

    public User save(User user) {
        return userRepository.save(user);
    }

    public List<User> findAll() {
        return userRepository.findAll();
    }

    public Optional<User> findById(Long id) {
        return userRepository.findById(id);
    }

    public String generateVerificationCode() {
        Random random = new Random();
        return String.format("%06d", random.nextInt(1000000));
    }

    public boolean verifyEmailCode(User user, String code) {
        if (user.getEmailVerificationCode() != null && 
            user.getEmailVerificationCode().equals(code) &&
            user.getVerificationCodeExpiresAt() != null &&
            user.getVerificationCodeExpiresAt().isAfter(LocalDateTime.now())) {
            
            user.setIsEmailVerified(true);
            user.setEmailVerificationCode(null);
            user.setVerificationCodeExpiresAt(null);
            userRepository.save(user);
            return true;
        }
        return false;
    }

    public boolean verifyPhoneCode(User user, String code) {
        if (user.getPhoneVerificationCode() != null && 
            user.getPhoneVerificationCode().equals(code) &&
            user.getVerificationCodeExpiresAt() != null &&
            user.getVerificationCodeExpiresAt().isAfter(LocalDateTime.now())) {
            
            user.setIsPhoneVerified(true);
            user.setPhoneVerificationCode(null);
            user.setVerificationCodeExpiresAt(null);
            userRepository.save(user);
            return true;
        }
        return false;
    }

    public void sendVerificationCode(User user, String type) {
        String code = generateVerificationCode();
        LocalDateTime expiresAt = LocalDateTime.now().plusMinutes(10);

        if ("email".equals(type)) {
            user.setEmailVerificationCode(code);
        } else if ("phone".equals(type)) {
            user.setPhoneVerificationCode(code);
        }
        
        user.setVerificationCodeExpiresAt(expiresAt);
        userRepository.save(user);
        
        // TODO: Implement actual SMS/Email sending
        // For now, we'll just log the code
        System.out.println("Verification code for " + type + ": " + code);
    }

    public void incrementVotesCast(User user) {
        user.setTotalVotesCast(user.getTotalVotesCast() + 1);
        userRepository.save(user);
    }

    public void addQuizPoints(User user, int points) {
        user.setQuizPoints(user.getQuizPoints() + points);
        userRepository.save(user);
    }
} 