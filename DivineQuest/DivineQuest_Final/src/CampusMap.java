import java.awt.*;
import java.awt.image.BufferedImage;
import java.util.ArrayList;

// the outdoor campus (simplified layout inspired by DWCC photos)
public class CampusMap extends GameArea {

    public static final int TILE = 32;
    public static final int COLS = 60;
    public static final int ROWS = 46;

    public static final int GRASS = 0;
    public static final int PATH = 1;
    public static final int ASPHALT = 2;
    public static final int FIELD = 3;
    public static final int COURT = 4;
    public static final int WALL = 5;
    public static final int PLAZA = 6;

    private int[][] tiles = new int[ROWS][COLS];
    private ArrayList<CampusLocation> locations = new ArrayList<CampusLocation>();
    private BufferedImage groundImage;
    private BufferedImage minimapImage;
    private BufferedImage bigMapImage;

    public CampusMap() {
        super("Campus", COLS * TILE, ROWS * TILE);
        buildTiles();
        createLocations();
        createObstacles();
        createItems();
        createNpcs();
        groundImage = renderGround();
        minimapImage = renderMap(180, 138);
        bigMapImage = renderMap(680, 521);
    }

    // ---------- tiles ----------
    private void fill(int c1, int r1, int c2, int r2, int type) {
        for (int r = r1; r <= r2; r++) {
            for (int c = c1; c <= c2; c++) {
                tiles[r][c] = type;
            }
        }
    }

    private void buildTiles() {
        fill(0, 0, COLS - 1, ROWS - 1, GRASS);
        fill(0, 0, COLS - 1, 0, WALL);
        fill(0, ROWS - 1, COLS - 1, ROWS - 1, WALL);
        fill(0, 0, 0, ROWS - 1, WALL);
        fill(COLS - 1, 0, COLS - 1, ROWS - 1, WALL);

        fill(2, 8, 57, 9, PATH);
        fill(2, 19, 57, 20, PATH);
        fill(28, 8, 31, 39, PATH);
        fill(8, 18, 9, 18, PATH);
        fill(21, 18, 22, 18, PATH);
        fill(38, 18, 39, 18, PATH);

        fill(4, 23, 25, 37, FIELD);
        fill(34, 23, 55, 36, COURT);
        fill(34, 38, 55, 44, ASPHALT);
        fill(22, 40, 33, 44, PLAZA);
    }

    public int getTile(int col, int row) {
        if (col < 0 || row < 0 || col >= COLS || row >= ROWS) {
            return WALL;
        }
        return tiles[row][col];
    }

    // walls and buildings block the player
    public boolean isSolid(Rectangle box) {
        int c1 = box.x / TILE;
        int c2 = (box.x + box.width - 1) / TILE;
        int r1 = box.y / TILE;
        int r2 = (box.y + box.height - 1) / TILE;
        for (int r = r1; r <= r2; r++) {
            for (int c = c1; c <= c2; c++) {
                if (getTile(c, r) == WALL) {
                    return true;
                }
            }
        }
        for (int i = 0; i < locations.size(); i++) {
            CampusLocation loc = locations.get(i);
            if (loc.isBuilding() && loc.getArea().intersects(box)) {
                return true;
            }
        }
        return false;
    }

    private Rectangle tileRect(int col, int row, int wTiles, int hTiles) {
        return new Rectangle(col * TILE, row * TILE, wTiles * TILE, hTiles * TILE);
    }

