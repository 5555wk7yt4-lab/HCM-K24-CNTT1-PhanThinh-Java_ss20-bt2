package com.example.it211ss20bt2.service;

import com.example.it211ss20bt2.dto.ArtworkDTO;
import com.example.it211ss20bt2.entity.Artwork;
import com.example.it211ss20bt2.repository.ArtworkRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ArtworkService {

    private final ArtworkRepository artworkRepository;

    public List<ArtworkDTO> getAllArtworks() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        String currentUsername = auth.getName();
        
        // Use Stream API to extract roles
        List<String> authorities = auth.getAuthorities().stream()
                .map(a -> a.getAuthority())
                .collect(Collectors.toList());

        List<Artwork> allArtworks = artworkRepository.findAll();

        // Use Stream API to filter and map to DTO
        return allArtworks.stream()
                .filter(artwork -> {
                    if (authorities.contains("ROLE_ADMIN")) {
                        return true; // Admin sees all
                    }
                    if (authorities.contains("ROLE_ARTIST")) {
                        // Artist sees published OR their own
                        return artwork.isPublished() || artwork.getOwner().getUsername().equals(currentUsername);
                    }
                    return artwork.isPublished(); // Others see only published
                })
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    private ArtworkDTO convertToDTO(Artwork artwork) {
        return ArtworkDTO.builder()
                .id(artwork.getId())
                .title(artwork.getTitle())
                .description(artwork.getDescription())
                .isPublished(artwork.isPublished())
                .ownerUsername(artwork.getOwner().getUsername())
                .build();
    }
}
