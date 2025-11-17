package com.stickers.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.stickers.dto.AuthRequest;
import com.stickers.dto.AuthResponse;
import com.stickers.dto.GoogleAuthRequest;
import com.stickers.entity.User;
import com.stickers.repository.UserRepository;
import com.stickers.util.JwtUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.Random;

@Service
public class AuthService {
    @Autowired
    private UserRepository userRepository;
    
    @Autowired
    private PasswordEncoder passwordEncoder;
    
    @Autowired
    private JwtUtil jwtUtil;
    
    @Value("${google.client.id:}")
    private String googleClientId;
    
    private final ObjectMapper objectMapper = new ObjectMapper();
    
    @Transactional
    public AuthResponse signup(AuthRequest request) {
        if (!request.getPassword().equals(request.getConfirmPassword())) {
            throw new IllegalArgumentException("Passwords do not match");
        }
        
        if (userRepository.existsByEmail(request.getEmail().toLowerCase())) {
            throw new IllegalArgumentException("User with this email already exists");
        }
        
        // Generate username: firstname_randomnumber
        String firstName = request.getName().split(" ")[0].toLowerCase();
        String username;
        Random random = new Random();
        do {
            int randomNumber = 1000 + random.nextInt(9000); // 4-digit random number (1000-9999)
            username = firstName + "_" + randomNumber;
        } while (userRepository.existsByUsername(username));
        
        User user = new User();
        user.setName(request.getName());
        user.setUsername(username);
        user.setEmail(request.getEmail().toLowerCase());
        user.setPassword(passwordEncoder.encode(request.getPassword()));
        user.setProvider("local");
        
        user = userRepository.save(user);
        
        String token = jwtUtil.generateToken(user.getId(), user.getEmail());
        
        AuthResponse.UserDto userDto = new AuthResponse.UserDto(
            user.getId(),
            user.getName(),
            user.getUsername(),
            user.getEmail(),
            user.getProfileImageUrl()
        );
        
        return new AuthResponse("User created successfully", token, userDto);
    }
    
    public AuthResponse login(AuthRequest request) {
        User user = userRepository.findByEmail(request.getEmail().toLowerCase())
            .orElseThrow(() -> new IllegalArgumentException("Invalid email or password"));
        
        // Check if user has a password (not OAuth-only user)
        if (user.getPassword() == null || user.getPassword().isEmpty()) {
            throw new IllegalArgumentException("Please sign in with Google");
        }
        
        if (!passwordEncoder.matches(request.getPassword(), user.getPassword())) {
            throw new IllegalArgumentException("Invalid email or password");
        }
        
        // Check if account is active
        if (user.getIsActive() == null || !user.getIsActive()) {
            throw new IllegalArgumentException("Your account has been disabled. Please contact support for assistance.");
        }
        
        String token = jwtUtil.generateToken(user.getId(), user.getEmail());
        
        AuthResponse.UserDto userDto = new AuthResponse.UserDto(
            user.getId(),
            user.getName(),
            user.getUsername(),
            user.getEmail(),
            user.getProfileImageUrl()
        );
        
        return new AuthResponse("Login successful", token, userDto);
    }
    
    public AuthResponse.UserDto verifyToken(String token) {
        if (!jwtUtil.validateToken(token)) {
            throw new IllegalArgumentException("Invalid or expired token");
        }
        
        Integer userId = jwtUtil.getUserIdFromToken(token);
        User user = userRepository.findById(userId)
            .orElseThrow(() -> new IllegalArgumentException("User not found"));
        
        // Check if account is still active
        if (user.getIsActive() == null || !user.getIsActive()) {
            throw new IllegalArgumentException("Your account has been disabled. Please contact support for assistance.");
        }
        
        return new AuthResponse.UserDto(
            user.getId(),
            user.getName(),
            user.getUsername(),
            user.getEmail(),
            user.getProfileImageUrl()
        );
    }
    
