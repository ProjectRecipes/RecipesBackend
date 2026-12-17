package rs.recipes.projectrecipesbackend.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import rs.recipes.projectrecipesbackend.domain.User;
import rs.recipes.projectrecipesbackend.dto.NotificationDto;
import rs.recipes.projectrecipesbackend.service.NotificationService;

import java.util.List;
import java.util.Map;

/** Notifications of the logged-in user (US-14). */
@RestController
@RequestMapping("/api/notifications")
@RequiredArgsConstructor
public class NotificationController {

    private final NotificationService notificationService;

    @GetMapping
    public List<NotificationDto> getMine(@AuthenticationPrincipal User currentUser) {
        return notificationService.getMine(currentUser.getId());
    }

    @GetMapping("/unread-count")
    public Map<String, Long> countUnread(@AuthenticationPrincipal User currentUser) {
        return Map.of("count", notificationService.countUnread(currentUser.getId()));
    }

    @PutMapping("/{id}/read")
    public NotificationDto markAsRead(@AuthenticationPrincipal User currentUser, @PathVariable Long id) {
        return notificationService.setRead(currentUser.getId(), id, true);
    }

    @PutMapping("/{id}/unread")
    public NotificationDto markAsUnread(@AuthenticationPrincipal User currentUser, @PathVariable Long id) {
        return notificationService.setRead(currentUser.getId(), id, false);
    }
}
