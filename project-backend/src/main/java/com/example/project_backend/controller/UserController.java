package com.example.project_backend.controller;

import com.example.project_backend.model.User;
import com.example.project_backend.repository.UserRepository;
import com.example.project_backend.util.AuthUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Sort;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

@RestController
@RequestMapping("/api")
public class UserController {

    @Autowired
    private UserRepository userRepository;

    // Método auxiliar para verificar se não é o dono ou admin
    private boolean isNotAuthorized(String targetUserId) {
        return !AuthUtils.isOwnerOrAdmin(
                targetUserId,
                userRepository::findById,
                User::getId,
                userRepository
        );
    }


    @GetMapping("/user")
    public Map<String, Object> getUser(@AuthenticationPrincipal OAuth2User principal) {
        if (principal == null) return Map.of("error", "Not logged in");

        String email = principal.getAttribute("email");
        if (email == null) return Map.of("error", "Email not found");

        String name = principal.getAttribute("name");

        Optional<User> existingUser = userRepository.findById(email);
        if (existingUser.isEmpty()) {
            User newUser = new User(email, name);
            userRepository.save(newUser);
            existingUser = Optional.of(newUser);
        }

        Map<String, Object> attributes = new HashMap<>(principal.getAttributes());

        existingUser.ifPresent(user -> {
            attributes.put("isAdmin", user.isAdmin());
            attributes.put("dashboardVisible", user.isDashboardVisible());
            if (user.getJoinedAt() != null) {
                attributes.put("joinedAt", user.getJoinedAt().toString());
            }
        });

        return attributes;
    }

    @GetMapping({"/user-info", "/user-info/{identifier}"})
    @PreAuthorize("hasAnyRole('USER', 'ADMIN')")
    public ResponseEntity<?> getUserInfo(
            @PathVariable(value = "identifier", required = false) String identifier,
            Authentication authentication
    ) {
        String loggedEmail = AuthUtils.getLoggedUserEmail();
        if (loggedEmail == null) {
            return ResponseEntity.status(401).body(Map.of("error", "Not logged in"));
        }

        // Se não passar identifier → retorna info do próprio usuário
        User targetUser;
        if (identifier == null || identifier.isBlank()) {
            targetUser = userRepository.findById(loggedEmail)
                    .orElseThrow(() -> new RuntimeException("Logged user not found"));
        } else {
            // Procura pelo identifier: primeiro tenta email, depois nickname
            Optional<User> byEmail = userRepository.findById(identifier);
            Optional<User> byNickname = userRepository.findByNicknameIgnoreCase(identifier);
            if (byEmail.isPresent()) {
                targetUser = byEmail.get();
            } else if (byNickname.isPresent()) {
                targetUser = byNickname.get();
            } else {
                return ResponseEntity.status(404).body(Map.of("error", "User not found"));
            }
        }

        // Se profileVisible == false e não for dono ou admin, bloqueia
        if (!targetUser.isProfileVisible() && !AuthUtils.isOwnerOrAdmin(
                targetUser.getId(),
                userRepository::findById,
                User::getId,
                userRepository
        )) {
            return ResponseEntity.status(403).body(Map.of("error", "Profile not visible"));
        }

        // Monta o response
        Map<String, Object> response = new HashMap<>();
        response.put("email", targetUser.getId());
        response.put("name", targetUser.getName());
        response.put("nickname", targetUser.getNickname());
        response.put("isAdmin", targetUser.isAdmin());
        response.put("dashboardVisible", targetUser.isDashboardVisible());
        response.put("booksVisible", targetUser.isBooksVisible());
        response.put("profileVisible", targetUser.isProfileVisible());
        response.put("joinedAt", targetUser.getJoinedAt() != null ? targetUser.getJoinedAt().toString() : null);

        return ResponseEntity.ok(response);
    }

    // No UserController
    @GetMapping("/user-info/me")
    @PreAuthorize("hasAnyRole('USER', 'ADMIN')")
    public ResponseEntity<?> getCurrentUser() {
        String loggedEmail = AuthUtils.getLoggedUserEmail();
        if (loggedEmail == null) {
            return ResponseEntity.status(401).body(Map.of("error", "Not logged in"));
        }

        Optional<User> userOpt = userRepository.findById(loggedEmail);
        if (userOpt.isEmpty()) {
            return ResponseEntity.status(404).body(Map.of("error", "User not found"));
        }

        User user = userOpt.get();

        Map<String, Object> response = new HashMap<>();
        response.put("email", user.getId());
        response.put("name", user.getName());
        response.put("nickname", user.getNickname());
        response.put("isAdmin", user.isAdmin());
        response.put("dashboardVisible", user.isDashboardVisible());
        response.put("booksVisible", user.isBooksVisible());
        response.put("profileVisible", user.isProfileVisible());
        response.put("joinedAt", user.getJoinedAt() != null ? user.getJoinedAt().toString() : null);

        return ResponseEntity.ok(response);
    }

