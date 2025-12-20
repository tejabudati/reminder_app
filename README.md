added the .jar file.
download the jar file run it from cmd in win.
in cmd> select location drive> cd folder_name> java -jar reminder_app.jar> application runs in cmd 🙂



# ⏰ Smart Reminder Console App (Core Java)

A fully functional reminder/alert system built **completely in Core Java** using  
Java Collections, Java Time API, Multi-Threading, File I/O, and an Event Scheduler.

This project works as a **console-based productivity tool** that allows users to:
- Create reminders (with category, time, description, frequency, etc.)
- Use **12-hour or 24-hour time format**
- Trigger audible alerts when a reminder is due
- Auto-save reminders to a file and load them on startup
- Search, filter, and manage reminders interactively
- Run background checks using a scheduler (every minute)

---

## 🚀 Features

### ✔ Add reminders
- Title  
- Category  
- Time (supports 12H / 24H)
- Frequency  
- Description  

### ✔ Manage reminders
- Mark reminders as completed  
- Delete reminders  
- Search reminders  
- View all / pending reminders  

### ✔ Real-time alert system
- Runs a **background scheduler** with `ScheduledExecutorService`
- Checks reminders every **60 seconds**
- Triggers a **beep / audio tone** and prints alert block
- Uses system timezone automatically

### ✔ Time Format Toggle (12H / 24H)
- User can switch between formats
- Input validation ensures the correct format
- Internally always normalized to **24-hour system** for comparison & persistence

### ✔ Persistent Storage (File-based)
- Automatically loads reminders on startup
- Saves all reminders to `reminders.txt` on exit
- Custom plain-text format:  
  `id|completed|time|category|frequency|title|description`

---

## 🧠 Tech Stack & Concepts Used

### **Core Java**
- OOP (encapsulation, separation of concerns)
- Java Collections (`List`, `ArrayList`)
- Java Time (`LocalTime`, `DateTimeFormatter`)
- Java I/O (`BufferedReader`, `BufferedWriter`, `File`)
- Multithreading (`ScheduledExecutorService`)
- Exception Handling
- Enums for type-safe configurations

### **Design Concepts**
- Model–Manager–Main architecture  
- Background workers  
- Data normalisation  
- Defensive coding (input validation)

---

## 🗂 Project Structure

```

src/
└── reminder_app/
├── Main.java
├── Reminder.java
├── ReminderManager.java
├── TimeFormat.java
└── reminders.txt (auto-created)

````

---

## 🏃 How to Run

### **Compile**
```bash
javac reminder_app/*.java
````

### **Run**

```bash
java reminder_app.Main
```

### **Output example**

```
=== Smart Reminder App ===
Time Format: 24-Hour
1) Add Reminder
2) Delete Reminder
3) Complete Reminder
4) View All Reminders
5) View Pending Reminders
6) Search Reminder
7) Change Time Format
8) Exit
```

---

## 🔔 How Alerts Work

* Scheduler checks time every **60 seconds**
* If the reminder time matches the current system time:

  * A beep/tone is played
  * Reminder details are displayed
* App must be **running** for alerts to fire

---

## 📁 Persistence Format (reminders.txt)

Example saved entry:

```
3|0|07:30|Health|Daily|Morning Jog|Go for a 30-minute run.
```

Meaning:

* `3` → id
* `0` → not completed
* `07:30` → reminder time
* `Health` → category
* `Daily` → frequency
* `Morning Jog` → title
* `Go for a 30-minute run.` → description

---

## 🧩 Future Enhancements

These features can significantly increase resume value:

* Add **snooze** (5/10/15 minutes)
* Add **recurring logic** (daily/weekly/monthly)
* Add **data export (JSON)**
* Add **JUnit tests**
* Convert to **GUI (JavaFX)** or **REST API (Spring Boot)**
* Add **analytics dashboard** (daily habits, completion rates)

---

## License

This project is free to use and modify.

---
