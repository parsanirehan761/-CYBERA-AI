package com.nova.services;

import com.nova.models.Reminder;
import com.nova.storage.ReminderRepository;
import com.nova.utilities.DateTimeUtil;

import java.time.LocalDateTime;
import java.util.List;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;
import java.util.function.Consumer;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Background scheduler powered by ScheduledExecutorService that checks
 * for due reminders and triggers notifications without blocking the UI thread.
 */
public class ReminderService {

    private static final Logger LOGGER = Logger.getLogger(ReminderService.class.getName());

    private final ReminderRepository repository;
    private ScheduledExecutorService scheduler;
    private Consumer<Reminder> onReminderDue;

    public ReminderService(ReminderRepository repository) {
        this.repository = repository;
    }

    public void setOnReminderDue(Consumer<Reminder> onReminderDue) {
        this.onReminderDue = onReminderDue;
    }

    public synchronized void start() {
        if (scheduler != null && !scheduler.isShutdown()) {
            return;
        }
        scheduler = Executors.newSingleThreadScheduledExecutor(r -> {
            Thread t = new Thread(r, "cybera-reminder-scheduler");
            t.setDaemon(true);
            return t;
        });
        scheduler.scheduleAtFixedRate(this::checkDueReminders, 2, 5, TimeUnit.SECONDS);
    }

    /**
     * Checks all active reminders against the current timestamp.
     * Package/public visibility allows deterministic unit testing.
     */
    public void checkDueReminders() {
        try {
            LocalDateTime now = LocalDateTime.now();
            List<Reminder> active = repository.findActive();
            for (Reminder reminder : active) {
                if (reminder.isTriggered()) {
                    continue;
                }
                LocalDateTime target = DateTimeUtil.parseInputDateTime(reminder.getRemindAt());
                if (target != null && !target.isAfter(now)) {
                    repository.markTriggered(reminder.getId());
                    reminder.setTriggered(true);
                    if (onReminderDue != null) {
                        onReminderDue.accept(reminder);
                    }
                }
            }
        } catch (Exception e) {
            LOGGER.log(Level.WARNING, "Error while checking due reminders", e);
        }
    }

    public synchronized void shutdown() {
        if (scheduler != null) {
            scheduler.shutdownNow();
            scheduler = null;
        }
    }
}