    // ---------- locations ----------
    private void createLocations() {
        Color cream = new Color(240, 232, 212);
        Color green = new Color(70, 160, 85);

        locations.add(new CampusLocation("Library",
                "Rows of shelves and quiet study tables. No reference photo yet, so this room is our own design.",
                "interiors/library.jpg", tileRect(3, 2, 10, 6), 7 * TILE, 20,
                cream, new Color(150, 95, 65), green, CampusLocation.NORMAL));

        locations.add(new CampusLocation("Academic Building",
                "The main building with the white tower of green glass blocks and a cross. Inside is a long corridor with terrazzo floors.",
                "interiors/hallway.jpg", tileRect(18, 1, 24, 7), 29 * TILE, 20,
                new Color(242, 240, 230), new Color(205, 190, 140), green, CampusLocation.CHAPEL));

        locations.add(new CampusLocation("Computer Laboratory",
                "Bright yellow walls with a green band, long rows of white desks with computers, and air-conditioning.",
                "interiors/computer_lab.jpg", tileRect(46, 2, 11, 6), 50 * TILE, 20,
                new Color(235, 225, 95), new Color(140, 140, 150), new Color(110, 180, 40), CampusLocation.NORMAL));

        locations.add(new CampusLocation("Gymnasium",
                "A covered court under red steel trusses, with wooden bleachers and a colorful painted floor.",
                "interiors/gymnasium.jpg", tileRect(3, 11, 12, 7), 8 * TILE, 20,
                new Color(232, 230, 222), new Color(160, 160, 165), new Color(150, 60, 55), CampusLocation.GYM));

        locations.add(new CampusLocation("Classroom Building",
                "Classrooms with whiteboards, a wall TV, green lower walls and wooden armchairs.",
                "interiors/classroom.jpg", tileRect(17, 11, 10, 7), 21 * TILE, 20,
                cream, new Color(185, 170, 130), green, CampusLocation.NORMAL));

        locations.add(new CampusLocation("Canteen",
                "Where students buy snacks between classes. No reference photo yet, so this room is our own design.",
                "interiors/canteen.jpg", tileRect(34, 11, 9, 7), 38 * TILE, 20,
                new Color(245, 228, 200), new Color(210, 120, 55), green, CampusLocation.NORMAL));

        locations.add(new CampusLocation("Main Entrance",
                "The green gate canopy that reads DIVINE WORD COLLEGE OF CALAPAN.",
                "campus/main_entrance.jpg", tileRect(22, 39, 12, 6), 10));

        locations.add(new CampusLocation("School Field",
                "A wide grass field with soccer goals, trimmed orange shrubs and big shade trees.",
                "campus/school_field.jpg", tileRect(4, 22, 22, 16), 20));

        locations.add(new CampusLocation("Basketball Courts",
                "Open-air concrete courts with red-painted keys, next to the parking area.",
                "campus/school_grounds.jpg", tileRect(34, 22, 22, 15), 20));

        locations.add(new CampusLocation("Parking Area",
                "Cars and service vehicles park here, near the courts.",
                null, tileRect(34, 38, 22, 7), 10));
    }

