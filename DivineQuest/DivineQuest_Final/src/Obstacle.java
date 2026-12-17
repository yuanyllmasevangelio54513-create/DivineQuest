import java.awt.*;
import java.awt.image.BufferedImage;

public class Obstacle {

    public static final int TREE = 0;
    public static final int PALM = 1;
    public static final int SHRUB = 2;
    public static final int BENCH = 3;
    public static final int GOAL = 4;
    public static final int HOOP = 5;
    public static final int FLAGPOLE = 6;
    public static final int CAR = 7;
    public static final int SHED = 8;
    public static final int PILLAR = 9;
    public static final int BOX = 10;
    public static final int CONSTRUCTION = 11;
    public static final int TRASH = 12;
    public static final int ARMCHAIR = 13;
    public static final int TEACHER_DESK = 14;
    public static final int PC_DESK = 15;
    public static final int BLEACHER = 16;
    public static final int SHELF = 17;
    public static final int TABLE = 18;
    public static final int CHAIR = 19;
    public static final int COUNTER = 20;

    private int type;
    private Rectangle drawBox;
    private Rectangle hitBox;

    public Obstacle(int type, int x, int y, int w, int h) {
        this.type = type;
        this.drawBox = new Rectangle(x, y, w, h);
        makeHitBox();
    }

    // trees only block at the trunk, others block fully
    private void makeHitBox() {
        int x = drawBox.x;
        int y = drawBox.y;
        int w = drawBox.width;
        int h = drawBox.height;
        if (type == TREE) {
            hitBox = new Rectangle(x + w / 2 - 12, y + h - 26, 24, 20);
        } else if (type == PALM) {
            hitBox = new Rectangle(x + w / 2 - 6, y + h - 16, 12, 12);
        } else if (type == SHRUB) {
            hitBox = new Rectangle(x + 6, y + 10, w - 12, h - 14);
        } else if (type == HOOP || type == FLAGPOLE) {
            hitBox = new Rectangle(x + w / 2 - 4, y + h - 10, 8, 8);
        } else if (type == BENCH) {
            hitBox = new Rectangle(x + 2, y + 8, w - 4, h - 12);
        } else if (type == CHAIR) {
            hitBox = new Rectangle(x + 6, y + 14, w - 12, h - 18);
        } else if (type == PC_DESK) {
            hitBox = new Rectangle(x, y, w, h - 14);
        } else {
            hitBox = new Rectangle(x, y, w, h);
        }
    }

    public Rectangle getHitBox() { return hitBox; }
    public Rectangle getDrawBox() { return drawBox; }
    public int getType() { return type; }

    // lower objects are drawn in front
    public int getSortY() {
        return hitBox.y + hitBox.height;
    }

    public void draw(Graphics2D g, int camX, int camY, AssetManager assets) {
        int x = drawBox.x - camX;
        int y = drawBox.y - camY;
        int w = drawBox.width;
        int h = drawBox.height;

        if (type == TREE) {
            drawTree(g, x, y, w, h);
        } else if (type == PALM) {
            drawPalm(g, x, y, w, h);
        } else if (type == SHRUB) {
            drawShrub(g, x, y, w, h);
        } else if (type == BENCH) {
            drawBench(g, x, y, w, h);
        } else if (type == GOAL) {
            drawGoal(g, x, y, w, h);
        } else if (type == HOOP) {
            drawHoop(g, x, y, w, h);
        } else if (type == FLAGPOLE) {
            drawFlagpole(g, x, y, w, h);
        } else if (type == CAR) {
            drawCar(g, x, y, w, h);
        } else if (type == SHED) {
            drawShed(g, x, y, w, h);
        } else if (type == PILLAR) {
            drawPillar(g, x, y, w, h);
        } else if (type == BOX) {
            drawImage(g, assets.getImage("obstacles/box.png"), x, y, w, h, new Color(190, 150, 95));
        } else if (type == TRASH) {
            drawImage(g, assets.getImage("obstacles/trash_bin.png"), x, y, w, h, new Color(80, 90, 110));
        } else if (type == CHAIR) {
            drawImage(g, assets.getImage("obstacles/chair.png"), x, y, w, h, new Color(160, 100, 50));
        } else if (type == CONSTRUCTION) {
            drawConstruction(g, x, y, w, h);
        } else if (type == ARMCHAIR) {
            drawArmchair(g, x, y, w, h);
        } else if (type == TEACHER_DESK) {
            drawTable(g, x, y, w, h, new Color(190, 120, 60));
        } else if (type == PC_DESK) {
            drawPcDesk(g, x, y, w, h);
        } else if (type == BLEACHER) {
            drawBleacher(g, x, y, w, h);
        } else if (type == SHELF) {
            drawShelf(g, x, y, w, h);
        } else if (type == TABLE) {
            drawTable(g, x, y, w, h, new Color(175, 120, 70));
        } else if (type == COUNTER) {
            drawCounter(g, x, y, w, h);
        }
    }

