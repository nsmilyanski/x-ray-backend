package com.xray.service;

import com.xray.dto.AuthResponse;
import com.xray.dto.LoginRequest;
import com.xray.dto.SignupRequest;
import com.xray.dto.UserDTO;
import com.xray.entity.User;
import com.xray.entity.UserRole;
import com.xray.exception.AuthenticationException;
import com.xray.exception.DuplicateResourceException;
import com.xray.repository.UserRepository;
import io.smallrye.jwt.build.Jwt;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import org.eclipse.microprofile.config.inject.ConfigProperty;
import org.mindrot.jbcrypt.BCrypt;

import java.time.Duration;
import java.time.Instant;
import java.util.Set;

/**
 * Service for handling authentication operations.
 * Manages user login, registration, and JWT token generation.
 */
@ApplicationScoped
public class AuthService {

    @Inject
    UserRepository userRepository;

    @ConfigProperty(name = "app.security.jwt.issuer")
    String jwtIssuer;

    @ConfigProperty(name = "app.security.jwt.expiration")
    Long jwtExpiration;

    @ConfigProperty(name = "app.security.bcrypt.rounds")
    Integer bcryptRounds;

    /**
     * Authenticate user with email and password
     */
    public AuthResponse login(LoginRequest request) {
        User user = userRepository.findByEmail(request.email)
                .orElseThrow(() -> new AuthenticationException("Invalid email or password"));

        if (!user.active) {
            throw new AuthenticationException("User account is deactivated");
        }

        if (user.passwordHash == null || !BCrypt.checkpw(request.password, user.passwordHash)) {
            throw new AuthenticationException("Invalid email or password");
        }

        String token = generateToken(user);
        UserDTO userDTO = UserDTO.from(user);

        return new AuthResponse(token, userDTO, jwtExpiration);
    }

    /**
     * Register a new user
     */
    @Transactional
    public AuthResponse signup(SignupRequest request) {
        // Check if user already exists
        if (userRepository.existsByEmail(request.email)) {
            throw new DuplicateResourceException("User with email " + request.email + " already exists");
        }

        // Create new user
        User user = new User();
        user.email = request.email;
        user.name = request.name;
        user.passwordHash = hashPassword(request.password);
        user.role = request.role != null ? request.role : UserRole.TECHNICIAN;
        user.active = true;

        userRepository.persist(user);

        String token = generateToken(user);
        UserDTO userDTO = UserDTO.from(user);

        return new AuthResponse(token, userDTO, jwtExpiration);
    }

    /**
     * Get current user information from token
     */
    public UserDTO getCurrentUser(String email) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new AuthenticationException("User not found"));

        if (!user.active) {
            throw new AuthenticationException("User account is deactivated");
        }

        return UserDTO.from(user);
    }

    /**
     * Generate JWT token for user
     */
    private String generateToken(User user) {
        Instant now = Instant.now();
        Instant expiry = now.plus(Duration.ofSeconds(jwtExpiration));

        return Jwt.issuer(jwtIssuer)
                .upn(user.email)
                .groups(Set.of(user.role.getRoleName()))
                .claim("userId", user.id)
                .claim("name", user.name)
                .claim("role", user.role.getRoleName())
                .issuedAt(now)
                .expiresAt(expiry)
                .sign();
    }

    /**
     * Hash password using BCrypt
     */
    private String hashPassword(String plainPassword) {
        return BCrypt.hashpw(plainPassword, BCrypt.gensalt(bcryptRounds));
    }

    /**
     * Verify password against hash
     */
    public boolean verifyPassword(String plainPassword, String hashedPassword) {
        return BCrypt.checkpw(plainPassword, hashedPassword);
    }

    /**
     * Update user password
     */
    @Transactional
    public void updatePassword(Long userId, String newPassword) {
        User user = userRepository.findById(userId);
        if (user == null) {
            throw new AuthenticationException("User not found");
        }

        user.passwordHash = hashPassword(newPassword);
        userRepository.persist(user);
    }

    /**
     * Deactivate user account
     */
    @Transactional
    public void deactivateUser(Long userId) {
        User user = userRepository.findById(userId);
        if (user == null) {
            throw new AuthenticationException("User not found");
        }

        user.deactivate();
        userRepository.persist(user);
    }

    /**
     * Activate user account
     */
    @Transactional
    public void activateUser(Long userId) {
        User user = userRepository.findById(userId);
        if (user == null) {
            throw new AuthenticationException("User not found");
        }

        user.activate();
        userRepository.persist(user);
    }

    /**
     * Validate user role for authorization
     */
    public boolean hasRole(String userEmail, UserRole requiredRole) {
        User user = userRepository.findByEmail(userEmail).orElse(null);
        if (user == null || !user.active) {
            return false;
        }

        return user.role == requiredRole || user.role == UserRole.ADMIN;
    }

    /**
     * Check if user can access medical data
     */
    public boolean canAccessMedicalData(String userEmail) {
        User user = userRepository.findByEmail(userEmail).orElse(null);
        if (user == null || !user.active) {
            return false;
        }

        return user.canAccessMedicalData();
    }
}