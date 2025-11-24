package com.fstg.mediatech.controllers;

import com.fstg.mediatech.entities.PasswordResetToken;
import com.fstg.mediatech.entities.User;
import com.fstg.mediatech.repositories.PasswordResetTokenRepository;
import com.fstg.mediatech.repositories.UserRepository;
import com.fstg.mediatech.services.EmailService;
import com.fstg.mediatech.services.UserService;
import lombok.AllArgsConstructor;
import org.apache.logging.log4j.util.Strings;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.security.Principal;
import java.time.LocalDateTime;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

@Controller
@AllArgsConstructor
public class AuthController {

	private final UserService userService;

	@ModelAttribute
	public void addUserToModel(Model model, Principal principal) {
		if(principal != null) {
			Optional<User> user = userService.findByUsername(principal.getName());
			user.ifPresent(value -> model.addAttribute("user", value));
		}
	}

	@GetMapping("/signup")
	public String showSignUpForm(Model model) {
		model.addAttribute("user", new User());
		return "signup";
	}

	@PostMapping("/register")
	public String registerUser(@ModelAttribute User user) {
		userService.registerUser(user);
		return "redirect:/login";
	}

	@GetMapping("/login")
	public String login() {
		return "login";
	}

	@GetMapping("/forgot-password")
	public String showForgotPasswordForm() {
		return "forgot-password";
	}

	@PostMapping("/forgot-password")
	public String processForgotPassword(@RequestParam String email, RedirectAttributes redirectAttributes) {
		boolean success = userService.processForgotPassword(email);
		if(success) {
			redirectAttributes.addFlashAttribute("message", "A reset link has been sent to your email.");
		} else {
			redirectAttributes.addFlashAttribute("error", "Account not found!");
		}
		return "redirect:/forgot-password";
	}

	@GetMapping("/reset-password")
	public String showResetPasswordForm(@RequestParam String token, Model model) {
		model.addAttribute("token", token);
		return "reset-password";
	}

	@PostMapping("/reset-password")
	public String handlePasswordReset(@RequestParam String token,
									  @RequestParam String password,
									  @RequestParam String confirmPassword,
									  Model model) {
		String result = userService.resetPassword(token, password, confirmPassword);
		if(result.equals("success")) return "redirect:/login";
		model.addAttribute("error", result);
		model.addAttribute("token", token);
		return "reset-password";
	}

	@GetMapping("/profile/edit")
	public String showEditForm() {
		return "edit-profile";
	}

	@PostMapping("/profile/edit")
	public String updateProfile(@ModelAttribute User userForm,
								Principal principal,
								Model model) throws IOException {
		User currentUser = userService.findByUsername(principal.getName()).orElseThrow();
		User updatedUser = userService.updateProfile(currentUser, userForm);
		model.addAttribute("user", updatedUser);
		model.addAttribute("message", "Profile updated!");
		return "edit-profile";
	}
}
