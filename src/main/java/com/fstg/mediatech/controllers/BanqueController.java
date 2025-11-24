package com.fstg.mediatech.controllers;

import java.security.Principal;
import java.util.List;
import java.util.Optional;

import com.fstg.mediatech.entities.User;
import com.fstg.mediatech.repositories.UserRepository;
import com.fstg.mediatech.services.CompteService;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

import com.fstg.mediatech.repositories.CompteRepository;
import com.fstg.mediatech.entities.Compte;

@Controller
@AllArgsConstructor
public class BanqueController {

	private final CompteService compteService;
	private final UserRepository userRepository;

	@ModelAttribute
	public void addUserToModel(Model model, Principal principal) {
		Optional<User> optionalUser = userRepository.findByUsername(principal.getName());
		optionalUser.ifPresent(user -> model.addAttribute("user", user));
	}

	@RequestMapping("/comptes")
	public String afficher(Model model) {
		User user = (User) model.getAttribute("user");
		List<Compte> comptes = compteService.getComptesByUser(user);
		model.addAttribute("comptes", comptes);
		return "listeComptes";
	}

	@GetMapping("/ajouter")
	public String add(Model model) {
		model.addAttribute("compte", new Compte());
		return "ajouterCompte";
	}

	@PostMapping("/ajouter")
	public String ajouter(Model model, @ModelAttribute Compte compte) {
		User user = (User) model.getAttribute("user");
		compteService.ajouterCompte(user, compte);
		return "redirect:comptes";
	}

	@GetMapping("/details/{id}")
	public String details(@PathVariable("id") Long id, Model model) {
		compteService.getCompteById(id).ifPresent(compte -> model.addAttribute("compte", compte));
		return "detailsCompte";
	}

	@PostMapping("/comptes/{id}/retrait")
	public String retrait(@PathVariable("id") Long id, @RequestParam("montant_retrait") double montantRetrait) {
		compteService.retrait(id, montantRetrait);
		return "redirect:../../comptes";
	}

	@PostMapping("/comptes/{id}/depot")
	public String depot(@PathVariable("id") Long id, @RequestParam("montant_depot") double montantDepot) {
		compteService.depot(id, montantDepot);
		return "redirect:../../comptes";
	}

	@RequestMapping("/")
	public String home() {
		return "index";
	}

	@GetMapping("/supprimer/{id}")
	public String supprimer(@PathVariable("id") Long id) {
		compteService.supprimerCompte(id);
		return "redirect:../comptes";
	}
}