import java.awt.*;
import java.util.ArrayList;

// base class for the campus and the building interiors
public class GameArea {

    protected String name;
    protected int widthPx;
    protected int heightPx;
    protected ArrayList<Obstacle> obstacles = new ArrayList<Obstacle>();
    protected ArrayList<Collectible> collectibles = new ArrayList<Collectible>();
    protected ArrayList<NPC> npcs = new ArrayList<NPC>();
    protected ArrayList<Rectangle> hazards = new ArrayList<Rectangle>();

    public GameArea(String name, int widthPx, int heightPx) {
        this.name = name;
        this.widthPx = widthPx;
        this.heightPx = heightPx;
    }

    // children change these
    public boolean isSolid(Rectangle box) {
        return false;
    }

    public void drawGround(Graphics2D g, int camX, int camY) {
    }

    public void drawOverlay(Graphics2D g, int camX, int camY) {
    }

    public void addObstacle(int type, int col, int row, int wTiles, int hTiles) {
        obstacles.add(new Obstacle(type, col * 32, row * 32, wTiles * 32, hTiles * 32));
    }

    public void addItem(int type, int col, int row) {
        collectibles.add(new Collectible(type, col * 32 + 16, row * 32 + 16, false));
    }

    public void addHiddenItem(int type, int col, int row) {
        collectibles.add(new Collectible(type, col * 32 + 16, row * 32 + 16, true));
    }

    public String getName() { return name; }
    public int getWidthPx() { return widthPx; }
    public int getHeightPx() { return heightPx; }
    public ArrayList<Obstacle> getObstacles() { return obstacles; }
    public ArrayList<Collectible> getCollectibles() { return collectibles; }
    public ArrayList<NPC> getNpcs() { return npcs; }
    public ArrayList<Rectangle> getHazards() { return hazards; }
}
