package remainder_app;

public class Reminder {

    private int id;
    private String title;
    private String category;
    private String time;        // stored as "HH:mm"
    private String frequency;
    private String description;
    private boolean completed;

    //Reminder Constructor
    public Reminder(int id,
                    String title,
                    String category,
                    String time,
                    String frequency,
                    String description) {

        this.id = id;
        this.title = title;
        this.category = category;
        this.time = time;
        this.frequency = frequency;
        this.description = description;
        this.completed = false;   // default
    }

    public int getId() { return id; }
    public String getTitle() { return title; }
    public String getCategory() { return category; }
    public String getTime() { return time; }
    public String getFrequency() { return frequency; }
    public String getDescription() { return description; }
    public boolean isCompleted() { return completed; }

    public void markCompleted() {
        this.completed = true;
    }

    @Override
    public String toString() {
        String status = completed ? "(x)" : "( )";
        return "[" + id + "] " + status + " " + time
               + " | " + category
               + " | " + title
               + " | " + description;
    }
}
