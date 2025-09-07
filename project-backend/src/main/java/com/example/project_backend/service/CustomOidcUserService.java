package com.example.project_backend.service;

import com.example.project_backend.model.User;
import com.example.project_backend.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.oauth2.client.oidc.userinfo.OidcUserRequest;
import org.springframework.security.oauth2.client.oidc.userinfo.OidcUserService;
import org.springframework.security.oauth2.core.OAuth2AuthenticationException;
import org.springframework.security.oauth2.core.oidc.user.DefaultOidcUser;
import org.springframework.security.oauth2.core.oidc.user.OidcUser;

import java.time.LocalDate;
import java.util.*;

public class CustomOidcUserService extends OidcUserService {

    @Autowired
    private UserRepository userRepository;

    @Override
    public OidcUser loadUser(OidcUserRequest userRequest) throws OAuth2AuthenticationException {
        System.out.println("=== CustomOidcUserService.loadUser() CALLED ===");

        OidcUser oidcUser = super.loadUser(userRequest);
        System.out.println("Original OIDC User loaded successfully");

        String email = oidcUser.getAttribute("email");
        String name = oidcUser.getAttribute("name");

        System.out.println("Email from OIDC: " + email);
        System.out.println("Name from OIDC: " + name);

        if (email == null) {
            System.out.println("ERROR: Email is null!");
            throw new OAuth2AuthenticationException("Email not found from OAuth2 provider");
        }

        // Debug: Check if MongoDB connection works
        try {
            long userCount = userRepository.count();
            System.out.println("Total users in database: " + userCount);
        } catch (Exception e) {
            System.out.println("ERROR: MongoDB connection failed: " + e.getMessage());
            e.printStackTrace();
        }

        // Retrieve or create user in DB
        User user;
        try {
            Optional<User> existingUser = userRepository.findById(email);
            System.out.println("User exists in DB: " + existingUser.isPresent());

            if (existingUser.isPresent()) {
                user = existingUser.get();
                System.out.println("Found existing user: " + user.getName() + ", isAdmin: " + user.isAdmin());
            } else {
                System.out.println("Creating new user...");
                user = new User(email, name);
                user.setJoinedAt(LocalDate.now());
                user.setAdmin(false); // default: not admin
                user = userRepository.save(user);
                System.out.println("New user created: " + user.getName() + ", isAdmin: " + user.isAdmin());
            }
        } catch (Exception e) {
            System.out.println("ERROR: Database operation failed: " + e.getMessage());
            e.printStackTrace();
            throw new OAuth2AuthenticationException("Database error: " + e.getMessage());
        }

        // Create authorities list
        List<SimpleGrantedAuthority> authorities = new ArrayList<>();

        // Always add USER role
        authorities.add(new SimpleGrantedAuthority("ROLE_USER"));
        System.out.println("Added ROLE_USER");

        // Add ADMIN role if user is admin
        if (user.isAdmin()) {
            authorities.add(new SimpleGrantedAuthority("ROLE_ADMIN"));
            System.out.println("Added ROLE_ADMIN");
        } else {
            System.out.println("User is not admin, skipping ROLE_ADMIN");
        }

        System.out.println("Final authorities: " + authorities);

        // Create a new map with custom attributes
        Map<String, Object> customAttributes = new HashMap<>(oidcUser.getAttributes());
        customAttributes.put("isAdmin", user.isAdmin());
        customAttributes.put("customRoles", authorities.stream().map(auth -> auth.getAuthority()).toList());
        customAttributes.put("userId", user.getId());
        customAttributes.put("debugInfo", "CustomOidcUserService was called successfully");

        System.out.println("Custom attributes added: isAdmin=" + user.isAdmin());
        System.out.println("=== CustomOidcUserService.loadUser() COMPLETED ===");

        // Create a new DefaultOidcUser with custom authorities and attributes
        return new DefaultOidcUser(
                authorities,
                oidcUser.getIdToken(),
                oidcUser.getUserInfo(),
                "email"
        ) {
            @Override
            public Map<String, Object> getAttributes() {
                return customAttributes;
            }
        };
    }
}