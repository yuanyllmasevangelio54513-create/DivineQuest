import java.awt.*;
import java.awt.image.BufferedImage;

// the inside of a building (one screen, no scrolling)
public class Interior extends GameArea {

    public static final int LIBRARY = 0;
    public static final int HALLWAY = 1;
    public static final int LAB = 2;
    public static final int GYM = 3;
    public static final int CLASSROOM = 4;
    public static final int CANTEEN = 5;

    private int kind;
    private CampusLocation location;
    private Rectangle exitZone = new Rectangle(14 * 32, 19 * 32 - 8, 64, 40);
    private BufferedImage floorImage;

    public Interior(int kind, CampusLocation location) {
        super(location.getName(), 960, 640);
        this.kind = kind;
        this.location = location;
        if (kind == CLASSROOM) {
            buildClassroom();
        } else if (kind == LAB) {
            buildLab();
        } else if (kind == GYM) {
            buildGym();
        } else if (kind == LIBRARY) {
            buildLibrary();
        } else if (kind == CANTEEN) {
            buildCanteen();
        } else {
            buildHallway();
        }
        floorImage = renderRoom();
    }

    public CampusLocation getLocation() { return location; }
    public Rectangle getExitZone() { return exitZone; }

    // top wall and side walls block the player
    public boolean isSolid(Rectangle box) {
        if (box.y < 3 * 32 || box.x < 32 || box.x + box.width > 928) {
            return true;
        }
        return false;
    }

    // ---------- rooms ----------
    private void buildClassroom() {
        addObstacle(Obstacle.TEACHER_DESK, 14, 4, 2, 1);
        for (int row = 7; row <= 15; row = row + 2) {
            for (int c = 0; c < 3; c++) {
                addObstacle(Obstacle.ARMCHAIR, 4 + c * 3, row, 1, 1);
                addObstacle(Obstacle.ARMCHAIR, 19 + c * 3, row, 1, 1);
            }
        }
        addObstacle(Obstacle.BOX, 27, 4, 1, 1);
        addItem(Inventory.NOTEBOOK, 13, 12);
        addItem(Inventory.NOTEBOOK, 27, 8);
        addItem(Inventory.PENCIL, 2, 12);
        addItem(Inventory.PENCIL, 16, 15);
        addItem(Inventory.BOOK, 21, 17);
    }

    private void buildLab() {
        for (int row = 5; row <= 13; row = row + 4) {
            addObstacle(Obstacle.PC_DESK, 3, row, 4, 2);
            addObstacle(Obstacle.PC_DESK, 8, row, 4, 2);
            addObstacle(Obstacle.PC_DESK, 18, row, 4, 2);
            addObstacle(Obstacle.PC_DESK, 23, row, 4, 2);
        }
        addItem(Inventory.LAPTOP, 28, 17);
        addItem(Inventory.PENCIL, 14, 8);
        addItem(Inventory.PENCIL, 14, 12);
        addItem(Inventory.BADGE, 7, 8);
        addItem(Inventory.NOTEBOOK, 22, 12);
    }

    private void buildGym() {
        addObstacle(Obstacle.BLEACHER, 1, 4, 3, 14);
        addObstacle(Obstacle.BLEACHER, 26, 4, 3, 14);
        addObstacle(Obstacle.BOX, 5, 4, 1, 1);
        addItem(Inventory.PENCIL, 6, 10);
        addItem(Inventory.BADGE, 24, 16);
        addItem(Inventory.NOTEBOOK, 14, 4);
        addItem(Inventory.BOOK, 20, 8);
    }

    private void buildLibrary() {
        for (int c = 2; c <= 26; c = c + 3) {
            addObstacle(Obstacle.SHELF, c, 1, 2, 2);
        }
        for (int c = 0; c < 3; c++) {
            addObstacle(Obstacle.SHELF, 3 + c * 9, 7, 6, 1);
            addObstacle(Obstacle.SHELF, 3 + c * 9, 12, 6, 1);
        }
        addObstacle(Obstacle.TABLE, 5, 16, 3, 2);
        addObstacle(Obstacle.TABLE, 21, 16, 3, 2);
        addObstacle(Obstacle.CHAIR, 6, 15, 1, 1);
        addObstacle(Obstacle.CHAIR, 22, 15, 1, 1);
        addItem(Inventory.BOOK, 10, 10);
        addItem(Inventory.BOOK, 19, 15);
        addItem(Inventory.BOOK, 14, 5);
        addItem(Inventory.NOTEBOOK, 2, 11);
        addItem(Inventory.PENCIL, 25, 5);
        addItem(Inventory.BADGE, 28, 16);
    }