    // ---------- obstacles ----------
    private void createObstacles() {
        for (int r = 22; r <= 37; r = r + 3) {
            addObstacle(Obstacle.PALM, 26, r, 2, 3);
            addObstacle(Obstacle.PALM, 32, r, 2, 3);
        }
        for (int c = 5; c <= 24; c = c + 2) {
            addObstacle(Obstacle.SHRUB, c, 21, 1, 1);
        }
        addObstacle(Obstacle.TREE, 1, 24, 3, 3);
        addObstacle(Obstacle.TREE, 1, 30, 3, 3);
        addObstacle(Obstacle.TREE, 1, 36, 3, 3);
        addObstacle(Obstacle.TREE, 56, 24, 3, 3);
        addObstacle(Obstacle.TREE, 56, 30, 3, 3);
        addObstacle(Obstacle.TREE, 14, 3, 3, 3);
        addObstacle(Obstacle.TREE, 42, 3, 3, 3);
        addObstacle(Obstacle.TREE, 43, 21, 3, 2);

        addObstacle(Obstacle.BENCH, 12, 10, 2, 1);
        addObstacle(Obstacle.BENCH, 23, 10, 2, 1);
        addObstacle(Obstacle.BENCH, 35, 10, 2, 1);
        addObstacle(Obstacle.BENCH, 45, 10, 2, 1);
        addObstacle(Obstacle.FLAGPOLE, 26, 10, 1, 1);
        addObstacle(Obstacle.TRASH, 11, 11, 1, 1);
        addObstacle(Obstacle.TRASH, 40, 10, 1, 1);
        addObstacle(Obstacle.TRASH, 32, 41, 1, 1);

        addObstacle(Obstacle.GOAL, 4, 28, 1, 3);
        addObstacle(Obstacle.GOAL, 25, 28, 1, 3);

        addObstacle(Obstacle.HOOP, 39, 23, 1, 1);
        addObstacle(Obstacle.HOOP, 39, 35, 1, 1);
        addObstacle(Obstacle.HOOP, 50, 23, 1, 1);
        addObstacle(Obstacle.HOOP, 50, 35, 1, 1);

        addObstacle(Obstacle.CAR, 36, 39, 1, 2);
        addObstacle(Obstacle.CAR, 39, 39, 1, 2);
        addObstacle(Obstacle.CAR, 42, 39, 1, 2);
        addObstacle(Obstacle.CAR, 48, 39, 1, 2);
        addObstacle(Obstacle.CAR, 51, 42, 1, 2);
        addObstacle(Obstacle.SHED, 56, 38, 2, 2);

        addObstacle(Obstacle.PILLAR, 25, 43, 1, 2);
        addObstacle(Obstacle.PILLAR, 34, 43, 1, 2);

        // construction areas hurt the player (hazards)
        addObstacle(Obstacle.CONSTRUCTION, 46, 11, 11, 6);
        hazards.add(new Rectangle(46 * 32 - 5, 11 * 32 - 5, 11 * 32 + 10, 6 * 32 + 10));
        addObstacle(Obstacle.CONSTRUCTION, 5, 40, 5, 3);
        hazards.add(new Rectangle(5 * 32 - 5, 40 * 32 - 5, 5 * 32 + 10, 3 * 32 + 10));
        addObstacle(Obstacle.BOX, 44, 12, 1, 1);
        addObstacle(Obstacle.BOX, 44, 14, 1, 1);
        addObstacle(Obstacle.BOX, 11, 41, 1, 1);
    }

    // ---------- items ----------
    private void createItems() {
        addItem(Inventory.PENCIL, 30, 12);
        addItem(Inventory.PENCIL, 12, 20);
        addItem(Inventory.PENCIL, 48, 20);
        addItem(Inventory.PENCIL, 15, 30);
        addItem(Inventory.PENCIL, 45, 28);
        addItem(Inventory.PENCIL, 38, 42);
        addItem(Inventory.PENCIL, 30, 36);

        addItem(Inventory.NOTEBOOK, 8, 9);
        addItem(Inventory.NOTEBOOK, 36, 9);
        addItem(Inventory.NOTEBOOK, 20, 30);
        addItem(Inventory.NOTEBOOK, 30, 25);
        addItem(Inventory.NOTEBOOK, 52, 20);
        addItem(Inventory.NOTEBOOK, 6, 35);

        addItem(Inventory.BOOK, 2, 9);
        addItem(Inventory.BOOK, 55, 9);
        addItem(Inventory.BOOK, 22, 35);
        addItem(Inventory.BOOK, 40, 30);
        addItem(Inventory.BOOK, 53, 42);

        addItem(Inventory.BADGE, 16, 32);
        addItem(Inventory.BADGE, 54, 30);
        addItem(Inventory.BADGE, 31, 43);

        addHiddenItem(Inventory.STAR, 1, 14);
    }

    // ---------- npcs ----------
    private CharacterCustomization look(int gender, int hair, int skin, int uniform, int accessory) {
        CharacterCustomization c = new CharacterCustomization();
        c.setAll(gender, hair, skin, uniform, accessory);
        return c;
    }

    private void createNpcs() {
        npcs.add(new NPC("Kuya Ben", 24, 41, 3, look(0, 0, 1, 1, 0),
                "Welcome to DWCC! Discover five places on campus, then come back and tell me.",
                "Keep exploring! Walk into new areas and enter the buildings.",
                "Great job, explorer! You know this campus well now."));
        npcs.add(new NPC("Mark", 19, 19, 0, look(0, 0, 0, 0, 2),
                "I lost my notebooks around campus! Can you find three notebooks for me?",
                "Notebooks are lying around outside and inside the buildings.",
                "Thank you! Those are my notes!"));
        npcs.add(new NPC("Ana", 10, 9, 1, look(1, 1, 1, 0, 2),
                "Have you been to the Library yet? Go inside, then come tell me about it.",
                "The Library is the building at the top left of the campus.",
                "Isn't it peaceful in there? Thanks for exploring!"));
        npcs.add(new NPC("Sir Cruz", 53, 9, 2, look(0, 0, 1, 2, 1),
                "A special laptop was left in the Computer Laboratory. Please find it for me.",
                "The lab is at the top right. Check the corners of the room.",
                "That's the one! Great work, student."));
    }

