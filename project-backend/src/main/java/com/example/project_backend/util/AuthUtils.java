package com.example.project_backend.util;

import com.example.project_backend.model.User;
import com.example.project_backend.repository.UserRepository;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.core.user.OAuth2User;

import java.util.Optional;
import java.util.function.Function;

public class AuthUtils {

    public static String getLoggedUserEmail() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication != null && authentication.getPrincipal() instanceof OAuth2User user) {
            return user.getAttribute("email");
        }
        return null;
    }

    public static String getLoggedUserNickname() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication != null && authentication.getPrincipal() instanceof OAuth2User user) {
            // Tenta pegar o nickname
            String nickname = user.getAttribute("nickname");
            if (nickname != null && !nickname.isBlank()) return nickname;

            // Fallback para username ou email se nickname não existir
            nickname = user.getAttribute("preferred_username");
            if (nickname != null && !nickname.isBlank()) return nickname;
        }
        return null;
    }


    public static boolean userIsAdmin(UserRepository userRepository) {
        String email = getLoggedUserEmail();
        if (email == null) return false;

        return userRepository.findById(email)
                .map(User::isAdmin)
                .orElse(false);
    }

    public static <T> boolean isOwnerOrAdmin(
            String entityId,
            Function<String, Optional<T>> findByIdFunc,
            Function<T, String> getOwnerIdFunc,
            UserRepository userRepository
    ) {
        String currentUserEmail = getLoggedUserEmail();
        if (currentUserEmail == null) return false;

        if (userIsAdmin(userRepository)) return true;

        Optional<T> entityOpt = findByIdFunc.apply(entityId);
        if (entityOpt.isEmpty()) return false;

        String ownerEmail = getOwnerIdFunc.apply(entityOpt.get());
        return ownerEmail != null && ownerEmail.equals(currentUserEmail);
    }

    public static boolean isOwner(String entityOwnerEmail, String currentUserEmail) {
        return entityOwnerEmail != null && entityOwnerEmail.equals(currentUserEmail);
    }

    public static boolean hasRole(String role) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null) return false;

        return authentication.getAuthorities().stream()
                .anyMatch(grantedAuthority -> grantedAuthority.getAuthority().equals("ROLE_" + role));
    }
}
