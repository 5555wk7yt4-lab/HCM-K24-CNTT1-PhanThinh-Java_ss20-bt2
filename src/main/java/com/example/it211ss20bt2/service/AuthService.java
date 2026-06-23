package com.example.it211ss20bt2.service;

import com.example.it211ss20bt2.dto.AuthRequest;
import com.example.it211ss20bt2.dto.AuthResponse;
import com.example.it211ss20bt2.entity.Account;
import com.example.it211ss20bt2.entity.Role;
import com.example.it211ss20bt2.entity.TokenSession;
import com.example.it211ss20bt2.repository.AccountRepository;
import com.example.it211ss20bt2.repository.TokenSessionRepository;
import com.example.it211ss20bt2.security.JwtService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final AuthenticationManager authenticationManager;
    private final AccountRepository accountRepository;
    private final TokenSessionRepository tokenSessionRepository;
    private final JwtService jwtService;
    private final UserDetailsService userDetailsService;

    @Transactional
    public AuthResponse authenticate(AuthRequest request) {
        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.getUsername(), request.getPassword())
        );

        Account account = accountRepository.findByUsername(request.getUsername()).orElseThrow();
        UserDetails userDetails = userDetailsService.loadUserByUsername(account.getUsername());

        // Use Stream API to convert Roles to Strings for JWT payload
        List<String> roles = account.getRoles().stream()
                .map(Role::getRoleName)
                .collect(Collectors.toList());

        String jwtToken = jwtService.generateToken(userDetails, roles);
        String refreshToken = jwtService.generateRefreshToken(userDetails);

        saveUserToken(account, refreshToken);

        return AuthResponse.builder()
                .accessToken(jwtToken)
                .refreshToken(refreshToken)
                .build();
    }

    private void saveUserToken(Account account, String refreshToken) {
        TokenSession token = TokenSession.builder()
                .account(account)
                .refreshTokenValue(refreshToken)
                .isExpired(false)
                .isRevoked(false)
                .build();
        tokenSessionRepository.save(token);
    }

    @Transactional
    public AuthResponse refreshToken(String refreshToken) {
        String username = jwtService.extractUsername(refreshToken);
        if (username != null) {
            UserDetails userDetails = userDetailsService.loadUserByUsername(username);
            TokenSession storedToken = tokenSessionRepository.findByRefreshTokenValue(refreshToken)
                    .orElseThrow(() -> new RuntimeException("Refresh token not found"));

            if (jwtService.isTokenValid(refreshToken, userDetails) && !storedToken.isRevoked() && !storedToken.isExpired()) {
                Account account = accountRepository.findByUsername(username).orElseThrow();
                List<String> roles = account.getRoles().stream()
                        .map(Role::getRoleName)
                        .collect(Collectors.toList());

                String accessToken = jwtService.generateToken(userDetails, roles);
                return AuthResponse.builder()
                        .accessToken(accessToken)
                        .refreshToken(refreshToken)
                        .build();
            }
        }
        throw new RuntimeException("Invalid refresh token");
    }

    @Transactional
    public void logout(String username) {
        Account account = accountRepository.findByUsername(username).orElseThrow();
        List<TokenSession> validUserTokens = tokenSessionRepository.findAllByAccount_IdAndIsRevokedFalseAndIsExpiredFalse(account.getId());
        
        // Use Stream API to revoke all tokens
        validUserTokens.stream().forEach(t -> {
            t.setRevoked(true);
            t.setExpired(true);
        });
        tokenSessionRepository.saveAll(validUserTokens);
    }
}
