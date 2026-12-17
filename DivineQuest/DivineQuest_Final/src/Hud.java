import java.awt.*;
import java.awt.image.BufferedImage;

public class Hud {

    private Rectangle[] buttons = new Rectangle[3];
    private String[] buttonNames = {"Inventory [TAB]", "Journal [J]", "Missions [K]"};

    public Hud() {
        for (int i = 0; i < 3; i++) {
            buttons[i] = new Rectangle(GamePanel.WIDTH / 2 - 215 + i * 148, 52, 138, 26);
        }
    }

    // returns 0 inventory, 1 journal, 2 missions, -1 none
    public int getButtonAt(int mx, int my) {
        for (int i = 0; i < 3; i++) {
            if (buttons[i].contains(mx, my)) {
                return i;
            }
        }
        return -1;
    }

    public void draw(Graphics2D g, AssetManager assets, int score, int hearts, String areaName, CampusMap campus,
                     double px, double py, Mission activeMission, boolean hints, String prompt) {
        // hearts and score
        Ui.drawPanel(g, 12, 12, 210, 70);
        BufferedImage heart = assets.getImage("ui/heart.png");
        for (int i = 0; i < 3; i++) {
            if (i < hearts && heart != null) {
                g.drawImage(heart, 20 + i * 34, 18, 30, 30, null);
            } else {
                Ui.drawHeartShape(g, 24 + i * 34, 22, 24, new Color(80, 80, 80));
            }
        }
        g.setColor(new Color(250, 210, 90));
        Ui.drawStar(g, 33, 66, 8);
        g.setFont(new Font("SansSerif", Font.BOLD, 18));
        g.setColor(Color.WHITE);
        g.drawString("Score: " + score, 48, 72);

        // location name
        g.setFont(new Font("SansSerif", Font.BOLD, 15));
        int tw = g.getFontMetrics().stringWidth(areaName);
        Ui.drawPanel(g, GamePanel.WIDTH / 2 - tw / 2 - 20, 12, tw + 40, 32);
        g.setColor(Color.WHITE);
        g.drawString(areaName, GamePanel.WIDTH / 2 - tw / 2, 34);

        // buttons
        for (int i = 0; i < 3; i++) {
            g.setColor(new Color(15, 70, 42, 230));
            g.fillRoundRect(buttons[i].x, buttons[i].y, buttons[i].width, buttons[i].height, 10, 10);
            g.setColor(new Color(230, 190, 80));
            g.drawRoundRect(buttons[i].x, buttons[i].y, buttons[i].width, buttons[i].height, 10, 10);
            Ui.drawCentered(g, buttonNames[i], new Font("SansSerif", Font.BOLD, 12),
                    buttons[i].x + buttons[i].width / 2, buttons[i].y + 18, Color.WHITE);
        }

        // mini-map (outside only)
        if (campus != null) {
            BufferedImage mm = campus.getMinimapImage();
            int mmX = GamePanel.WIDTH - 196;
            Ui.drawPanel(g, mmX - 6, 6, mm.getWidth() + 12, mm.getHeight() + 12);
            g.drawImage(mm, mmX, 12, null);
            int dotX = mmX + (int) (px / campus.getWidthPx() * mm.getWidth());
            int dotY = 12 + (int) (py / campus.getHeightPx() * mm.getHeight());
            g.setColor(Color.WHITE);
            g.fillOval(dotX - 5, dotY - 5, 10, 10);
            g.setColor(new Color(220, 40, 40));
            g.fillOval(dotX - 3, dotY - 3, 6, 6);
        }

        // active mission
        Ui.drawPanel(g, 12, GamePanel.HEIGHT - 82, 310, 70);
        g.setFont(new Font("SansSerif", Font.BOLD, 13));
        g.setColor(new Color(250, 210, 90));
        if (activeMission == null) {
            g.drawString("NO ACTIVE MISSION", 26, GamePanel.HEIGHT - 58);
            g.setFont(new Font("SansSerif", Font.PLAIN, 13));
            g.setColor(Color.WHITE);
            g.drawString("Talk to the students with a ! above them.", 26, GamePanel.HEIGHT - 38);
        } else {
            g.drawString("ACTIVE: " + activeMission.getTitle(), 26, GamePanel.HEIGHT - 60);
            g.setFont(new Font("SansSerif", Font.PLAIN, 12));
            g.setColor(Color.WHITE);
            g.drawString(activeMission.getDescription(), 26, GamePanel.HEIGHT - 42);
            g.setColor(new Color(60, 60, 60));
            g.fillRoundRect(26, GamePanel.HEIGHT - 34, 200, 10, 6, 6);
            g.setColor(new Color(80, 190, 100));
            g.fillRoundRect(26, GamePanel.HEIGHT - 34, 200 * activeMission.getProgress() / activeMission.getGoal(), 10, 6, 6);
            g.setColor(Color.WHITE);
            g.drawString(activeMission.getProgress() + "/" + activeMission.getGoal(), 236, GamePanel.HEIGHT - 25);
        }

        // control hints
        if (hints) {
            String hint = "WASD Move  E Interact  M Map  ESC Pause";
            g.setFont(new Font("SansSerif", Font.PLAIN, 12));
            int hw = g.getFontMetrics().stringWidth(hint);
            Ui.drawPanel(g, GamePanel.WIDTH - hw - 32, GamePanel.HEIGHT - 40, hw + 20, 28);
            g.setColor(new Color(220, 230, 220));
            g.drawString(hint, GamePanel.WIDTH - hw - 22, GamePanel.HEIGHT - 21);
        }

        // action prompt
        if (!prompt.equals("")) {
            g.setFont(new Font("SansSerif", Font.BOLD, 16));
            int pw = g.getFontMetrics().stringWidth(prompt);
            Ui.drawPanel(g, GamePanel.WIDTH / 2 - pw / 2 - 16, GamePanel.HEIGHT - 120, pw + 32, 34);
            g.setColor(new Color(250, 210, 90));
            g.drawString(prompt, GamePanel.WIDTH / 2 - pw / 2, GamePanel.HEIGHT - 97);
        }
    }
}
