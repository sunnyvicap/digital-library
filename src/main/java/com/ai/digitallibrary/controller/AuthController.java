package com.ai.digitallibrary.controller;

import com.ai.digitallibrary.dto.AuthResponseDTO;
import com.ai.digitallibrary.dto.SignInRequest;
import com.ai.digitallibrary.dto.SignUpRequest;
import com.ai.digitallibrary.dto.UserResponseDTO;
import com.ai.digitallibrary.service.AuthUserService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/auth")
public class AuthController {

    private final AuthUserService authUserService;

    public AuthController(AuthUserService authUserService) {
        this.authUserService = authUserService;
    }


    @PostMapping("/sign-up")
    public ResponseEntity<AuthResponseDTO> signUp(
            @Valid @RequestBody SignUpRequest signUpRequest
    ) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(authUserService.createUser(signUpRequest));
    }

    @PostMapping("/sign-in")
    public ResponseEntity<AuthResponseDTO> signIn(
            @Valid @RequestBody SignInRequest signInRequest,
            HttpServletRequest request
    ) {
        AuthResponseDTO response = authUserService.signIn(signInRequest);
        HttpSession session = request.getSession(true);
        session.setAttribute("SPRING_SECURITY_CONTEXT", SecurityContextHolder.getContext());

        return ResponseEntity.ok(response);
    }

    @GetMapping("/fetch-user-seession")
    public ResponseEntity<UserResponseDTO> getUserSession(
            @RequestParam(required = false)
            @NotBlank(message = "email-id is blank.")
            @Email(message = "Please provide a valid email-id.")
            String email) {
        return ResponseEntity.status(HttpStatus.OK).body(authUserService.fetchUserSession(email));
    }
}