    @GetMapping("/users")
    @PreAuthorize("hasAnyRole('USER', 'ADMIN')")
    public ResponseEntity<?> getAllUsers(
            @RequestParam(defaultValue = "joinedAt") String sortBy,
            @RequestParam(defaultValue = "asc") String direction
    ) {
        Sort.Direction sortDirection = direction.equalsIgnoreCase("desc") ? Sort.Direction.DESC : Sort.Direction.ASC;

        var users = userRepository.findAll(Sort.by(sortDirection, sortBy))
                .stream()
                .map(user -> {
                    Map<String, Object> u = new HashMap<>();
                    u.put("email", user.getId());
                    u.put("nickname", user.getNickname());
                    u.put("joinedAt", user.getJoinedAt() != null ? user.getJoinedAt().toString() : null);
                    return u;
                })
                .toList();

        return ResponseEntity.ok(users);
    }


    @PatchMapping("/user/settings")
    public ResponseEntity<?> updateUserSettings(
            @RequestParam(required = false) Boolean dashboardVisible,
            @RequestParam(required = false) Boolean booksVisible,
            @RequestParam(required = false) Boolean profileVisible,
            @RequestParam(required = false) String nickname,
            @RequestParam(required = false) String userId
    ) {
        String loggedEmail = AuthUtils.getLoggedUserEmail();
        if (loggedEmail == null) {
            return ResponseEntity.status(401).body(Map.of("error", "Not logged in"));
        }

        String targetUserId = (userId != null) ? userId : loggedEmail;

        if (isNotAuthorized(targetUserId)) {
            return ResponseEntity.status(403).body(Map.of("error", "Not authorized"));
        }

        Optional<User> userOpt = userRepository.findById(targetUserId);
        if (userOpt.isEmpty()) {
            return ResponseEntity.status(404).body(Map.of("error", "User not found"));
        }

        User user = userOpt.get();
        boolean hasUpdates = false;

        // Update fields
        if (dashboardVisible != null) {
            user.setDashboardVisible(dashboardVisible);
            hasUpdates = true;
        }
        if (booksVisible != null) {
            user.setBooksVisible(booksVisible);
            hasUpdates = true;
        }
        if (profileVisible != null) {
            user.setProfileVisible(profileVisible);
            hasUpdates = true;
        }
        if (nickname != null) {
            // Validate nickname length
            if (nickname.length() < 1 || nickname.length() > 30) {
                return ResponseEntity.badRequest().body(Map.of("error", "Nickname must be between 1 and 30 characters"));
            }

            // Validate nickname characters - only letters, numbers, underscore, and hyphen
            if (!nickname.matches("[A-Za-z0-9_-]+")) {
                return ResponseEntity.badRequest().body(Map.of(
                        "error", "Nickname can only contain letters, numbers, underscores, and hyphens"
                ));
            }

            // Check if nickname is already taken by another user
            Optional<User> existingNickname = userRepository.findByNicknameIgnoreCase(nickname);
            if (existingNickname.isPresent() && !existingNickname.get().getId().equals(targetUserId)) {
                return ResponseEntity.status(409).body(Map.of("error", "Nickname already taken"));
            }

            // If all validations pass, update the nickname
            user.setNickname(nickname);
            hasUpdates = true;
        }

        if (!hasUpdates) {
            return ResponseEntity.badRequest().body(Map.of("error", "No valid parameters provided for update"));
        }

        userRepository.save(user);

        // Return the complete updated user object
        return ResponseEntity.ok(user);
    }


    // Toggle dashboard visibility
    @PatchMapping("/user/dashboard-visibility")
    @PreAuthorize("hasAnyRole('USER', 'ADMIN')")
    public ResponseEntity<?> updateDashboardVisibility(
            @RequestParam boolean visible,
            @RequestParam(required = false) String userId // opcional: admin pode passar outro userId
    ) {
        String loggedEmail = AuthUtils.getLoggedUserEmail();
        if (loggedEmail == null) {
            return ResponseEntity.status(401).body(Map.of("error", "Not logged in"));
        }

        // Se não passar userId → edita o próprio usuário
        String targetUserId = (userId != null) ? userId : loggedEmail;

        // 🔥 Usa o método auxiliar em vez de repetir a lógica
        if (isNotAuthorized(targetUserId)) {
            return ResponseEntity.status(403).body(Map.of("error", "Not authorized"));
        }

        Optional<User> userOpt = userRepository.findById(targetUserId);
        if (userOpt.isEmpty()) {
            return ResponseEntity.status(404).body(Map.of("error", "User not found"));
        }

        User user = userOpt.get();
        user.setDashboardVisible(visible);
        userRepository.save(user);

        return ResponseEntity.ok(Map.of(
                "message", "Dashboard visibility updated",
                "dashboardVisible", user.isDashboardVisible()
        ));
    }

