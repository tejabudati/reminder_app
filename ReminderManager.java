package remainder_app;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.time.LocalTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;

public class ReminderManager {

    private List<Reminder> reminders = new ArrayList<>();
    private int nextId = 1;

    // time format preference (toggle)
    private TimeFormat timeFormat = TimeFormat.TWENTY_FOUR_HOUR; // default

    // time formatters
    private static final DateTimeFormatter FORMAT_24 =
            DateTimeFormatter.ofPattern("HH:mm");     // 19:30

    private static final DateTimeFormatter FORMAT_12 =
            DateTimeFormatter.ofPattern("hh:mm a");   // 07:30 PM

    // Persistence file
    private static final String STORAGE_FILE = "reminders.txt";

    public TimeFormat getTimeFormat() {
        return timeFormat;
    }

    public void setTimeFormat(TimeFormat timeFormat) {
        this.timeFormat = timeFormat;
    }

    // To Add a new reminder (for user)
    public Reminder addReminder(String title,
                                String category,
                                String timeInput,
                                String frequency,
                                String description) {

        String normalizedTime = normalizeTo24Hour(timeInput);

        Reminder reminder = new Reminder(nextId, title, category, normalizedTime, frequency, description);
        reminders.add(reminder);
        nextId++;
        return reminder;
    }

    public boolean deleteReminder(int id) {
        return reminders.removeIf(r -> r.getId() == id);
    }

    public boolean markReminderCompleted(int id) {
        for (Reminder r : reminders) {
            if (r.getId() == id) {
                r.markCompleted();
                return true;
            }
        }
        return false;
    }

    public List<Reminder> getAllReminders() {
        return new ArrayList<>(reminders);
    }

    public List<Reminder> getPendingReminders() {
        List<Reminder> pending = new ArrayList<>();
        for (Reminder r : reminders) {
            if (!r.isCompleted()) {
                pending.add(r);
            }
        }
        return pending;
    }

    public List<Reminder> getRemindersByCategory(String category) {
        List<Reminder> filtered = new ArrayList<>();
        if (category == null) return filtered;
        String catLower = category.toLowerCase();
        for (Reminder r : reminders) {
            if (r.getCategory() != null && r.getCategory().toLowerCase().equals(catLower)) {
                filtered.add(r);
            }
        }
        return filtered;
    }

    public List<Reminder> searchReminders(String keyword) {
        List<Reminder> results = new ArrayList<>();
        if (keyword == null || keyword.isEmpty()) {
            return results;
        }

        String lower = keyword.toLowerCase();
        for (Reminder r : reminders) {
            if ((r.getTitle() != null && r.getTitle().toLowerCase().contains(lower))
                    || (r.getDescription() != null && r.getDescription().toLowerCase().contains(lower))
                    || (r.getCategory() != null && r.getCategory().toLowerCase().contains(lower))) {
                results.add(r);
            }
        }
        return results;
    }

    // ----------------- Scheduler / Alert -----------------

    // Called by scheduler to check current time and alert
    public void checkAndTriggerDueReminders() {
        LocalTime now = LocalTime.now(ZoneId.systemDefault());

        for (Reminder r : reminders) {
            if (!r.isCompleted() && isDueNow(r, now)) {
                triggerAlert(r);
            }
        }
    }

    private boolean isDueNow(Reminder reminder, LocalTime now) {
        try {
            LocalTime reminderTime = LocalTime.parse(reminder.getTime(), FORMAT_24);
            return now.getHour() == reminderTime.getHour()
                    && now.getMinute() == reminderTime.getMinute();
        } catch (DateTimeParseException e) {
            return false;
        }
    }

    private void triggerAlert(Reminder reminder) {
        System.out.print("\007"); // terminal beep (may not work in all terminals)
        System.out.println("\n=== REMINDER ALERT ===");
        System.out.println(reminder);
        System.out.println("======================\n");
    }

    // ----------------- Time normalization -----------------

    // Convert user input (according to timeFormat toggle) → "HH:mm"
    private String normalizeTo24Hour(String input) {
        if (input == null) {
            throw new IllegalArgumentException("Time cannot be null");
        }

        input = input.trim().toUpperCase();

        LocalTime time;
        try {
            if (timeFormat == TimeFormat.TWENTY_FOUR_HOUR) {
                // Expect input in HH:mm
                time = LocalTime.parse(input, FORMAT_24);
            } else {
                // Expect input in hh:mm AM/PM
                time = LocalTime.parse(input, FORMAT_12);
            }
        } catch (DateTimeParseException e) {
            if (timeFormat == TimeFormat.TWENTY_FOUR_HOUR) {
                throw new IllegalArgumentException("Invalid time. Use 24-hour format, e.g. 19:30");
            } else {
                throw new IllegalArgumentException("Invalid time. Use 12-hour format, e.g. 07:30 PM");
            }
        }

        // Internally always store in 24-hour "HH:mm"
        return time.format(FORMAT_24);
    }

    // ----------------- Persistence -----------------

    // Load reminders from STORAGE_FILE. If file missing, does nothing.
    public void loadFromFile() {
        File f = new File(STORAGE_FILE);
        if (!f.exists()) return;

        reminders.clear();
        int maxId = 0;
        try (BufferedReader br = new BufferedReader(new FileReader(f))) {
            String line;
            while ((line = br.readLine()) != null) {
                // expected format: id|completed|time|category|frequency|title|description
                String[] parts = line.split("\\|", 7);
                if (parts.length < 7) continue;
                int id = Integer.parseInt(parts[0]);
                boolean completed = "1".equals(parts[1]);
                String time = parts[2];
                String category = parts[3];
                String frequency = parts[4];
                String title = parts[5];
                String description = parts[6];

                Reminder r = new Reminder(id, title, category, time, frequency, description);
                if (completed) r.markCompleted();
                reminders.add(r);
                if (id > maxId) maxId = id;
            }
            nextId = maxId + 1;
        } catch (IOException | NumberFormatException ex) {
            System.out.println("Failed to load reminders: " + ex.getMessage());
        }
    }

    // Save current reminders to STORAGE_FILE (overwrites)
    public void saveToFile() {
        try (BufferedWriter bw = new BufferedWriter(new FileWriter(STORAGE_FILE))) {
            for (Reminder r : reminders) {
                StringBuilder sb = new StringBuilder();
                sb.append(r.getId()).append("|");
                sb.append(r.isCompleted() ? "1" : "0").append("|");
                sb.append(r.getTime()).append("|");
                sb.append((r.getCategory() == null ? "" : r.getCategory().replace("|", " "))).append("|");
                sb.append((r.getFrequency() == null ? "" : r.getFrequency().replace("|", " "))).append("|");
                sb.append((r.getTitle() == null ? "" : r.getTitle().replace("|", " "))).append("|");
                sb.append((r.getDescription() == null ? "" : r.getDescription().replace("|", " ")));
                bw.write(sb.toString());
                bw.newLine();
            }
        } catch (IOException ex) {
            System.out.println("Failed to save reminders: " + ex.getMessage());
        }
    }
}
