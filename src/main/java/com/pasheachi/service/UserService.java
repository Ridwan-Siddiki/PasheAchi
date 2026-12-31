package com.pasheachi.service;

import com.pasheachi.form.RegisterForm;
import com.pasheachi.model.Role;
import com.pasheachi.model.User;
import com.pasheachi.repository.UserRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class UserService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public UserService(UserRepository userRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Transactional
    public User registerPartner(RegisterForm form) {
        if (form.getRole() != Role.NGO && form.getRole() != Role.DONOR) {
            throw new IllegalArgumentException("Only NGO or Donor accounts can be registered.");
        }

        if (!form.getPassword().equals(form.getConfirmPassword())) {
            throw new IllegalArgumentException("Passwords do not match.");
        }

        String normalizedEmail = form.getEmail().trim().toLowerCase();
        if (userRepository.findByEmailIgnoreCase(normalizedEmail).isPresent()) {
            throw new IllegalArgumentException("An account with this email already exists.");
        }

        User user = new User(
                normalizedEmail,
                passwordEncoder.encode(form.getPassword()),
                form.getOrganizationName().trim(),
                form.getRole()
        );
        return userRepository.save(user);
    }
}
