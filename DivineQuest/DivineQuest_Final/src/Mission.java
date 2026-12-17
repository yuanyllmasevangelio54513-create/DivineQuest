public class Mission {

    public static final int NOT_STARTED = 0;
    public static final int ACTIVE = 1;
    public static final int COMPLETE = 2;

    private String title;
    private String description;
    private int goal;
    private int reward;
    private int progress = 0;
    private int state = NOT_STARTED;

    public Mission(String title, String description, int goal, int reward) {
        this.title = title;
        this.description = description;
        this.goal = goal;
        this.reward = reward;
    }

    public String getTitle() { return title; }
    public String getDescription() { return description; }
    public int getGoal() { return goal; }
    public int getReward() { return reward; }
    public int getProgress() { return progress; }
    public int getState() { return state; }

    public void setProgress(int progress) {
        if (progress > goal) {
            progress = goal;
        }
        this.progress = progress;
    }

    public void setState(int state) { this.state = state; }

    public boolean isDone() {
        return progress >= goal;
    }
}
