package com.nova.services;

import com.nova.models.Reminder;
import com.nova.storage.JsonStorage;
import com.nova.storage.ReminderRepository;
import com.nova.utilities.DateTimeUtil;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Path;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ReminderServiceTest {

    @TempDir
    Path tempDir;

    @Test
    void triggersDueRemindersAndSkipsFutureOnes() {
        ReminderRepository repo = new ReminderRepository(new JsonStorage(tempDir));
        Reminder due = new Reminder(
                "Due Now",
                "Check alert",
                LocalDateTime.now().minusMinutes(1).format(DateTimeUtil.INPUT_DATE_TIME)
        );
        Reminder future = new Reminder(
                "Future",
                "Later",
                LocalDateTime.now().plusHours(2).format(DateTimeUtil.INPUT_DATE_TIME)
        );
        repo.save(due);
        repo.save(future);

        List<Reminder> fired = new ArrayList<>();
        ReminderService service = new ReminderService(repo);
        service.setOnReminderDue(fired::add);
        service.checkDueReminders();

        assertEquals(1, fired.size());
        assertEquals("Due Now", fired.get(0).getTitle());
        assertTrue(repo.findById(due.getId()).orElseThrow().isTriggered());

        // Calling again must not double-trigger
        service.checkDueReminders();
        assertEquals(1, fired.size());
    }
}
