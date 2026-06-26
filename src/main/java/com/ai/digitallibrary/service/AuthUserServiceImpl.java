package com.ai.digitallibrary.service;

import com.ai.digitallibrary.dto.*;
import com.ai.digitallibrary.exception.NotFoundException;
import com.ai.digitallibrary.exception.UnauthorizedException;
import com.ai.digitallibrary.model.Users;
import com.ai.digitallibrary.repository.UserRepository;
import com.ai.digitallibrary.util.Role;
import lombok.extern.slf4j.Slf4j;
import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.NullUnmarked;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Lazy;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.Objects;

@Slf4j
@Service
public class AuthUserServiceImpl implements UserDetailsService, AuthUserService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    // @Lazy prevents circular dependency: AuthUserServiceImpl -> AuthenticationManager -> SecurityConfig -> AuthUserServiceImpl
    private final AuthenticationManager authenticationManager;

    @Autowired
    public AuthUserServiceImpl(UserRepository userRepository,
                               PasswordEncoder passwordEncoder,
                               @Lazy AuthenticationManager authenticationManager) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.authenticationManager = authenticationManager;
    }

    @Override
    @NullUnmarked
    public UserDetails loadUserByUsername(@NonNull String username) throws UsernameNotFoundException {
        // username is the email (getUsername() returns email in Users entity)
        return userRepository.findByEmail(username)
                .orElseThrow(() -> new UsernameNotFoundException("User not found: " + username));
    }

    @Override
    public AuthResponseDTO signIn(SignInRequest request) {
        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.email(), request.password())
        );
        SecurityContextHolder.getContext().setAuthentication(authentication);
        return AuthResponseDTO.of(getUserByEmail(request.email()));
    }

    @Override
    public AuthResponseDTO createUser(SignUpRequest request) {
        // check for existing user via repository — not loadUserByUsername (which throws)
        if (userRepository.findByEmail(request.email()).isPresent()) {
            throw new RuntimeException("User already exists with email: " + request.email());
        }

        Users user = Users.builder()
                .email(request.email())
                .password(passwordEncoder.encode(request.password()))
                .role(Role.STUDENT)
                .active(true)
                .firstName(request.firstName())
                .lastName(request.lastName())
                .build();

        return AuthResponseDTO.of(userRepository.save(user));
    }

    @Override
    public UserResponseDTO fetchUserSession(String email) {
        Users users = getUserByEmail(email);

        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (Objects.isNull(auth) || !auth.isAuthenticated() || auth instanceof AnonymousAuthenticationToken) {
            throw new UnauthorizedException("Unauthorized access for email: {0}", "getUserSession", email);
        }
        return UserResponseDTO.of(users);
    }


    private Users getUserByEmail(String email) {
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new NotFoundException("User not found with email: {0}" ,"getUserByEmail", email));
    }

}