    private void buildCanteen() {
        addObstacle(Obstacle.COUNTER, 6, 3, 18, 2);
        addObstacle(Obstacle.TABLE, 4, 9, 3, 2);
        addObstacle(Obstacle.TABLE, 12, 9, 3, 2);
        addObstacle(Obstacle.TABLE, 20, 9, 3, 2);
        addObstacle(Obstacle.TABLE, 8, 14, 3, 2);
        addObstacle(Obstacle.TABLE, 16, 14, 3, 2);
        addObstacle(Obstacle.TABLE, 24, 14, 3, 2);
        addObstacle(Obstacle.CHAIR, 5, 11, 1, 1);
        addObstacle(Obstacle.CHAIR, 13, 11, 1, 1);
        addObstacle(Obstacle.CHAIR, 21, 11, 1, 1);
        addItem(Inventory.SNACK, 9, 12);
        addItem(Inventory.SNACK, 24, 12);
        addItem(Inventory.PENCIL, 14, 17);
        addItem(Inventory.NOTEBOOK, 3, 16);
        npcs.add(new NPC("Ate Lia", 14, 5, 4, look(),
                "Legend says a Golden Star is hidden somewhere outside. Can you find it?",
                "I heard it shines near the west wall of the Gymnasium.",
                "The Golden Star! You are a true treasure hunter!"));
    }

    private CharacterCustomization look() {
        CharacterCustomization c = new CharacterCustomization();
        c.setAll(1, 1, 1, 2, 0);
        return c;
    }

    private void buildHallway() {
        addObstacle(Obstacle.COUNTER, 1, 6, 1, 3);
        addObstacle(Obstacle.COUNTER, 1, 12, 1, 3);
        for (int row = 6; row <= 15; row = row + 3) {
            addObstacle(Obstacle.BENCH, 26, row, 2, 1);
        }
        addObstacle(Obstacle.BOX, 24, 17, 1, 1);
        addObstacle(Obstacle.BOX, 5, 16, 1, 1);
        addItem(Inventory.PENCIL, 14, 8);
        addItem(Inventory.PENCIL, 14, 14);
        addItem(Inventory.NOTEBOOK, 8, 10);
        addItem(Inventory.NOTEBOOK, 21, 12);
        addItem(Inventory.BOOK, 14, 5);
        addItem(Inventory.BADGE, 27, 18);
    }

    // ---------- drawing ----------
    private BufferedImage renderRoom() {
        BufferedImage img = new BufferedImage(960, 640, BufferedImage.TYPE_INT_RGB);
        Graphics2D g = img.createGraphics();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        Color floorA = new Color(150, 130, 110);
        Color floorB = new Color(155, 135, 114);
        Color wallTop = new Color(240, 232, 190);
        Color wallLow = new Color(80, 170, 90);
        if (kind == LAB) {
            floorA = new Color(75, 125, 190);
            floorB = new Color(80, 130, 193);
            wallTop = new Color(232, 225, 90);
            wallLow = new Color(110, 185, 40);
        } else if (kind == GYM) {
            floorA = new Color(150, 185, 150);
            floorB = new Color(145, 180, 145);
            wallTop = new Color(235, 232, 222);
            wallLow = new Color(190, 190, 185);
        } else if (kind == LIBRARY) {
            floorA = new Color(170, 125, 85);
            floorB = new Color(165, 120, 82);
            wallTop = new Color(240, 232, 212);
            wallLow = new Color(120, 80, 50);
        } else if (kind == CANTEEN) {
            floorA = new Color(240, 225, 200);
            floorB = new Color(232, 212, 185);
            wallTop = new Color(250, 225, 150);
            wallLow = new Color(210, 120, 55);
        } else if (kind == HALLWAY) {
            floorA = new Color(205, 210, 200);
            floorB = new Color(198, 204, 194);
        }

        for (int r = 0; r < 20; r++) {
            for (int c = 0; c < 30; c++) {
                if ((c + r) % 2 == 0) {
                    g.setColor(floorA);
                } else {
                    g.setColor(floorB);
                }
                g.fillRect(c * 32, r * 32, 32, 32);
            }
        }
        if (kind == HALLWAY) {
            g.setColor(new Color(150, 160, 150));
            for (int i = 0; i < 400; i++) {
                g.fillRect((i * 97) % 940 + 10, (i * 53) % 520 + 100, 2, 2);
            }
        }
        if (kind == GYM) {
            drawGymFloor(g);
        }

        // back wall
        g.setColor(wallTop);
        g.fillRect(0, 0, 960, 96);
        g.setColor(wallLow);
        g.fillRect(0, 56, 960, 40);
        g.setColor(new Color(0, 0, 0, 60));
        g.fillRect(0, 92, 960, 4);
        if (kind == CLASSROOM) {
            drawWallClassroom(g);
        } else if (kind == LAB) {
            drawWallLab(g);
        } else if (kind == GYM) {
            drawWallGym(g);
        } else if (kind == CANTEEN) {
            drawWallCanteen(g);
        } else if (kind == HALLWAY) {
            drawWallHallway(g);
        }

        // side walls
        g.setColor(wallTop);
        g.fillRect(0, 96, 32, 544);
        g.fillRect(928, 96, 32, 544);
        g.setColor(wallLow);
        g.fillRect(0, 96, 32, 544);
        g.fillRect(928, 96, 32, 544);
        g.setColor(wallTop);
        g.fillRect(0, 96, 12, 544);
        g.fillRect(948, 96, 12, 544);

        // exit mat
        g.setColor(new Color(60, 100, 70));
        g.fillRect(14 * 32, 19 * 32 + 8, 64, 24);
        g.setColor(new Color(230, 195, 90));
        g.drawRect(14 * 32, 19 * 32 + 8, 63, 23);
        g.setFont(new Font("SansSerif", Font.BOLD, 12));
        g.drawString("EXIT", 14 * 32 + 18, 19 * 32 + 25);

        g.dispose();
        return img;
    }

