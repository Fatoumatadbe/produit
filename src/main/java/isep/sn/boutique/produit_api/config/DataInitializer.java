package isep.sn.boutique.produit_api.config;

import isep.sn.boutique.produit_api.entity.Role;
import isep.sn.boutique.produit_api.entity.Utilisateur;
import isep.sn.boutique.produit_api.repository.RoleRepository;
import isep.sn.boutique.produit_api.repository.UtilisateurRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Set;

@Configuration
@RequiredArgsConstructor
public class DataInitializer {

    private final RoleRepository roleRepository;
    private final UtilisateurRepository utilisateurRepository;
    private final PasswordEncoder passwordEncoder;

    @Bean
    CommandLineRunner initData() {
        return args -> {
            // Créer rôles si absents
            Role clientRole = roleRepository.findByName("ROLE_CLIENT")
                    .orElseGet(() -> roleRepository.save(Role.builder().name("ROLE_CLIENT").build()));
            Role managerRole = roleRepository.findByName("ROLE_MANAGER")
                    .orElseGet(() -> roleRepository.save(Role.builder().name("ROLE_MANAGER").build()));

            // Créer 4 clients si absents
            for (int i = 1; i <= 4; i++) {
                String username = "client" + i;
                if (utilisateurRepository.findByUsername(username).isEmpty()) {
                    Utilisateur client = Utilisateur.builder()
                            .username(username)
                            .password(passwordEncoder.encode("pass" + i)) // mot de passe hashé
                            .roles(Set.of(clientRole))
                            .build();
                    utilisateurRepository.save(client);
                }
            }

            // Créer 1 manager si absent
            if (utilisateurRepository.findByUsername("manager").isEmpty()) {
                Utilisateur manager = Utilisateur.builder()
                        .username("manager")
                        .password(passwordEncoder.encode("managerpass"))
                        .roles(Set.of(managerRole))
                        .build();
                utilisateurRepository.save(manager);
            }
        };
    }
}