    // ---------- drawing ----------
    private Color shade(Color c, int v) {
        int r = Math.max(0, Math.min(255, c.getRed() + v));
        int g = Math.max(0, Math.min(255, c.getGreen() + v));
        int b = Math.max(0, Math.min(255, c.getBlue() + v));
        return new Color(r, g, b);
    }

    private Color tileColor(int type, int c, int r) {
        int v = ((c * 31 + r * 17) % 5 - 2) * 3;
        if (type == PATH) {
            return shade(new Color(208, 202, 186), v);
        } else if (type == ASPHALT) {
            return shade(new Color(72, 74, 78), v);
        } else if (type == FIELD) {
            if (r % 2 == 0) {
                return new Color(102, 186, 80);
            }
            return new Color(92, 174, 72);
        } else if (type == COURT) {
            return shade(new Color(98, 100, 102), v);
        } else if (type == WALL) {
            return new Color(222, 216, 200);
        } else if (type == PLAZA) {
            if ((c + r) % 2 == 0) {
                return new Color(214, 196, 170);
            }
            return new Color(200, 180, 155);
        }
        return shade(new Color(84, 158, 70), v);
    }

    private BufferedImage renderGround() {
        BufferedImage img = new BufferedImage(COLS * TILE, ROWS * TILE, BufferedImage.TYPE_INT_RGB);
        Graphics2D g = img.createGraphics();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        for (int r = 0; r < ROWS; r++) {
            for (int c = 0; c < COLS; c++) {
                int type = tiles[r][c];
                int x = c * TILE;
                int y = r * TILE;
                g.setColor(tileColor(type, c, r));
                g.fillRect(x, y, TILE, TILE);

                if (type == GRASS && (c * 7 + r * 3) % 4 == 0) {
                    g.setColor(new Color(70, 140, 58));
                    g.drawLine(x + 8, y + 20, x + 10, y + 14);
                    g.drawLine(x + 12, y + 20, x + 12, y + 13);
                    g.drawLine(x + 22, y + 10, x + 24, y + 5);
                } else if (type == PATH) {
                    g.setColor(new Color(190, 184, 168));
                    g.drawRect(x, y, TILE - 1, TILE - 1);
                } else if (type == WALL) {
                    g.setColor(new Color(30, 120, 70));
                    g.fillRect(x, y, TILE, 8);
                    g.setColor(new Color(190, 184, 168));
                    g.drawRect(x, y, TILE - 1, TILE - 1);
                }
            }
        }

        drawFieldLines(g);
        drawCourtLines(g, 34, 23);
        drawCourtLines(g, 45, 23);
        g.setColor(new Color(235, 235, 235));
        for (int c = 35; c <= 54; c = c + 3) {
            g.fillRect(c * TILE + 16, 38 * TILE + 8, 3, TILE * 2 + 10);
        }
        g.dispose();
        return img;
    }

    private void drawFieldLines(Graphics2D g) {
        int x = 4 * TILE + 10;
        int y = 23 * TILE + 10;
        int w = 22 * TILE - 20;
        int h = 15 * TILE - 20;
        g.setColor(new Color(240, 230, 120));
        g.setStroke(new BasicStroke(3));
        g.drawRect(x, y, w, h);
        g.drawLine(x + w / 2, y, x + w / 2, y + h);
        g.drawOval(x + w / 2 - 50, y + h / 2 - 50, 100, 100);
        g.drawRect(x, y + h / 2 - 80, 70, 160);
        g.drawRect(x + w - 70, y + h / 2 - 80, 70, 160);
        g.setStroke(new BasicStroke(1));
    }

