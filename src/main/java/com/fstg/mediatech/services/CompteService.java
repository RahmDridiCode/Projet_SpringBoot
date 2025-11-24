package com.fstg.mediatech.services;
import com.fstg.mediatech.entities.Compte;
import com.fstg.mediatech.entities.User;
import com.fstg.mediatech.repositories.CompteRepository;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;
@Service
@AllArgsConstructor
public class CompteService {
    private final CompteRepository compteRepository;

    // Récupérer tous les comptes d'un utilisateur
    public List<Compte> getComptesByUser(User user) {
        return compteRepository.findByUser(user);
    }

    // Ajouter un compte pour un utilisateur
    public Compte ajouterCompte(User user, Compte compte) {
        compte.setUser(user);
        return compteRepository.save(compte);
    }

    // Récupérer un compte par ID
    public Optional<Compte> getCompteById(Long id) {
        return compteRepository.findById(id);
    }

    // Supprimer un compte par ID
    public void supprimerCompte(Long id) {
        compteRepository.deleteById(id);
    }

    // Faire un dépôt
    public boolean depot(Long id, double montantDepot) {
        if (montantDepot <= 0) return false;

        Optional<Compte> optionalCompte = compteRepository.findById(id);
        if(optionalCompte.isPresent()) {
            Compte compte = optionalCompte.get();
            compte.setSolde(compte.getSolde() + montantDepot);
            compteRepository.save(compte);
            return true;
        }
        return false;
    }

    // Faire un retrait
    public boolean retrait(Long id, double montantRetrait) {
        if (montantRetrait <= 0) return false;

        Optional<Compte> optionalCompte = compteRepository.findById(id);
        if(optionalCompte.isPresent()) {
            Compte compte = optionalCompte.get();
            if(compte.getSolde() >= montantRetrait) {
                compte.setSolde(compte.getSolde() - montantRetrait);
                compteRepository.save(compte);
                return true;
            }
        }
        return false;
    }
}

