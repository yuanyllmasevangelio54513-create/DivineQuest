import java.awt.*;
import java.awt.event.KeyEvent;
import java.awt.image.BufferedImage;

public class MainMenu {

    public static final int NEW_GAME = 0;
    public static final int CONTINUE = 1;
    public static final int CHARACTER = 2;
    public static final int SETTINGS = 3;
    public static final int EXIT = 4;

    private String[] options = {"New Game", "Continue", "Character Selection", "Settings", "Exit"};
    private Rectangle[] buttons = new Rectangle[5];
    private int selected = 0;
    private int tick = 0;

    public MainMenu() {
        for (int i = 0; i < 5; i++) {
            buttons[i] = new Rectangle(GamePanel.WIDTH / 2 - 140, 300 + i * 58, 280, 46);
        }
    }

    public void update() {
        tick++;
    }

    // returns the chosen option or -1
    public int keyPressed(int code) {
        if (code == KeyEvent.VK_W || code == KeyEvent.VK_UP) {
            selected = selected - 1;
            if (selected < 0) {
                selected = options.length - 1;
            }
        } else if (code == KeyEvent.VK_S || code == KeyEvent.VK_DOWN) {
            selected = selected + 1;
            if (selected >= options.length) {
                selected = 0;
            }
        } else if (code == KeyEvent.VK_ENTER || code == KeyEvent.VK_SPACE) {
            return selected;
        }
        return -1;
    }

    public void mouseMoved(int mx, int my) {
        for (int i = 0; i < buttons.length; i++) {
            if (buttons[i].contains(mx, my)) {
                selected = i;
            }
        }
    }

    public int mouseClicked(int mx, int my) {
        for (int i = 0; i < buttons.length; i++) {
            if (buttons[i].contains(mx, my)) {
                return i;
            }
        }
        return -1;
    }

    public void draw(Graphics2D g, AssetManager assets) {
        int w = GamePanel.WIDTH;
        int h = GamePanel.HEIGHT;

        BufferedImage bg = assets.getImage("backgrounds/menu_bg.png");
        if (bg == null) {
            bg = assets.getImage("campus/main_entrance.jpg");
        }
        g.setColor(new Color(10, 50, 30));
        g.fillRect(0, 0, w, h);
        if (bg != null) {
            Ui.drawImageCover(g, bg, 0, 0, w, h);
        }
        g.setColor(new Color(5, 35, 22, 215));
        g.fillRect(0, 0, w, h);

        for (int i = 0; i < 18; i++) {
            double t = tick * 0.02 + i * 1.7;
            int sx = (int) ((i * 137 + tick * 0.3) % w);
            int sy = (int) (h - ((i * 89 + tick * (0.4 + i % 3 * 0.2)) % (h + 40)));
            int size = 3 + (int) (2 * Math.abs(Math.sin(t)));
            g.setColor(new Color(255, 215, 90, 90 + (int) (80 * Math.abs(Math.sin(t)))));
            Ui.drawStar(g, sx, sy, size);
        }

        Font titleFont = new Font("Serif", Font.BOLD, 68);
        Ui.drawCentered(g, "DIVINE QUEST", titleFont, w / 2 + 4, 154, new Color(0, 0, 0, 150));
        Ui.drawCentered(g, "DIVINE QUEST", titleFont, w / 2, 150, new Color(245, 200, 80));
        Ui.drawCentered(g, "The Lost Treasures", new Font("Serif", Font.ITALIC, 30), w / 2, 195, new Color(235, 240, 230));
        Ui.drawCentered(g, "A campus adventure inspired by Divine Word College of Calapan",
                new Font("SansSerif", Font.PLAIN, 14), w / 2, 232, new Color(190, 215, 195));

        for (int i = 0; i < options.length; i++) {
            Rectangle b = buttons[i];
            int lift = 0;
            if (i == selected) {
                lift = (int) (2 * Math.sin(tick * 0.15));
            }
            g.setColor(new Color(0, 0, 0, 90));
            g.fillRoundRect(b.x + 4, b.y + 5, b.width, b.height, 16, 16);
            if (i == selected) {
                g.setColor(new Color(30, 130, 75));
            } else {
                g.setColor(new Color(15, 60, 38, 230));
            }
            g.fillRoundRect(b.x, b.y + lift, b.width, b.height, 16, 16);
            g.setStroke(new BasicStroke(2));
            if (i == selected) {
                g.setColor(new Color(250, 210, 90));
            } else {
                g.setColor(new Color(160, 140, 80));
            }
            g.drawRoundRect(b.x, b.y + lift, b.width, b.height, 16, 16);
            g.setStroke(new BasicStroke(1));
            Ui.drawCentered(g, options[i], new Font("SansSerif", Font.BOLD, 18), b.x + b.width / 2, b.y + lift + 30, Color.WHITE);
            if (i == selected) {
                g.setColor(new Color(250, 210, 90));
                Ui.drawStar(g, b.x + 22, b.y + lift + 23, 7);
                Ui.drawStar(g, b.x + b.width - 22, b.y + lift + 23, 7);
            }
        }

        g.setFont(new Font("SansSerif", Font.PLAIN, 12));
        g.setColor(new Color(180, 200, 185));
        g.drawString("W/S or mouse to choose  -  ENTER to select", 20, h - 16);
    }
}
