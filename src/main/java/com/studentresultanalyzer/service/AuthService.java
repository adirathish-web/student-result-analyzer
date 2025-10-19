package com.studentresultanalyzer.service;

import com.studentresultanalyzer.model.User;
import com.studentresultanalyzer.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.Map;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class AuthService {
    private final UserRepository userRepository;

    public Optional<User> validateLogin(String username, String password, String role) {
        return userRepository.findByUsername(username)
                .filter(u -> u.getPassword().equals(password))
                .filter(u -> u.getRole().equalsIgnoreCase(role));
    }

    public Map<String, Object> toLoginResponse(User user) {
        return Map.of(
                "id", user.getId(),
                "username", user.getUsername(),
                "role", user.getRole()
        );
    }
}
