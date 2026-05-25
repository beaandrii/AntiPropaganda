package ua.edu.diploma.service;

import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ua.edu.diploma.domain.entity.User;
import ua.edu.diploma.domain.enums.UserRole;
import ua.edu.diploma.domain.repository.UserRepository;
import ua.edu.diploma.dto.request.LoginRequest;
import ua.edu.diploma.dto.request.RegisterRequest;
import ua.edu.diploma.dto.response.AuthResponse;
import ua.edu.diploma.dto.response.UserResponse;
import ua.edu.diploma.exception.ApiException;
import ua.edu.diploma.mapper.AppMapper;
import ua.edu.diploma.security.JwtService;
import ua.edu.diploma.security.SecurityUtils;
import org.springframework.http.HttpStatus;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;
    private final AppMapper mapper;

    @Transactional
    public AuthResponse register(RegisterRequest request) {
        if (userRepository.existsByEmailIgnoreCase(request.email())) {
            throw new ApiException(HttpStatus.CONFLICT, "Email already registered");
        }

        User user = User.builder()
                .email(request.email().trim().toLowerCase())
                .passwordHash(passwordEncoder.encode(request.password()))
                .fullName(request.fullName().trim())
                .role(UserRole.USER)
                .enabled(true)
                .build();

        userRepository.save(user);
        return buildAuthResponse(user);
    }

    public AuthResponse login(LoginRequest request) {
        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(
                        request.email().trim().toLowerCase(),
                        request.password()
                )
        );

        User user = userRepository.findByEmailIgnoreCase(request.email())
                .orElseThrow(() -> new ApiException(HttpStatus.UNAUTHORIZED, "Invalid credentials"));

        return buildAuthResponse(user);
    }

    @Transactional(readOnly = true)
    public UserResponse me() {
        return mapper.toUserResponse(
                userRepository.findById(SecurityUtils.currentUser().getId())
                        .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "User not found"))
        );
    }

    private AuthResponse buildAuthResponse(User user) {
        String token = jwtService.generateToken(user.getId(), user.getEmail(), user.getRole());
        return new AuthResponse(token, mapper.toUserResponse(user));
    }
}