    private void drawCourtLines(Graphics2D g, int col, int row) {
        int x = col * TILE + 8;
        int y = row * TILE + 8;
        int w = 11 * TILE - 16;
        int h = 14 * TILE - 16;
        g.setColor(new Color(170, 70, 60));
        g.fillRect(x + w / 2 - 36, y, 72, 90);
        g.fillRect(x + w / 2 - 36, y + h - 90, 72, 90);
        g.setColor(Color.WHITE);
        g.setStroke(new BasicStroke(2));
        g.drawRect(x, y, w, h);
        g.drawLine(x, y + h / 2, x + w, y + h / 2);
        g.drawOval(x + w / 2 - 36, y + h / 2 - 36, 72, 72);
        g.drawRect(x + w / 2 - 36, y, 72, 90);
        g.drawRect(x + w / 2 - 36, y + h - 90, 72, 90);
        g.drawArc(x + w / 2 - 110, y - 110, 220, 260, 180, 180);
        g.drawArc(x + w / 2 - 110, y + h - 150, 220, 260, 0, 180);
        g.setStroke(new BasicStroke(1));
    }

    private BufferedImage renderMap(int w, int h) {
        BufferedImage img = new BufferedImage(w, h, BufferedImage.TYPE_INT_RGB);
        Graphics2D g = img.createGraphics();
        g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
        g.drawImage(groundImage, 0, 0, w, h, null);
        double sx = (double) w / (COLS * TILE);
        double sy = (double) h / (ROWS * TILE);
        for (int i = 0; i < locations.size(); i++) {
            CampusLocation loc = locations.get(i);
            if (loc.isBuilding()) {
                Rectangle a = loc.getArea();
                g.setColor(loc.getRoofColor());
                g.fillRect((int) (a.x * sx), (int) (a.y * sy), (int) (a.width * sx), (int) (a.height * sy));
                g.setColor(new Color(40, 40, 40));
                g.drawRect((int) (a.x * sx), (int) (a.y * sy), (int) (a.width * sx), (int) (a.height * sy));
            }
        }
        for (int i = 0; i < obstacles.size(); i++) {
            if (obstacles.get(i).getType() == Obstacle.CONSTRUCTION) {
                Rectangle a = obstacles.get(i).getHitBox();
                g.setColor(new Color(230, 180, 40));
                g.fillRect((int) (a.x * sx), (int) (a.y * sy), (int) (a.width * sx), (int) (a.height * sy));
            }
        }
        g.dispose();
        return img;
    }

    public void drawGround(Graphics2D g, int camX, int camY) {
        g.drawImage(groundImage, -camX, -camY, null);
        for (int i = 0; i < locations.size(); i++) {
            locations.get(i).draw(g, camX, camY);
        }
    }

    // the gate canopy is drawn over the player
    public void drawOverlay(Graphics2D g, int camX, int camY) {
        int x = 24 * TILE - camX;
        int y = 42 * TILE + 6 - camY;
        int w = 12 * TILE;

        g.setColor(new Color(50, 55, 55));
        g.fillRect(26 * TILE - camX, 45 * TILE - camY, 8 * TILE, TILE);
        g.setColor(new Color(110, 115, 115));
        for (int i = 26 * TILE; i < 34 * TILE; i = i + 8) {
            g.drawLine(i - camX, 45 * TILE - camY, i - camX, 46 * TILE - camY);
        }

        g.setColor(new Color(0, 0, 0, 60));
        g.fillRect(x + 6, y + 8, w, 34);
        g.setColor(new Color(25, 115, 80));
        g.fillRoundRect(x, y, w, 34, 10, 10);
        g.setColor(new Color(15, 85, 60));
        g.fillRect(x, y + 26, w, 8);
        g.setColor(Color.WHITE);
        g.setFont(new Font("SansSerif", Font.BOLD, 14));
        g.drawString("DIVINE WORD COLLEGE OF CALAPAN", x + 62, y + 21);
    }

    public ArrayList<CampusLocation> getLocations() { return locations; }
    public BufferedImage getMinimapImage() { return minimapImage; }
    public BufferedImage getBigMapImage() { return bigMapImage; }
}
