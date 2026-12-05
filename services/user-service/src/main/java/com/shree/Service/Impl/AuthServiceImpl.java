package com.shree.Service.Impl;

import com.shree.Model.User;
import com.shree.Repository.UserRepository;
import com.shree.Service.AuthService;
import com.shree.Service.CustomUserDetailsService;
import com.shree.config.JwtProvider;
import com.shree.mapper.UserMapper;
import com.shree.payload.DTO.UserDTO;
import com.shree.payload.response.AuthResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class AuthServiceImpl implements AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtProvider jwtProvider;
    private final CustomUserDetailsService customUserDetailsService;

    @Override
    public AuthResponse login(String email, String password) throws Exception {
        Authentication authentication= authenticate(email, password);
        User user = userRepository.findByEmail(email);
        user.setLastLogin(LocalDateTime.now());
        userRepository.save(user);

        String jwt = jwtProvider.generateToken(authentication,user.getId());
        AuthResponse authResponse = new AuthResponse();
        authResponse.setJwt(jwt);
        authResponse.setUser(UserMapper.toDTO(user));
        authResponse.setTitle("Welcome "+ user.getFullName());
        authResponse.setMessage("Login successfully");

        return authResponse;


    }



    @Override
    public AuthResponse signup(UserDTO req) throws Exception {
        User existingUser= userRepository.findByEmail(req.getEmail());
        if(existingUser != null){
            throw new Exception("email already registered");
        }

        User newUser = User.builder()
                .email(req.getEmail())
                .password(passwordEncoder.encode(req.getPassword()))
                .phone(req.getPhone())
                .role(req.getRole())
                .fullName(req.getFullName())
                .lastLogin(LocalDateTime.now())
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .build();

        User savedUser = userRepository.save(newUser);

        // Build the Authentication the same way login() does, via
        // CustomUserDetailsService, so it carries the user's granted
        // authority. The previous 2-arg UsernamePasswordAuthenticationToken
        // (principal, credentials) has no authorities list at all, so
        // JwtProvider.populateAuthorities() produced an empty string and
        // every token issued at signup had an empty "authorities" claim
        // until the user logged out and back in.
        UserDetails userDetails = customUserDetailsService.loadUserByUsername(savedUser.getEmail());
        Authentication authentication = new UsernamePasswordAuthenticationToken(
                userDetails, null, userDetails.getAuthorities());

        String jwt = jwtProvider.generateToken(authentication, savedUser.getId());
        AuthResponse authResponse = new AuthResponse();
        authResponse.setJwt(jwt);
        authResponse.setUser(UserMapper.toDTO(savedUser));
        authResponse.setTitle("Welcome "+ savedUser.getFullName());
        authResponse.setMessage("Registered successfully");
        return authResponse;
    }



    private Authentication authenticate(String email, String password) throws Exception {

        UserDetails userDetails = customUserDetailsService.loadUserByUsername(email);
        if(!passwordEncoder.matches(
                password, userDetails.getPassword()
        ))    {
            throw new Exception("invalid password");
        }
        return new UsernamePasswordAuthenticationToken(userDetails,
                null , userDetails.getAuthorities());
    }
}
