package com.example.it211ss20bt2.config;

import com.example.it211ss20bt2.entity.Account;
import com.example.it211ss20bt2.entity.Artwork;
import com.example.it211ss20bt2.entity.Role;
import com.example.it211ss20bt2.repository.AccountRepository;
import com.example.it211ss20bt2.repository.ArtworkRepository;
import com.example.it211ss20bt2.repository.RoleRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.util.Set;

@Component
@RequiredArgsConstructor
public class DataInitializer implements CommandLineRunner {

    private final AccountRepository accountRepository;
    private final RoleRepository roleRepository;
    private final ArtworkRepository artworkRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    public void run(String... args) throws Exception {
        Role adminRole = roleRepository.save(Role.builder().roleName("ROLE_ADMIN").build());
        Role artistRole = roleRepository.save(Role.builder().roleName("ROLE_ARTIST").build());

        Account admin = Account.builder()
                .username("admin")
                .password(passwordEncoder.encode("admin123"))
                .roles(Set.of(adminRole))
                .isActive(true)
                .build();
        accountRepository.save(admin);

        Account artist1 = Account.builder()
                .username("artist1")
                .password(passwordEncoder.encode("artist123"))
                .roles(Set.of(artistRole))
                .isActive(true)
                .build();
        accountRepository.save(artist1);

        Account artist2 = Account.builder()
                .username("artist2")
                .password(passwordEncoder.encode("artist123"))
                .roles(Set.of(artistRole))
                .isActive(true)
                .build();
        accountRepository.save(artist2);

        artworkRepository.save(Artwork.builder().title("Admin Art").description("Secret").isPublished(false).owner(admin).build());
        artworkRepository.save(Artwork.builder().title("Public Art 1").description("Public").isPublished(true).owner(artist1).build());
        artworkRepository.save(Artwork.builder().title("Private Art 1").description("Private").isPublished(false).owner(artist1).build());
        artworkRepository.save(Artwork.builder().title("Public Art 2").description("Public").isPublished(true).owner(artist2).build());
        artworkRepository.save(Artwork.builder().title("Private Art 2").description("Private").isPublished(false).owner(artist2).build());
    }
}
