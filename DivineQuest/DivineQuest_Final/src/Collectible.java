import java.awt.*;
import java.awt.image.BufferedImage;

public class Collectible {

    private int type;
    private int x;
    private int y;
    private boolean collected = false;
    private boolean hidden = false;

    public Collectible(int type, int x, int y, boolean hidden) {
        this.type = type;
        this.x = x;
        this.y = y;
        this.hidden = hidden;
    }

    public int getType() { return type; }
    public boolean isCollected() { return collected; }
    public void setCollected(boolean collected) { this.collected = collected; }
    public boolean isHidden() { return hidden; }

    public Rectangle getBox() {
        return new Rectangle(x - 16, y - 16, 32, 32);
    }

    // hidden items only show when the player is close
    public boolean isVisible(double playerX, double playerY) {
        if (collected) {
            return false;
        }
        if (hidden) {
            double dx = playerX - x;
            double dy = playerY - y;
            return Math.sqrt(dx * dx + dy * dy) < 140;
        }
        return true;
    }

    public void draw(Graphics2D g, int camX, int camY, AssetManager assets, Inventory inventory, int tick) {
        int bob = (int) (3 * Math.sin(tick * 0.1 + x));
        int sx = x - camX;
        int sy = y - camY + bob;

        g.setColor(new Color(0, 0, 0, 50));
        g.fillOval(sx - 11, y - camY + 10, 22, 7);

        BufferedImage img = assets.getImage(inventory.getImage(type));
        if (img != null) {
            g.drawImage(img, sx - 18, sy - 18, 36, 36, null);
        } else {
            drawBadge(g, sx, sy);
        }
        if (type == Inventory.STAR) {
            g.setColor(new Color(255, 240, 150, 160));
            Ui.drawStar(g, sx + 16, sy - 16, 5 + tick / 8 % 3);
        }
    }

    // school badge has no picture yet, so it is drawn with code
    private void drawBadge(Graphics2D g, int sx, int sy) {
        int[] xs = {sx - 13, sx + 13, sx + 13, sx, sx - 13};
        int[] ys = {sy - 15, sy - 15, sy + 4, sy + 17, sy + 4};
        g.setColor(new Color(20, 110, 65));
        g.fillPolygon(xs, ys, 5);
        g.setColor(new Color(235, 195, 80));
        g.drawPolygon(xs, ys, 5);
        g.fillRect(sx - 2, sy - 11, 4, 16);
        g.fillRect(sx - 6, sy - 7, 12, 4);
    }
}
