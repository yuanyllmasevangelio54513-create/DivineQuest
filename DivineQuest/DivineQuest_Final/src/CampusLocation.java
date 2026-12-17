import java.awt.*;

public class CampusLocation {

    public static final int NORMAL = 0;
    public static final int CHAPEL = 1;
    public static final int GYM = 2;

    private String name;
    private String description;
    private String photoPath;
    private Rectangle area;
    private Rectangle door;
    private boolean building;
    private boolean discovered = false;
    private int points;
    private Color wallColor;
    private Color roofColor;
    private Color accentColor;
    private int style;

    // for open areas (field, courts, entrance)
    public CampusLocation(String name, String description, String photoPath, Rectangle zone, int points) {
        this.name = name;
        this.description = description;
        this.photoPath = photoPath;
        this.area = zone;
        this.points = points;
        this.building = false;
    }

    // for buildings
    public CampusLocation(String name, String description, String photoPath, Rectangle body, int doorX, int points,
                          Color wallColor, Color roofColor, Color accentColor, int style) {
        this.name = name;
        this.description = description;
        this.photoPath = photoPath;
        this.area = body;
        this.points = points;
        this.building = true;
        this.door = new Rectangle(doorX, body.y + body.height, 64, 32);
        this.wallColor = wallColor;
        this.roofColor = roofColor;
        this.accentColor = accentColor;
        this.style = style;
    }

    public String getName() { return name; }
    public String getDescription() { return description; }
    public String getPhotoPath() { return photoPath; }
    public Rectangle getArea() { return area; }
    public Rectangle getDoor() { return door; }
    public boolean isBuilding() { return building; }
    public boolean isDiscovered() { return discovered; }
    public void setDiscovered(boolean discovered) { this.discovered = discovered; }
    public int getPoints() { return points; }
    public Color getRoofColor() { return roofColor; }

    public void draw(Graphics2D g, int camX, int camY) {
        if (!building) {
            return;
        }
        int x = area.x - camX;
        int y = area.y - camY;
        int w = area.width;
        int h = area.height;
        int wallH = 72;
        int roofH = h - wallH;

        g.setColor(new Color(0, 0, 0, 55));
        g.fillRect(x + 10, y + 10, w, h);

        g.setColor(roofColor);
        g.fillRect(x, y, w, roofH);
        if (style == GYM) {
            g.setColor(new Color(170, 40, 40));
            for (int i = 0; i < w; i = i + 32) {
                g.drawLine(x + i, y, x + i + 16, y + roofH);
                g.drawLine(x + i + 32, y, x + i + 16, y + roofH);
            }
        } else {
            g.setColor(roofColor.darker());
            for (int i = x + 12; i < x + w; i = i + 24) {
                g.drawLine(i, y, i, y + roofH - 6);
            }
        }
        g.setColor(roofColor.darker().darker());
        g.fillRect(x, y + roofH - 6, w, 6);

        g.setColor(wallColor);
        g.fillRect(x, y + roofH, w, wallH);
        g.setColor(accentColor);
        g.fillRect(x, y + roofH + wallH - 16, w, 16);

        int doorCenter = door.x - camX + door.width / 2;

        for (int wx = x + 12; wx < x + w - 28; wx = wx + 36) {
            if (wx + 24 > doorCenter - 26 && wx < doorCenter + 26) {
                continue;
            }
            g.setColor(new Color(85, 125, 155));
            g.fillRect(wx, y + roofH + 12, 24, 22);
            g.setColor(new Color(160, 200, 220));
            g.fillRect(wx + 2, y + roofH + 14, 9, 8);
            g.setColor(Color.WHITE);
            g.drawRect(wx, y + roofH + 12, 24, 22);
        }

        if (style == CHAPEL) {
            drawTower(g, doorCenter, y, h);
        }

        g.setColor(new Color(115, 65, 35));
        g.fillRect(doorCenter - 15, y + h - 38, 30, 38);
        g.setColor(new Color(150, 90, 50));
        g.fillRect(doorCenter - 12, y + h - 35, 11, 35);
        g.fillRect(doorCenter + 1, y + h - 35, 11, 35);

        g.setFont(new Font("SansSerif", Font.BOLD, 12));
        FontMetrics fm = g.getFontMetrics();
        int tw = fm.stringWidth(name.toUpperCase());
        int signY = y + roofH - 30;
        g.setColor(new Color(15, 85, 50));
        g.fillRoundRect(x + w / 2 - tw / 2 - 10, signY, tw + 20, 20, 8, 8);
        g.setColor(new Color(230, 195, 90));
        g.drawRoundRect(x + w / 2 - tw / 2 - 10, signY, tw + 20, 20, 8, 8);
        g.setColor(Color.WHITE);
        g.drawString(name.toUpperCase(), x + w / 2 - tw / 2, signY + 15);
    }

    // white tower with green glass blocks and a cross
    private void drawTower(Graphics2D g, int cx, int y, int h) {
        int tw = 110;
        g.setColor(new Color(0, 0, 0, 50));
        g.fillRect(cx - tw / 2 + 8, y - 22, tw, h + 22);
        g.setColor(new Color(245, 245, 240));
        g.fillRect(cx - tw / 2, y - 30, tw, h + 30);
        g.setColor(new Color(125, 195, 155));
        g.fillRect(cx - 34, y - 12, 68, h - 46);
        g.setColor(new Color(95, 165, 125));
        for (int i = cx - 34; i < cx + 34; i = i + 8) {
            g.drawLine(i, y - 12, i, y + h - 58);
        }
        for (int j = y - 12; j < y + h - 58; j = j + 8) {
            g.drawLine(cx - 34, j, cx + 34, j);
        }
        g.setColor(Color.WHITE);
        g.fillRect(cx - 3, y - 54, 6, 26);
        g.fillRect(cx - 10, y - 47, 20, 6);
        g.setColor(new Color(180, 180, 180));
        g.drawRect(cx - 3, y - 54, 6, 26);
    }
}
