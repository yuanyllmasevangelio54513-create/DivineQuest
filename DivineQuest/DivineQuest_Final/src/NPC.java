import java.awt.*;

public class NPC {

    private String name;
    private int x;
    private int y;
    private int missionIndex;
    private CharacterCustomization look;
    private String introText;
    private String reminderText;
    private String doneText;

    public NPC(String name, int col, int row, int missionIndex, CharacterCustomization look,
               String introText, String reminderText, String doneText) {
        this.name = name;
        this.x = col * 32 + 5;
        this.y = row * 32 + 8;
        this.missionIndex = missionIndex;
        this.look = look;
        this.introText = introText;
        this.reminderText = reminderText;
        this.doneText = doneText;
    }

    public String getName() { return name; }
    public int getMissionIndex() { return missionIndex; }
    public String getIntroText() { return introText; }
    public String getReminderText() { return reminderText; }
    public String getDoneText() { return doneText; }
    public CharacterCustomization getLook() { return look; }

    public Rectangle getHitbox() {
        return new Rectangle(x, y, 22, 14);
    }

    public int getSortY() { return y + 14; }

    // marker: 0 none, 1 = new mission (!), 2 = mission active (?)
    public void draw(Graphics2D g, int camX, int camY, int marker, int tick) {
        int bx = x - camX + 11;
        int by = y - camY + 14;
        look.draw(g, bx, by, CharacterCustomization.DOWN, 0, false);

        g.setFont(new Font("SansSerif", Font.BOLD, 11));
        FontMetrics fm = g.getFontMetrics();
        int tw = fm.stringWidth(name);
        g.setColor(new Color(0, 0, 0, 150));
        g.fillRoundRect(bx - tw / 2 - 4, by - 76, tw + 8, 15, 6, 6);
        g.setColor(Color.WHITE);
        g.drawString(name, bx - tw / 2, by - 64);

        if (marker > 0) {
            int bounce = (int) (3 * Math.sin(tick * 0.12));
            g.setColor(new Color(250, 210, 60));
            g.setFont(new Font("SansSerif", Font.BOLD, 22));
            if (marker == 1) {
                g.drawString("!", bx - 3, by - 82 + bounce);
            } else {
                g.drawString("?", bx - 5, by - 82 + bounce);
            }
        }
    }
}
