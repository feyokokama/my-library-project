package com.example.project_backend.controller;

import com.example.project_backend.model.PersonalBook;
import com.example.project_backend.model.User;
import com.example.project_backend.model.enums.BookCategory;
import com.example.project_backend.model.enums.BookFormat;
import com.example.project_backend.model.enums.BookLanguage;
import com.example.project_backend.model.enums.BookReadingStatus;
import com.example.project_backend.repository.PersonalBookRepository;
import com.example.project_backend.repository.UserRepository;
import com.example.project_backend.service.PersonalBooksDashboardService;
import com.example.project_backend.util.AuthUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.*;
import java.util.stream.Collectors;
import java.util.Arrays;

@RestController
@RequestMapping("/api/dashboard")
public class PersonalBooksDashboardController {

    private final PersonalBookRepository personalBookRepository;
    private final UserRepository userRepository;
    private final PersonalBooksDashboardService dashboardService;

    @Autowired
    public PersonalBooksDashboardController(PersonalBookRepository personalBookRepository,
                                            UserRepository userRepository,
                                            PersonalBooksDashboardService dashboardService) {
        this.personalBookRepository = personalBookRepository;
        this.userRepository = userRepository;
        this.dashboardService = dashboardService;
    }

    private boolean isNotAuthorizedToViewDashboard(String targetIdentifier) {
        String loggedEmail = AuthUtils.getLoggedUserEmail();
        if (loggedEmail == null) return true;

        // Se o usuário logado está acessando seu próprio dashboard (por email ou nickname)
        Optional<User> selfOpt = userRepository.findById(loggedEmail);
        if (selfOpt.isPresent()) {
            User self = selfOpt.get();
            if (self.getId().equalsIgnoreCase(targetIdentifier) ||
                    self.getNickname().equalsIgnoreCase(targetIdentifier)) {
                return false;
            }
        }

        // Resolve o usuário alvo por email ou nickname
        Optional<User> targetUserOpt = userRepository.findById(targetIdentifier);
        if (targetUserOpt.isEmpty()) {
            targetUserOpt = userRepository.findByNicknameIgnoreCase(targetIdentifier);
        }
        if (targetUserOpt.isEmpty()) return true; // usuário não encontrado

        User targetUser = targetUserOpt.get();

        // Usuário admin sempre pode acessar
        Optional<User> loggedUserOpt = userRepository.findById(loggedEmail);
        if (loggedUserOpt.isPresent() && loggedUserOpt.get().isAdmin()) return false;

        // Permite se o dashboard do alvo estiver visível
        if (targetUser.isDashboardVisible()) return false;

        return true;
    }


    @GetMapping("/{identifier}")
    @PreAuthorize("hasAnyRole('USER', 'ADMIN')")
    public ResponseEntity<?> getDashboard(
            @PathVariable String identifier,
            @RequestParam(required = false) List<BookReadingStatus> status,
            @RequestParam(required = false) List<BookFormat> format,
            @RequestParam(required = false) List<BookLanguage> language,
            @RequestParam(required = false) List<BookCategory> categories,
            @RequestParam(required = false) List<String> authors,
            @RequestParam(required = false) Boolean favorite // <-- new
    ) {
        if (isNotAuthorizedToViewDashboard(identifier)) {
            return ResponseEntity.status(403).body(Map.of("error", "Not authorized to view this dashboard"));
        }

        // Resolve o usuário alvo por email ou nickname
        Optional<User> targetUserOpt = userRepository.findById(identifier);
        if (targetUserOpt.isEmpty()) {
            targetUserOpt = userRepository.findByNicknameIgnoreCase(identifier);
        }
        if (targetUserOpt.isEmpty()) {
            return ResponseEntity.status(404).body(Map.of("error", "User not found"));
        }

        User targetUser = targetUserOpt.get();
        String resolvedIdentifier = targetUser.getId(); // <-- garante que é sempre o email/ID

        Set<BookReadingStatus> statusFilter = status == null ? null : new HashSet<>(status);
        Set<BookFormat> formatFilter = format == null ? null : new HashSet<>(format);
        Set<BookLanguage> languageFilter = language == null ? null : new HashSet<>(language);
        Set<BookCategory> categoryFilter = categories == null ? null : new HashSet<>(categories);
        Set<String> authorFilter = authors == null ? null : new HashSet<>(authors);

        PersonalBooksDashboardService.DashboardStats stats =
                dashboardService.getDashboardStats(
                        resolvedIdentifier,
                        statusFilter,
                        formatFilter,
                        languageFilter,
                        categoryFilter,
                        authorFilter,
                        favorite // <-- pass it
                );

        return ResponseEntity.ok(stats);
    }


    @GetMapping("/global")
    @PreAuthorize("hasAnyRole('USER', 'ADMIN')")
    public ResponseEntity<?> getGlobalDashboard(
            @RequestParam(required = false) List<BookReadingStatus> status,
            @RequestParam(required = false) List<BookFormat> format,
            @RequestParam(required = false) List<BookLanguage> language,
            @RequestParam(required = false) List<BookCategory> categories,
            @RequestParam(required = false) List<String> authors,
            @RequestParam(required = false) Boolean favorite // <-- NEW
    ) {
        PersonalBooksDashboardService.DashboardStats stats =
                dashboardService.getGlobalDashboardStats(
                        status != null ? new HashSet<>(status) : null,
                        format != null ? new HashSet<>(format) : null,
                        language != null ? new HashSet<>(language) : null,
                        categories != null ? new HashSet<>(categories) : null,
                        authors != null ? new HashSet<>(authors) : null,
                        favorite // <-- pass through
                );

        return ResponseEntity.ok(stats);
    }






}