    private void drawWallClassroom(Graphics2D g) {
        g.setColor(new Color(245, 245, 245));
        g.fillRect(3 * 32, 8, 9 * 32, 52);
        g.fillRect(18 * 32, 8, 8 * 32, 52);
        g.setColor(new Color(170, 170, 170));
        g.drawRect(3 * 32, 8, 9 * 32, 52);
        g.drawRect(18 * 32, 8, 8 * 32, 52);
        g.setColor(new Color(25, 25, 30));
        g.fillRect(13 * 32 + 16, 12, 80, 44);
        g.setColor(new Color(60, 70, 90));
        g.fillRect(13 * 32 + 20, 16, 72, 36);
    }

    private void drawWallLab(Graphics2D g) {
        g.setColor(new Color(245, 245, 245));
        g.fillRect(20 * 32, 14, 120, 30);
        g.setColor(new Color(200, 200, 200));
        g.drawRect(20 * 32, 14, 120, 30);
        g.setColor(new Color(150, 110, 70));
        g.fillRect(6 * 32 + 12, 10, 6, 28);
        g.fillRect(6 * 32, 18, 30, 6);
        g.setColor(new Color(250, 250, 250));
        g.fillRect(12 * 32, 8, 160, 48);
        g.setColor(new Color(215, 215, 215));
        g.drawRect(12 * 32, 8, 160, 48);
    }

    private void drawWallGym(Graphics2D g) {
        g.setColor(new Color(150, 50, 45));
        for (int i = 0; i < 960; i = i + 48) {
            g.drawLine(i, 0, i + 24, 50);
            g.drawLine(i + 48, 0, i + 24, 50);
        }
        g.fillRect(0, 50, 960, 4);
        g.setColor(new Color(60, 90, 140));
        for (int i = 60; i < 900; i = i + 120) {
            g.fillRect(i, 10, 70, 30);
        }
    }

    private void drawWallCanteen(Graphics2D g) {
        g.setColor(new Color(40, 55, 45));
        g.fillRect(2 * 32, 10, 120, 40);
        g.setColor(Color.WHITE);
        g.setFont(new Font("SansSerif", Font.BOLD, 13));
        g.drawString("MENU", 2 * 32 + 38, 34);
        g.setColor(new Color(60, 130, 90));
        g.fillRect(24 * 32, 10, 120, 40);
        g.setColor(Color.WHITE);
        g.drawString("SNACKS", 24 * 32 + 30, 34);
    }

    private void drawWallHallway(Graphics2D g) {
        g.setColor(new Color(130, 75, 45));
        for (int i = 0; i < 4; i++) {
            g.fillRect(3 * 32 + i * 7 * 32, 24, 36, 66);
            g.setColor(new Color(190, 215, 190));
            g.fillRect(3 * 32 + i * 7 * 32 + 12, 32, 12, 18);
            g.setColor(new Color(130, 75, 45));
        }
        g.setColor(Color.WHITE);
        for (int i = 0; i < 5; i++) {
            g.fillRect(2 * 32 + 70 + i * 6 * 32, 12, 40, 30);
        }
    }

    private void drawGymFloor(Graphics2D g) {
        g.setColor(new Color(190, 70, 70));
        g.fillOval(7 * 32, 5 * 32, 16 * 32, 14 * 32);
        g.setColor(new Color(150, 185, 150));
        g.fillOval(8 * 32, 6 * 32, 14 * 32, 12 * 32);
        g.setColor(new Color(95, 80, 175));
        g.fillRect(11 * 32, 4 * 32, 8 * 32, 5 * 32);
        g.fillRect(11 * 32, 15 * 32, 8 * 32, 4 * 32 + 16);
        g.setColor(Color.WHITE);
        g.drawRect(11 * 32, 4 * 32, 8 * 32, 5 * 32);
        g.drawRect(11 * 32, 15 * 32, 8 * 32, 4 * 32 + 16);
        g.drawOval(13 * 32, 9 * 32 + 16, 4 * 32, 4 * 32);
        g.drawRect(4 * 32, 4 * 32, 22 * 32, 15 * 32);
    }

    public void drawGround(Graphics2D g, int camX, int camY) {
        g.drawImage(floorImage, 0, 0, null);
    }
}
