package rs.recipes.projectrecipesbackend.service;

import lombok.RequiredArgsConstructor;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import rs.recipes.projectrecipesbackend.domain.PantryItem;
import rs.recipes.projectrecipesbackend.domain.enums.NotificationTargetType;
import rs.recipes.projectrecipesbackend.domain.enums.NotificationType;
import rs.recipes.projectrecipesbackend.repository.PantryItemRepository;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

/** Reminds users about ingredients that expire within a week (US-10.D). */
@Service
@RequiredArgsConstructor
public class ExpiryReminderService {

    private static final int DAYS_BEFORE_EXPIRY = 7;
    private static final DateTimeFormatter DATE_FORMAT = DateTimeFormatter.ofPattern("dd.MM.yyyy.");

    private final PantryItemRepository pantryItemRepository;
    private final NotificationService notificationService;

    /**
     * Runs once a day (the time is set in application.yaml). It looks at the whole week, not only at
     * the seventh day, so a reminder is not lost if the server was off or the item was added later.
     */
    @Scheduled(cron = "${app.expiry-reminder-cron}")
    @Transactional
    public void sendReminders() {
        LocalDate today = LocalDate.now();
        pantryItemRepository
                .findByExpiryNotifiedFalseAndExpiryDateBetween(today, today.plusDays(DAYS_BEFORE_EXPIRY))
                .forEach(this::remind);
    }

    private void remind(PantryItem item) {
        notificationService.notify(item.getUser(), NotificationType.PANTRY_ITEM_EXPIRING,
                "Your ingredient \"" + item.getIngredient().getName() + "\" expires on "
                        + item.getExpiryDate().format(DATE_FORMAT),
                NotificationTargetType.PANTRY_ITEM, item.getId());
        // Each item is reminded only once.
        item.setExpiryNotified(true);
    }
}
