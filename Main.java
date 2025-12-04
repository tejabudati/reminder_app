package remainder_app;

import java.util.List;
import java.util.Scanner;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

public class Main {

    public static void main(String[] args) {

        ReminderManager manager = new ReminderManager();
        Scanner scanner = new Scanner(System.in);

        // Load saved reminders
        manager.loadFromFile();

        // Start background scheduler
        ScheduledExecutorService scheduler = Executors.newSingleThreadScheduledExecutor();
        scheduler.scheduleAtFixedRate(() -> {
            manager.checkAndTriggerDueReminders();
        }, 0, 60, TimeUnit.SECONDS);

        boolean running = true;

        while (running) {
            printMenu(manager);
            System.out.print("Choose an option: ");
            String choice = scanner.nextLine().trim();

            switch (choice) {
                case "1":
                    addReminderFlow(manager, scanner);
                    break;
                case "2":
                    deleteReminderFlow(manager, scanner);
                    break;
                case "3":
                    completeReminderFlow(manager, scanner);
                    break;
                case "4":
                    viewAllRemindersFlow(manager);
                    break;
                case "5":
                    viewPendingRemindersFlow(manager);
                    break;
                case "6":
                    searchReminderFlow(manager, scanner);
                    break;
                case "7":
                    changeTimeFormatFlow(manager, scanner);
                    break;
                case "8":
                    manager.saveToFile(); // save before exit
                    System.out.println("Exiting application...");
                    running = false;
                    break;
                default:
                    System.out.println("Invalid option.\n");
            }
        }

        scheduler.shutdownNow();
        scanner.close();
    }

    private static void printMenu(ReminderManager manager) {
        System.out.println("\n=== Smart Reminder App ===");
        System.out.println("Time Format: " +
                (manager.getTimeFormat() == TimeFormat.TWENTY_FOUR_HOUR ? "24-Hour" : "12-Hour"));
        System.out.println("1) Add Reminder");
        System.out.println("2) Delete Reminder");
        System.out.println("3) Complete Reminder");
        System.out.println("4) View All Reminders");
        System.out.println("5) View Pending Reminders");
        System.out.println("6) Search Reminder");
        System.out.println("7) Change Time Format");
        System.out.println("8) Exit");
    }

    private static void addReminderFlow(ReminderManager manager, Scanner scanner) {
        System.out.print("Title: ");
        String title = scanner.nextLine().trim();

        System.out.print("Category: ");
        String category = scanner.nextLine().trim();

        System.out.print("Time (" +
                (manager.getTimeFormat() == TimeFormat.TWENTY_FOUR_HOUR ? "HH:mm" : "hh:mm AM/PM") +
                "): ");
        String timeInput = scanner.nextLine().trim();

        System.out.print("Frequency: ");
        String frequency = scanner.nextLine().trim();

        System.out.print("Description: ");
        String description = scanner.nextLine().trim();

        try {
            Reminder r = manager.addReminder(title, category, timeInput, frequency, description);
            System.out.println("Added: " + r);
        } catch (Exception e) {
            System.out.println("Error: " + e.getMessage());
        }
    }

    private static void deleteReminderFlow(ReminderManager manager, Scanner scanner) {
        System.out.print("Enter ID to delete: ");
        int id = Integer.parseInt(scanner.nextLine());
        if (manager.deleteReminder(id)) {
            System.out.println("Deleted reminder " + id);
        } else {
            System.out.println("Reminder not found.");
        }
    }

    private static void completeReminderFlow(ReminderManager manager, Scanner scanner) {
        System.out.print("Enter ID to complete: ");
        int id = Integer.parseInt(scanner.nextLine());
        if (manager.markReminderCompleted(id)) {
            System.out.println("Reminder marked as complete.");
        } else {
            System.out.println("Reminder not found.");
        }
    }

    private static void viewAllRemindersFlow(ReminderManager manager) {
        List<Reminder> list = manager.getAllReminders();
        if (list.isEmpty()) {
            System.out.println("No reminders.");
            return;
        }
        list.forEach(System.out::println);
    }

    private static void viewPendingRemindersFlow(ReminderManager manager) {
        List<Reminder> list = manager.getPendingReminders();
        if (list.isEmpty()) {
            System.out.println("No pending reminders.");
            return;
        }
        list.forEach(System.out::println);
    }

    private static void searchReminderFlow(ReminderManager manager, Scanner scanner) {
        System.out.print("Keyword: ");
        String keyword = scanner.nextLine().trim();
        List<Reminder> list = manager.searchReminders(keyword);
        if (list.isEmpty()) {
            System.out.println("No results.");
            return;
        }
        list.forEach(System.out::println);
    }

    private static void changeTimeFormatFlow(ReminderManager manager, Scanner scanner) {
        System.out.println("Choose time format:");
        System.out.println("1) 24-Hour");
        System.out.println("2) 12-Hour");
        System.out.print("Choice: ");
        String c = scanner.nextLine().trim();

        if (c.equals("1")) {
            manager.setTimeFormat(TimeFormat.TWENTY_FOUR_HOUR);
            System.out.println("Time format set to 24-Hour.");
        } else if (c.equals("2")) {
            manager.setTimeFormat(TimeFormat.TWELVE_HOUR);
            System.out.println("Time format set to 12-Hour.");
        } else {
            System.out.println("Invalid choice.");
        }
    }
}
