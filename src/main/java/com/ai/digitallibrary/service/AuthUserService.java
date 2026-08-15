package com.ai.digitallibrary.service;


import com.ai.digitallibrary.dto.SignInRequest;
import com.ai.digitallibrary.dto.SignUpRequest;
import com.ai.digitallibrary.dto.AuthResponseDTO;
import com.ai.digitallibrary.dto.UserResponseDTO;
import com.ai.digitallibrary.model.Users;
import org.springframework.security.core.userdetails.UserDetails;

public interface AuthUserService {

      AuthResponseDTO signIn(SignInRequest authRequest);
      AuthResponseDTO createUser(SignUpRequest authRequest);
      AuthResponseDTO fetchUserSession(String email);
}
