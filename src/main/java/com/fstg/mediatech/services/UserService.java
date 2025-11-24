package com.fstg.mediatech.services;

import com.fstg.mediatech.entities.PasswordResetToken;
import com.fstg.mediatech.entities.User;
import com.fstg.mediatech.repositories.PasswordResetTokenRepository;
import com.fstg.mediatech.repositories.UserRepository;
import lombok.AllArgsConstructor;
import org.apache.logging.log4j.util.Strings;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

@Service
@AllArgsConstructor
public class UserService {

    private final UserRepository userRepository;
    private final PasswordResetTokenRepository passwordResetTokenRepository;
    private final PasswordEncoder passwordEncoder;
    private final EmailService emailService;

    private static final String uploadPath = "uploads/images/";

    // --- User registration ---
    public User registerUser(User user) {
        //user.setRoles(Set.of("ROLE_USER"));
        user.getRoles().add("ROLE_USER");
        user.setPassword(passwordEncoder.encode(user.getPassword()));
        return userRepository.save(user);
    }

    // --- Forgot password ---
    public boolean processForgotPassword(String email) {
        Optional<User> userOptional = userRepository.findByUsername(email);
        if(userOptional.isEmpty()) return false;

        User user = userOptional.get();

        // Generate token
        String token = UUID.randomUUID().toString();

        PasswordResetToken resetToken = new PasswordResetToken();
        resetToken.setToken(token);
        resetToken.setUser(user);
        resetToken.setExpiryDate(LocalDateTime.now().plusMinutes(15));
        passwordResetTokenRepository.save(resetToken);

        // Send email
        emailService.sendPasswordResetEmail(user.getUsername(), token);

        return true;
    }

    // --- Reset password ---
    public String resetPassword(String token, String password, String confirmPassword) {
        if(!password.equals(confirmPassword)) {
            return "Passwords do not match";
        }

        Optional<PasswordResetToken> tokenOptional = passwordResetTokenRepository.findByToken(token);
        if(tokenOptional.isEmpty() || tokenOptional.get().getExpiryDate().isBefore(LocalDateTime.now())) {
            return "Token expired";
        }

        User user = tokenOptional.get().getUser();
        user.setPassword(passwordEncoder.encode(password));
        userRepository.save(user);
        passwordResetTokenRepository.delete(tokenOptional.get());

        return "success";
    }

    // --- Profile update ---
    public User updateProfile(User currentUser, User userForm) throws IOException {
        if(Strings.isNotBlank(userForm.getName())) currentUser.setName(userForm.getName());
        if(Strings.isNotBlank(userForm.getUsername())) currentUser.setUsername(userForm.getUsername());

        MultipartFile imageFile = userForm.getImage();
        if(imageFile != null && !imageFile.isEmpty()) {
            // Delete old image
            if(Strings.isNotBlank(currentUser.getImagePath())) {
                Path oldImagePath = Paths.get(uploadPath, currentUser.getImagePath());
                if(Files.exists(oldImagePath)) Files.delete(oldImagePath);
            }

            String fileName = UUID.randomUUID() + "_" + imageFile.getOriginalFilename();
            Path filePath = Paths.get(uploadPath, fileName);
            Files.copy(imageFile.getInputStream(), filePath);
            currentUser.setImagePath(fileName);
        }

        return userRepository.save(currentUser);
    }

    // --- Get user by username ---
    public Optional<User> findByUsername(String username) {
        return userRepository.findByUsername(username);
    }

}
