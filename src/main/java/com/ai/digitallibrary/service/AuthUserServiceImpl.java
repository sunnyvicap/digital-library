package com.ai.digitallibrary.service;

import com.ai.digitallibrary.dto.*;
import com.ai.digitallibrary.exception.BadRequestException;
import com.ai.digitallibrary.exception.NotFoundException;
import com.ai.digitallibrary.exception.UnauthorizedException;
import com.ai.digitallibrary.model.Users;
import com.ai.digitallibrary.repository.UserRepository;
import com.ai.digitallibrary.security.JwtService;
import com.ai.digitallibrary.util.Role;
import lombok.extern.slf4j.Slf4j;
import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.NullUnmarked;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Lazy;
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
    private final JwtService jwtService;
    private final AuthenticationManager authenticationManager;

    @Autowired
    public AuthUserServiceImpl(UserRepository userRepository,
                               PasswordEncoder passwordEncoder,
                               JwtService jwtService,
                               @Lazy AuthenticationManager authenticationManager) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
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
        Users user = getUserByEmail(request.email());
        return AuthResponseDTO.of(user, jwtService.generateToken(user));
    }

    @Override
    public AuthResponseDTO createUser(SignUpRequest request) {
        // check for existing user via repository — not loadUserByUsername (which throws)
        if (userRepository.findByEmail(request.email()).isPresent()) {
            throw new BadRequestException("User already exists with email: {0}", "email", request.email());
        }

        Users user = Users.builder()
                .email(request.email())
                .password(passwordEncoder.encode(request.password()))
                .role(Role.STUDENT)
                .active(true)
                .firstName(request.firstName())
                .lastName(request.lastName())
                .build();

        Users savedUser = userRepository.save(user);
        return AuthResponseDTO.of(savedUser, jwtService.generateToken(savedUser));
    }

    @Override
    public AuthResponseDTO fetchUserSession(String email) {
        Users user = getUserByEmail(email);

        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (Objects.isNull(auth) || !auth.isAuthenticated() || auth instanceof AnonymousAuthenticationToken) {
            throw new UnauthorizedException("Unauthorized access for email: {0}", "getUserSession", email);
        }
        return AuthResponseDTO.of(user, jwtService.generateToken(user)) ;
    }


    private Users getUserByEmail(String email) {
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new NotFoundException("User not found with email: {0}" ,"getUserByEmail", email));
    }

}
