import java.awt.*;
import java.awt.event.KeyEvent;
import java.awt.image.BufferedImage;

public class CharacterSelect {

    private CharacterCustomization look;
    private int row = 0;
    private int tick = 0;
    private String[] labels = {"Character", "Hairstyle", "Skin Tone", "Uniform / Outfit", "Accessory"};

    public CharacterSelect(CharacterCustomization look) {
        this.look = look;
    }

    public CharacterCustomization getLook() { return look; }
    public void update() { tick++; }

    private Rectangle leftArrow(int i) { return new Rectangle(240, 150 + i * 70, 34, 34); }
    private Rectangle rightArrow(int i) { return new Rectangle(560, 150 + i * 70, 34, 34); }
    private Rectangle confirmButton() { return new Rectangle(240, 510, 354, 50); }

    // returns 1 = confirm, 2 = back, 0 = nothing
    public int keyPressed(int code) {
        if (code == KeyEvent.VK_W || code == KeyEvent.VK_UP) {
            row = row - 1;
            if (row < 0) {
                row = 5;
            }
        } else if (code == KeyEvent.VK_S || code == KeyEvent.VK_DOWN) {
            row = row + 1;
            if (row > 5) {
                row = 0;
            }
        } else if (code == KeyEvent.VK_A || code == KeyEvent.VK_LEFT) {
            if (row < 5) {
                look.change(row, -1);
            }
        } else if (code == KeyEvent.VK_D || code == KeyEvent.VK_RIGHT) {
            if (row < 5) {
                look.change(row, 1);
            }
        } else if (code == KeyEvent.VK_ENTER) {
            return 1;
        } else if (code == KeyEvent.VK_ESCAPE) {
            return 2;
        }
        return 0;
    }

    // returns 1 if the confirm button was clicked
    public int mouseClicked(int mx, int my) {
        for (int i = 0; i < 5; i++) {
            if (leftArrow(i).contains(mx, my)) {
                row = i;
                look.change(i, -1);
            }
            if (rightArrow(i).contains(mx, my)) {
                row = i;
                look.change(i, 1);
            }
        }
        if (confirmButton().contains(mx, my)) {
            return 1;
        }
        return 0;
    }

    private String getValueText(int i) {
        if (i == 0) {
            return CharacterCustomization.genderNames[look.getGender()];
        } else if (i == 1) {
            return CharacterCustomization.hairNames[look.getHair()];
        } else if (i == 2) {
            return CharacterCustomization.skinNames[look.getSkin()];
        } else if (i == 3) {
            return CharacterCustomization.uniformNames[look.getUniform()];
        }
        return CharacterCustomization.accessoryNames[look.getAccessory()];
    }

    public void draw(Graphics2D g, AssetManager assets) {
        g.setColor(new Color(10, 50, 30));
        g.fillRect(0, 0, GamePanel.WIDTH, GamePanel.HEIGHT);
        g.setColor(new Color(15, 70, 42));
        for (int i = 0; i < GamePanel.WIDTH; i = i + 40) {
            g.fillRect(i, 0, 20, GamePanel.HEIGHT);
        }

        Ui.drawCentered(g, "CHOOSE YOUR STUDENT", new Font("Serif", Font.BOLD, 40), GamePanel.WIDTH / 2, 70, new Color(245, 200, 80));
        Ui.drawCentered(g, "A / D change   W / S move   ENTER confirm   ESC back",
                new Font("SansSerif", Font.PLAIN, 13), GamePanel.WIDTH / 2, 98, new Color(190, 215, 195));

        for (int i = 0; i < 5; i++) {
            int y = 150 + i * 70;
            if (i == row) {
                g.setColor(new Color(30, 130, 75, 200));
                g.fillRoundRect(30, y - 14, 580, 62, 14, 14);
                g.setColor(new Color(250, 210, 90));
                g.drawRoundRect(30, y - 14, 580, 62, 14, 14);
            }
            g.setFont(new Font("SansSerif", Font.BOLD, 15));
            g.setColor(new Color(230, 195, 90));
            g.drawString(labels[i], 50, y + 22);

            drawArrow(g, leftArrow(i), "<");
            drawArrow(g, rightArrow(i), ">");
            Ui.drawCentered(g, getValueText(i), new Font("SansSerif", Font.BOLD, 16), 417, y + 23, Color.WHITE);
        }

        Rectangle b = confirmButton();
        if (row == 5) {
            g.setColor(new Color(30, 150, 85));
        } else {
            g.setColor(new Color(20, 100, 60));
        }
        g.fillRoundRect(b.x, b.y, b.width, b.height, 16, 16);
        g.setColor(new Color(250, 210, 90));
        g.drawRoundRect(b.x, b.y, b.width, b.height, 16, 16);
        Ui.drawCentered(g, "CONFIRM", new Font("SansSerif", Font.BOLD, 20), b.x + b.width / 2, b.y + 32, Color.WHITE);

        drawPreview(g, assets);
    }

    private void drawArrow(Graphics2D g, Rectangle r, String text) {
        g.setColor(new Color(20, 90, 55));
        g.fillRoundRect(r.x, r.y, r.width, r.height, 10, 10);
        g.setColor(new Color(230, 195, 90));
        g.drawRoundRect(r.x, r.y, r.width, r.height, 10, 10);
        Ui.drawCentered(g, text, new Font("SansSerif", Font.BOLD, 20), r.x + r.width / 2, r.y + 25, Color.WHITE);
    }

    private void drawPreview(Graphics2D g, AssetManager assets) {
        Ui.drawPanel(g, 640, 120, 290, 460);

        // the character walks in place and turns around
        int dir = (tick / 90) % 4;
        int frame = (tick / 8) % 4;
        g.translate(730, 390);
        g.scale(3.5, 3.5);
        look.draw(g, 0, 0, dir, frame, true);
        g.scale(1.0 / 3.5, 1.0 / 3.5);
        g.translate(-730, -390);

        BufferedImage art;
        if (look.getGender() == 0) {
            art = assets.getImage("characters/boy.png");
        } else {
            art = assets.getImage("characters/girl.png");
        }
        if (art != null) {
            Ui.drawImageFit(g, art, 815, 150, 105, 158);
        }

        Ui.drawCentered(g, CharacterCustomization.uniformNames[look.getUniform()],
                new Font("SansSerif", Font.BOLD, 14), 785, 440, Color.WHITE);
        String note = "Temporary design (not official)";
        if (look.isFromPhoto()) {
            note = "Based on a DWCC uniform photo";
        }
        Ui.drawCentered(g, note, new Font("SansSerif", Font.ITALIC, 12), 785, 462, new Color(190, 215, 195));
    }
}