    private void drawImage(Graphics2D g, BufferedImage img, int x, int y, int w, int h, Color backup) {
        g.setColor(new Color(0, 0, 0, 40));
        g.fillOval(x + 4, y + h - 8, w - 8, 8);
        if (img != null) {
            g.drawImage(img, x, y, w, h, null);
        } else {
            g.setColor(backup);
            g.fillRect(x + 4, y + 4, w - 8, h - 8);
        }
    }

    private void drawTree(Graphics2D g, int x, int y, int w, int h) {
        g.setColor(new Color(0, 0, 0, 50));
        g.fillOval(x + 10, y + h - 22, w - 20, 18);
        g.setColor(new Color(110, 75, 45));
        g.fillRect(x + w / 2 - 7, y + h - 34, 14, 30);
        g.setColor(new Color(40, 110, 50));
        g.fillOval(x, y, w, h - 24);
        g.setColor(new Color(55, 135, 60));
        g.fillOval(x + 10, y + 6, w - 30, h - 46);
        g.setColor(new Color(75, 160, 75));
        g.fillOval(x + 22, y + 12, w / 3, h / 4);
    }

    private void drawPalm(Graphics2D g, int x, int y, int w, int h) {
        g.setColor(new Color(0, 0, 0, 50));
        g.fillOval(x + w / 2 - 14, y + h - 12, 28, 10);
        g.setColor(new Color(150, 120, 80));
        g.fillRect(x + w / 2 - 4, y + 22, 8, h - 28);
        g.setColor(new Color(60, 140, 50));
        g.setStroke(new BasicStroke(7, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        int cx = x + w / 2;
        int cy = y + 24;
        g.drawLine(cx, cy, cx - 26, cy - 6);
        g.drawLine(cx, cy, cx + 26, cy - 6);
        g.drawLine(cx, cy, cx - 18, cy + 14);
        g.drawLine(cx, cy, cx + 18, cy + 14);
        g.drawLine(cx, cy, cx - 6, cy - 22);
        g.drawLine(cx, cy, cx + 10, cy - 20);
        g.setStroke(new BasicStroke(1));
        g.setColor(new Color(200, 210, 60));
        g.fillOval(cx - 5, cy - 4, 10, 8);
    }

    private void drawShrub(Graphics2D g, int x, int y, int w, int h) {
        g.setColor(new Color(0, 0, 0, 45));
        g.fillOval(x + 4, y + h - 9, w - 8, 8);
        g.setColor(new Color(170, 80, 40));
        g.fillOval(x + 2, y, w - 4, h - 4);
        g.setColor(new Color(205, 110, 55));
        g.fillOval(x + 7, y + 4, w - 16, h - 14);
    }

    private void drawBench(Graphics2D g, int x, int y, int w, int h) {
        g.setColor(new Color(130, 85, 50));
        g.fillRect(x + 2, y + 8, w - 4, 10);
        g.setColor(new Color(160, 105, 60));
        g.fillRect(x + 2, y + 6, w - 4, 4);
        g.setColor(new Color(70, 70, 70));
        g.fillRect(x + 6, y + 18, 4, 8);
        g.fillRect(x + w - 10, y + 18, 4, 8);
    }

    private void drawGoal(Graphics2D g, int x, int y, int w, int h) {
        g.setColor(new Color(220, 130, 40));
        g.setStroke(new BasicStroke(3));
        g.drawRect(x + 4, y + 2, w - 8, h - 4);
        g.setStroke(new BasicStroke(1));
        g.setColor(new Color(240, 240, 240, 150));
        for (int i = y + 8; i < y + h - 4; i = i + 8) {
            g.drawLine(x + 4, i, x + w - 4, i);
        }
    }

    private void drawHoop(Graphics2D g, int x, int y, int w, int h) {
        g.setColor(new Color(220, 220, 220));
        g.fillRect(x + w / 2 - 3, y + 4, 6, h - 8);
        g.setColor(Color.WHITE);
        g.fillRect(x + 2, y, w - 4, 10);
        g.setColor(new Color(220, 80, 40));
        g.drawOval(x + w / 2 - 6, y + 8, 12, 6);
    }

    private void drawFlagpole(Graphics2D g, int x, int y, int w, int h) {
        g.setColor(new Color(200, 200, 200));
        g.fillRect(x + w / 2 - 2, y - 40, 4, h + 36);
        g.setColor(new Color(30, 60, 160));
        g.fillRect(x + w / 2 + 2, y - 40, 22, 7);
        g.setColor(new Color(200, 40, 40));
        g.fillRect(x + w / 2 + 2, y - 33, 22, 7);
    }

    private void drawCar(Graphics2D g, int x, int y, int w, int h) {
        int pick = (drawBox.x / 32) % 4;
        Color body = new Color(120, 120, 125);
        if (pick == 0) {
            body = new Color(235, 235, 235);
        } else if (pick == 1) {
            body = new Color(190, 40, 45);
        } else if (pick == 2) {
            body = new Color(40, 70, 130);
        }
        g.setColor(new Color(0, 0, 0, 60));
        g.fillRoundRect(x + 3, y + 4, w - 2, h - 2, 10, 10);
        g.setColor(body);
        g.fillRoundRect(x + 1, y, w - 2, h - 2, 10, 10);
        g.setColor(new Color(60, 80, 100));
        g.fillRect(x + 4, y + 10, w - 8, 10);
        g.fillRect(x + 4, y + h - 20, w - 8, 8);
    }

    private void drawShed(Graphics2D g, int x, int y, int w, int h) {
        g.setColor(new Color(60, 130, 150));
        g.fillRect(x + 2, y + 14, w - 4, h - 16);
        g.setColor(new Color(225, 225, 210));
        g.fillRect(x - 2, y, w + 4, 18);
        g.setColor(Color.WHITE);
        g.fillRect(x + 10, y + 24, w - 20, 14);
        g.setColor(Color.DARK_GRAY);
        g.setFont(new Font("SansSerif", Font.BOLD, 9));
        g.drawString("PAPERS", x + 14, y + 35);
    }

    private void drawPillar(Graphics2D g, int x, int y, int w, int h) {
        g.setColor(new Color(160, 110, 75));
        g.fillRect(x + 2, y, w - 4, h);
        g.setColor(new Color(130, 85, 55));
        for (int i = y + 6; i < y + h; i = i + 8) {
            g.drawLine(x + 2, i, x + w - 3, i);
        }
    }

    private void drawConstruction(Graphics2D g, int x, int y, int w, int h) {
        g.setColor(new Color(150, 135, 110));
        g.fillRect(x, y, w, h);
        g.setColor(new Color(120, 105, 85));
        for (int i = 0; i < 14; i++) {
            g.fillOval(x + (i * 53) % (w - 20), y + (i * 37) % (h - 20), 18, 12);
        }
        for (int i = 0; i < w; i = i + 16) {
            if ((i / 16) % 2 == 0) {
                g.setColor(new Color(250, 200, 0));
            } else {
                g.setColor(Color.BLACK);
            }
            g.fillRect(x + i, y, Math.min(16, w - i), 8);
            g.fillRect(x + i, y + h - 8, Math.min(16, w - i), 8);
        }
        for (int i = 0; i < h; i = i + 16) {
            if ((i / 16) % 2 == 0) {
                g.setColor(new Color(250, 200, 0));
            } else {
                g.setColor(Color.BLACK);
            }
            g.fillRect(x, y + i, 8, Math.min(16, h - i));
            g.fillRect(x + w - 8, y + i, 8, Math.min(16, h - i));
        }
        g.setColor(new Color(0, 0, 0, 170));
        g.fillRoundRect(x + w / 2 - 95, y + h / 2 - 16, 190, 30, 10, 10);
        g.setColor(new Color(255, 200, 0));
        g.setFont(new Font("SansSerif", Font.BOLD, 14));
        g.drawString("DANGER - CONSTRUCTION", x + w / 2 - 88, y + h / 2 + 4);
    }

    private void drawArmchair(Graphics2D g, int x, int y, int w, int h) {
        g.setColor(new Color(0, 0, 0, 40));
        g.fillOval(x + 3, y + h - 8, w - 6, 8);
        g.setColor(new Color(150, 85, 45));
        g.fillRect(x + 4, y + 2, 20, 10);
        g.setColor(new Color(185, 110, 60));
        g.fillRect(x + 4, y + 12, 20, 12);
        g.setColor(new Color(150, 85, 45));
        g.fillRect(x + 5, y + 24, 3, 6);
        g.fillRect(x + 20, y + 24, 3, 6);
        g.setColor(new Color(200, 125, 70));
        g.fillRect(x + 22, y + 8, 9, 8);
    }

    private void drawTable(Graphics2D g, int x, int y, int w, int h, Color wood) {
        g.setColor(new Color(0, 0, 0, 45));
        g.fillRect(x + 4, y + 6, w, h);
        g.setColor(wood.darker());
        g.fillRect(x, y + 4, w, h - 4);
        g.setColor(wood);
        g.fillRect(x, y, w, h - 6);
        g.setColor(wood.brighter());
        g.drawRect(x, y, w - 1, h - 7);
    }

    private void drawPcDesk(Graphics2D g, int x, int y, int w, int h) {
        g.setColor(new Color(0, 0, 0, 40));
        g.fillRect(x + 4, y + 6, w, h - 12);
        g.setColor(new Color(240, 240, 240));
        g.fillRect(x, y + 14, w, h - 28);
        g.setColor(new Color(200, 200, 200));
        g.drawRect(x, y + 14, w - 1, h - 29);
        for (int i = 0; i < w / 64; i++) {
            int mx = x + 10 + i * 64;
            g.setColor(new Color(30, 30, 35));
            g.fillRect(mx, y, 44, 26);
            g.setColor(new Color(70, 140, 210));
            g.fillRect(mx + 3, y + 3, 38, 16);
            g.setColor(new Color(60, 60, 60));
            g.fillRect(mx + 8, y + 32, 28, 5);
        }
        for (int i = 0; i < w / 64; i++) {
            g.setColor(new Color(245, 245, 245));
            g.fillRoundRect(x + 14 + i * 64, y + h - 18, 36, 18, 8, 8);
            g.setColor(new Color(190, 190, 190));
            g.drawRoundRect(x + 14 + i * 64, y + h - 18, 36, 18, 8, 8);
        }
    }

    private void drawBleacher(Graphics2D g, int x, int y, int w, int h) {
        g.setColor(new Color(120, 85, 50));
        g.fillRect(x, y, w, h);
        for (int i = 0; i < h; i = i + 20) {
            g.setColor(new Color(150, 108, 65));
            g.fillRect(x, y + i, w, 12);
            g.setColor(new Color(90, 62, 36));
            g.fillRect(x, y + i + 12, w, 8);
        }
        g.setColor(new Color(160, 160, 165));
        g.drawRect(x, y, w - 1, h - 1);
    }

    private void drawShelf(Graphics2D g, int x, int y, int w, int h) {
        g.setColor(new Color(0, 0, 0, 45));
        g.fillRect(x + 5, y + 6, w, h);
        g.setColor(new Color(110, 70, 40));
        g.fillRect(x, y, w, h);
        for (int row = 0; row < h / 32; row++) {
            g.setColor(new Color(70, 45, 25));
            g.fillRect(x + 3, y + row * 32 + 3, w - 6, 26);
            int bx = x + 5;
            int n = 0;
            while (bx < x + w - 10) {
                int bw = 6 + (n * 5) % 7;
                int bh = 18 + (n * 7) % 9;
                int pick = (n + row + drawBox.x / 32) % 5;
                if (pick == 0) {
                    g.setColor(new Color(190, 60, 60));
                } else if (pick == 1) {
                    g.setColor(new Color(60, 120, 190));
                } else if (pick == 2) {
                    g.setColor(new Color(60, 160, 90));
                } else if (pick == 3) {
                    g.setColor(new Color(230, 190, 70));
                } else {
                    g.setColor(new Color(150, 90, 170));
                }
                g.fillRect(bx, y + row * 32 + 28 - bh, bw, bh);
                bx = bx + bw + 1;
                n++;
            }
        }
    }

    private void drawCounter(Graphics2D g, int x, int y, int w, int h) {
        g.setColor(new Color(0, 0, 0, 45));
        g.fillRect(x + 4, y + 6, w, h);
        g.setColor(new Color(120, 75, 40));
        g.fillRect(x, y, w, h);
        g.setColor(new Color(200, 150, 95));
        g.fillRect(x, y, w, 14);
        g.setColor(new Color(90, 55, 30));
        for (int i = 0; i < w; i = i + 40) {
            g.drawRect(x + i + 4, y + 20, 32, h - 26);
        }
    }
}