    // Toggle personal books visibility
    @PatchMapping("/user/books-visibility")
    @PreAuthorize("hasAnyRole('USER', 'ADMIN')")
    public ResponseEntity<?> updateBooksVisibility(
            @RequestParam boolean visible,
            @RequestParam(required = false) String userId // admin pode passar outro userId
    ) {
        String loggedEmail = AuthUtils.getLoggedUserEmail();
        if (loggedEmail == null) {
            return ResponseEntity.status(401).body(Map.of("error", "Not logged in"));
        }

        String targetUserId = (userId != null) ? userId : loggedEmail;

        // Só dono ou admin podem alterar
        if (isNotAuthorized(targetUserId)) {
            return ResponseEntity.status(403).body(Map.of("error", "Not authorized"));
        }

        Optional<User> userOpt = userRepository.findById(targetUserId);
        if (userOpt.isEmpty()) {
            return ResponseEntity.status(404).body(Map.of("error", "User not found"));
        }

        User user = userOpt.get();
        user.setBooksVisible(visible);
        userRepository.save(user);

        return ResponseEntity.ok(Map.of(
                "message", "Books visibility updated",
                "booksVisible", user.isBooksVisible()
        ));
    }

    // Toggle profile visibility
    @PatchMapping("/user/profile-visibility")
    @PreAuthorize("hasAnyRole('USER', 'ADMIN')")
    public ResponseEntity<?> updateProfileVisibility(
            @RequestParam boolean visible,
            @RequestParam(required = false) String userId // admin pode passar outro userId
    ) {
        String loggedEmail = AuthUtils.getLoggedUserEmail();
        if (loggedEmail == null) {
            return ResponseEntity.status(401).body(Map.of("error", "Not logged in"));
        }

        String targetUserId = (userId != null) ? userId : loggedEmail;

        // Só dono ou admin podem alterar
        if (isNotAuthorized(targetUserId)) {
            return ResponseEntity.status(403).body(Map.of("error", "Not authorized"));
        }

        Optional<User> userOpt = userRepository.findById(targetUserId);
        if (userOpt.isEmpty()) {
            return ResponseEntity.status(404).body(Map.of("error", "User not found"));
        }

        User user = userOpt.get();
        user.setProfileVisible(visible);
        userRepository.save(user);

        return ResponseEntity.ok(Map.of(
                "message", "Profile visibility updated",
                "profileVisible", user.isProfileVisible()
        ));
    }

    // Update nickname
    @PatchMapping("/profile/nickname")
    @PreAuthorize("hasAnyRole('USER', 'ADMIN')")
    public ResponseEntity<?> updateNickname(
            @RequestParam String nickname,
            @RequestParam(required = false) String userId // opcional: admin pode passar outro userId
    ) {
        String loggedEmail = AuthUtils.getLoggedUserEmail();
        if (loggedEmail == null)
            return ResponseEntity.status(401).body(Map.of("error", "Not logged in"));

        // Se não passar userId → edita o próprio usuário
        String targetUserId = (userId != null) ? userId : loggedEmail;

        // Checa se é o dono ou admin
        if (isNotAuthorized(targetUserId)) {
            return ResponseEntity.status(403).body(Map.of("error", "Not authorized"));
        }

        if (nickname == null || nickname.length() < 1 || nickname.length() > 30) {
            return ResponseEntity.badRequest().body(Map.of("error", "Nickname must be between 1 and 30 characters"));
        }

        // Permitir apenas letras, números, underscore e hífen
        if (!nickname.matches("[A-Za-z0-9_-]+")) {
            return ResponseEntity.badRequest().body(Map.of(
                    "error", "Nickname can only contain letters, numbers, underscores, and hyphens"
            ));
        }

        Optional<User> userOpt = userRepository.findById(targetUserId);
        if (userOpt.isEmpty())
            return ResponseEntity.status(404).body(Map.of("error", "User not found"));

        // Check if nickname is already taken
        Optional<User> existingNickname = userRepository.findByNicknameIgnoreCase(nickname);
        if (existingNickname.isPresent() && !existingNickname.get().getId().equals(targetUserId)) {
            return ResponseEntity.status(409).body(Map.of("error", "Nickname already taken"));
        }

        User user = userOpt.get();
        user.setNickname(nickname);
        userRepository.save(user);

        return ResponseEntity.ok(Map.of(
                "message", "Nickname updated",
                "nickname", user.getNickname()
        ));
    }






    // Test endpoints
    @GetMapping("/user-role")
    @PreAuthorize("hasRole('USER')")
    public ResponseEntity<?> testUserRole() {
        return ResponseEntity.ok(Map.of("message", "You have USER role!"));
    }

    @GetMapping("/admin-role")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<?> testAdminRole() {
        return ResponseEntity.ok(Map.of("message", "You have ADMIN role!"));
    }

    @GetMapping("/any-role")
    @PreAuthorize("hasAnyRole('USER', 'ADMIN')")
    public ResponseEntity<?> testAnyRole() {
        return ResponseEntity.ok(Map.of("message", "You have either USER or ADMIN role!"));
    }




}
