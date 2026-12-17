import java.awt.*;

public class Player {

    private double x;
    private double y;
    private double speed = 3.0;
    private int direction = CharacterCustomization.DOWN;
    private boolean moving = false;
    private int animCounter = 0;
    private int frame = 0;
    private CharacterCustomization look;

    public Player(double x, double y, CharacterCustomization look) {
        this.x = x;
        this.y = y;
        this.look = look;
    }

    public void update(boolean up, boolean down, boolean left, boolean right, GameArea area, CollisionManager cm) {
        double dx = 0;
        double dy = 0;
        if (up) {
            dy = dy - speed;
        }
        if (down) {
            dy = dy + speed;
        }
        if (left) {
            dx = dx - speed;
        }
        if (right) {
            dx = dx + speed;
        }
        if (dx != 0 && dy != 0) {
            dx = dx * 0.7071;
            dy = dy * 0.7071;
        }

        moving = (dx != 0 || dy != 0);
        if (dy < 0) {
            direction = CharacterCustomization.UP;
        }
        if (dy > 0) {
            direction = CharacterCustomization.DOWN;
        }
        if (dx < 0) {
            direction = CharacterCustomization.LEFT;
        }
        if (dx > 0) {
            direction = CharacterCustomization.RIGHT;
        }

        // move x first, then y, so the player slides along walls
        x = x + dx;
        if (cm.isBlocked(area, getHitbox())) {
            x = x - dx;
        }
        y = y + dy;
        if (cm.isBlocked(area, getHitbox())) {
            y = y - dy;
        }

        if (moving) {
            animCounter++;
            if (animCounter >= 8) {
                animCounter = 0;
                frame = (frame + 1) % 4;
            }
        } else {
            frame = 0;
            animCounter = 0;
        }
    }

    public Rectangle getHitbox() {
        return new Rectangle((int) Math.round(x), (int) Math.round(y), 22, 14);
    }

    public void setPosition(double x, double y) {
        this.x = x;
        this.y = y;
    }

    public int getSortY() { return (int) Math.round(y) + 14; }
    public double getCenterX() { return x + 11; }
    public double getCenterY() { return y + 7; }
    public CharacterCustomization getLook() { return look; }
    public void setLook(CharacterCustomization look) { this.look = look; }

    public void draw(Graphics2D g, int camX, int camY, boolean flash) {
        if (flash) {
            return;
        }
        int bx = (int) Math.round(x) - camX + 11;
        int by = (int) Math.round(y) - camY + 14;
        look.draw(g, bx, by, direction, frame, moving);
    }
}