    @Transactional
    public AuthResponse googleAuth(GoogleAuthRequest request) {
        try {
            // Verify Google ID token
            JsonNode googleUserInfo = verifyGoogleToken(request.getCredential());
            
            if (googleUserInfo == null) {
                throw new IllegalArgumentException("Invalid Google token");
            }
            
            String googleId = googleUserInfo.get("sub").asText();
            String email = googleUserInfo.get("email").asText().toLowerCase();
            String name = googleUserInfo.has("name") ? googleUserInfo.get("name").asText() : email.split("@")[0];
            String picture = googleUserInfo.has("picture") ? googleUserInfo.get("picture").asText() : null;
            
            // Check if user exists with this Google ID
            User user = userRepository.findByGoogleId(googleId).orElse(null);
            
            if (user == null) {
                // Check if user exists with this email
                user = userRepository.findByEmail(email).orElse(null);
                
                if (user != null) {
                    // Link Google account to existing user
                    user.setGoogleId(googleId);
                    user.setProvider("google");
                    if (picture != null && user.getProfileImageUrl() == null) {
                        user.setProfileImageUrl(picture);
                    }
                } else {
                    // Create new user
                    String firstName = name.split(" ")[0].toLowerCase();
                    String username;
                    Random random = new Random();
                    do {
                        int randomNumber = 1000 + random.nextInt(9000);
                        username = firstName + "_" + randomNumber;
                    } while (userRepository.existsByUsername(username));
                    
                    user = new User();
                    user.setName(name);
                    user.setUsername(username);
                    user.setEmail(email);
                    user.setGoogleId(googleId);
                    user.setProvider("google");
                    user.setPassword(null); // No password for OAuth users
                    user.setProfileImageUrl(picture);
                }
            } else {
                // Update user info if needed
                if (picture != null && (user.getProfileImageUrl() == null || !user.getProfileImageUrl().equals(picture))) {
                    user.setProfileImageUrl(picture);
                }
                if (name != null && !name.equals(user.getName())) {
                    user.setName(name);
                }
            }
            
            // Check if account is active
            if (user.getIsActive() == null || !user.getIsActive()) {
                throw new IllegalArgumentException("Your account has been disabled. Please contact support for assistance.");
            }
            
            user = userRepository.save(user);
            
            String token = jwtUtil.generateToken(user.getId(), user.getEmail());
            
            AuthResponse.UserDto userDto = new AuthResponse.UserDto(
                user.getId(),
                user.getName(),
                user.getUsername(),
                user.getEmail(),
                user.getProfileImageUrl()
            );
            
            return new AuthResponse("Google authentication successful", token, userDto);
            
        } catch (Exception e) {
            throw new IllegalArgumentException("Google authentication failed: " + e.getMessage());
        }
    }
    
    private JsonNode verifyGoogleToken(String idToken) {
        try {
            // Verify token with Google
            URL url = new URL("https://oauth2.googleapis.com/tokeninfo?id_token=" + idToken);
            HttpURLConnection conn = (HttpURLConnection) url.openConnection();
            conn.setRequestMethod("GET");
            
            int responseCode = conn.getResponseCode();
            if (responseCode != HttpURLConnection.HTTP_OK) {
                return null;
            }
            
            BufferedReader in = new BufferedReader(new InputStreamReader(conn.getInputStream()));
            StringBuilder response = new StringBuilder();
            String inputLine;
            while ((inputLine = in.readLine()) != null) {
                response.append(inputLine);
            }
            in.close();
            
            JsonNode jsonResponse = objectMapper.readTree(response.toString());
            
            // Verify audience (client ID) if configured
            if (googleClientId != null && !googleClientId.isEmpty()) {
                String audience = jsonResponse.has("aud") ? jsonResponse.get("aud").asText() : null;
                if (!googleClientId.equals(audience)) {
                    return null;
                }
            }
            
            return jsonResponse;
            
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }
}

