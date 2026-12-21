package rs.recipes.projectrecipesbackend.service;

import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;
import org.springframework.web.server.ResponseStatusException;
import rs.recipes.projectrecipesbackend.domain.Notification;
import rs.recipes.projectrecipesbackend.domain.User;
import rs.recipes.projectrecipesbackend.domain.enums.NotificationTargetType;
import rs.recipes.projectrecipesbackend.domain.enums.NotificationType;
import rs.recipes.projectrecipesbackend.domain.enums.Role;
import rs.recipes.projectrecipesbackend.dto.NotificationDto;
import rs.recipes.projectrecipesbackend.repository.NotificationRepository;
import rs.recipes.projectrecipesbackend.repository.UserRepository;
import rs.recipes.projectrecipesbackend.websocket.NotificationWebSocketHandler;

import java.util.List;

/** Creates notifications, pushes them in real time and lets each user read and mark their own notifications (US-14). */
@Service
@RequiredArgsConstructor
public class NotificationService {

    private final NotificationRepository notificationRepository;
    private final UserRepository userRepository;
    private final NotificationWebSocketHandler webSocketHandler;

    /** Saves a notification for one user and sends it to their open sessions after the transaction commits. */
    @Transactional
    public void notify(User recipient, NotificationType type, String message,
                       NotificationTargetType targetType, Long targetId) {
        Notification notification = new Notification();
        notification.setRecipient(recipient);
        notification.setType(type);
        notification.setMessage(message);
        notification.setTargetType(targetType);
        notification.setTargetId(targetId);

        NotificationDto dto = toDto(notificationRepository.save(notification));
        String username = recipient.getUsername();
        if (TransactionSynchronizationManager.isSynchronizationActive()) {
            TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
                @Override
                public void afterCommit() {
                    webSocketHandler.sendToUser(username, dto);
                }
            });
        } else {
            webSocketHandler.sendToUser(username, dto);
        }
    }

    /** Saves the same notification for every administrator. */
    @Transactional
    public void notifyAdmins(NotificationType type, String message,
                             NotificationTargetType targetType, Long targetId) {
        userRepository.findByRole(Role.ADMIN)
                .forEach(admin -> notify(admin, type, message, targetType, targetId));
    }

    @Transactional(readOnly = true)
    public List<NotificationDto> getMine(Long userId) {
        return notificationRepository.findByRecipientIdOrderByCreatedAtDesc(userId).stream()
                .map(this::toDto)
                .toList();
    }

    @Transactional(readOnly = true)
    public long countUnread(Long userId) {
        return notificationRepository.countByRecipientIdAndReadFalse(userId);
    }

    /** Marks the user's own notification as read or unread. */
    @Transactional
    public NotificationDto setRead(Long userId, Long notificationId, boolean read) {
        Notification notification = notificationRepository.findByIdAndRecipientId(notificationId, userId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Notification not found."));
        notification.setRead(read);
        return toDto(notification);
    }

    private NotificationDto toDto(Notification n) {
        return new NotificationDto(n.getId(), n.getType(), n.getMessage(), n.isRead(),
                n.getTargetType(), n.getTargetId(), n.getCreatedAt());
    }
}
