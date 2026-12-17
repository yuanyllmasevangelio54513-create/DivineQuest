import java.awt.*;
import java.awt.image.BufferedImage;
import java.util.ArrayList;

// overlay screens: pause, inventory, journals, map, dialogue, game over, complete, settings
public class Screens {

    private void dim(Graphics2D g, int alpha) {
        g.setColor(new Color(0, 0, 0, alpha));
        g.fillRect(0, 0, GamePanel.WIDTH, GamePanel.HEIGHT);
    }

    public void drawPause(Graphics2D g) {
        dim(g, 160);
        int cx = GamePanel.WIDTH / 2;
        Ui.drawPanel(g, cx - 190, 190, 380, 250);
        Ui.drawCentered(g, "PAUSED", new Font("Serif", Font.BOLD, 40), cx, 250, new Color(250, 210, 90));
        Font f = new Font("SansSerif", Font.PLAIN, 18);
        Ui.drawCentered(g, "ESC  -  Resume", f, cx, 305, Color.WHITE);
        Ui.drawCentered(g, "S  -  Save Game", f, cx, 340, Color.WHITE);
        Ui.drawCentered(g, "Q  -  Quit to Main Menu", f, cx, 375, Color.WHITE);
    }

    public void drawInventory(Graphics2D g, Inventory inv, AssetManager assets) {
        dim(g, 170);
        Ui.drawPanel(g, 130, 50, 700, 540);
        Ui.drawCentered(g, "INVENTORY", new Font("Serif", Font.BOLD, 34), 480, 96, new Color(250, 210, 90));
        for (int i = 0; i < Inventory.TYPES; i++) {
            int y = 120 + i * 62;
            if (inv.getCount(i) > 0) {
                g.setColor(new Color(30, 110, 70, 200));
            } else {
                g.setColor(new Color(0, 0, 0, 90));
            }
            g.fillRoundRect(150, y, 660, 54, 10, 10);

            BufferedImage img = assets.getImage(inv.getImage(i));
            if (img != null) {
                g.drawImage(img, 158, y + 5, 44, 44, null);
            } else {
                g.setColor(new Color(20, 110, 65));
                g.fillRoundRect(162, y + 8, 36, 38, 8, 8);
                g.setColor(new Color(235, 195, 80));
                g.fillRect(178, y + 14, 4, 24);
                g.fillRect(172, y + 20, 16, 4);
            }
            g.setFont(new Font("SansSerif", Font.BOLD, 16));
            g.setColor(Color.WHITE);
            g.drawString(inv.getName(i), 220, y + 24);
            g.setFont(new Font("SansSerif", Font.PLAIN, 13));
            g.setColor(new Color(200, 220, 205));
            g.drawString(inv.getDescription(i) + "  (" + inv.getPoints(i) + " pts each)", 220, y + 44);
            g.setFont(new Font("SansSerif", Font.BOLD, 20));
            g.setColor(new Color(250, 210, 90));
            g.drawString("x " + inv.getCount(i), 740, y + 34);
        }
        Ui.drawCentered(g, "TAB or ESC to close", new Font("SansSerif", Font.ITALIC, 12), 480, 578, new Color(180, 200, 185));
    }

    public void drawDiscoveryJournal(Graphics2D g, ArrayList<CampusLocation> locs, boolean hiddenFound, int selected, AssetManager assets) {
        dim(g, 170);
        Ui.drawPanel(g, 60, 40, 840, 560);
        Ui.drawCentered(g, "DISCOVERY JOURNAL", new Font("Serif", Font.BOLD, 32), 480, 84, new Color(250, 210, 90));

        int count = 0;
        for (int i = 0; i < locs.size(); i++) {
            if (locs.get(i).isDiscovered()) {
                count++;
            }
        }
        if (hiddenFound) {
            count++;
        }
        g.setFont(new Font("SansSerif", Font.PLAIN, 13));
        g.setColor(new Color(190, 215, 195));
        g.drawString("Discovered " + count + " of " + (locs.size() + 1), 90, 108);

        for (int i = 0; i <= locs.size(); i++) {
            int y = 120 + i * 40;
            if (i == selected) {
                g.setColor(new Color(30, 130, 75, 220));
                g.fillRoundRect(80, y, 330, 36, 10, 10);
            }
            String text = "???";
            boolean found = false;
            if (i < locs.size()) {
                found = locs.get(i).isDiscovered();
                if (found) {
                    text = locs.get(i).getName();
                }
            } else {
                found = hiddenFound;
                if (found) {
                    text = "Hidden Treasure";
                }
            }
            g.setFont(new Font("SansSerif", Font.BOLD, 15));
            if (found) {
                g.setColor(new Color(110, 220, 130));
                g.drawString("[x]", 92, y + 24);
                g.setColor(Color.WHITE);
            } else {
                g.setColor(new Color(130, 130, 130));
                g.drawString("[ ]", 92, y + 24);
            }
            g.drawString(text, 130, y + 24);
        }

        // details on the right
        g.setColor(new Color(0, 0, 0, 90));
        g.fillRoundRect(430, 120, 450, 460, 12, 12);
        if (selected < locs.size()) {
            CampusLocation loc = locs.get(selected);
            if (loc.isDiscovered()) {
                g.setFont(new Font("Serif", Font.BOLD, 26));
                g.setColor(new Color(250, 210, 90));
                g.drawString(loc.getName(), 450, 158);
                g.setColor(new Color(20, 30, 25));
                g.fillRect(450, 175, 410, 230);
                BufferedImage photo = assets.getImage(loc.getPhotoPath());
                if (photo != null) {
                    Ui.drawImageFit(g, photo, 450, 175, 410, 230);
                } else {
                    Ui.drawCentered(g, "No photo yet", new Font("SansSerif", Font.PLAIN, 14), 655, 295, new Color(170, 170, 170));
                }
                g.setColor(new Color(230, 195, 90));
                g.drawRect(450, 175, 410, 230);
                g.setFont(new Font("SansSerif", Font.PLAIN, 14));
                g.setColor(Color.WHITE);
                Ui.drawWrapped(g, loc.getDescription(), 450, 435, 410, 20);
                g.setColor(new Color(250, 210, 90));
                g.drawString("Discovery reward: +" + loc.getPoints() + " points", 450, 540);
            } else {
                Ui.drawCentered(g, "Not discovered yet", new Font("SansSerif", Font.ITALIC, 18), 655, 340, new Color(170, 170, 170));
            }
        } else {
            if (hiddenFound) {
                Ui.drawCentered(g, "Hidden Treasure", new Font("Serif", Font.BOLD, 26), 655, 200, new Color(250, 210, 90));
                Ui.drawCentered(g, "You found the Golden Star!  +30 points", new Font("SansSerif", Font.PLAIN, 15), 655, 250, Color.WHITE);
                BufferedImage star = assets.getImage("collectibles/golden_star.png");
                if (star != null) {
                    g.drawImage(star, 595, 290, 120, 120, null);
                }
            } else {
                Ui.drawCentered(g, "Something shiny is hidden on campus...", new Font("SansSerif", Font.ITALIC, 16), 655, 340, new Color(170, 170, 170));
            }
        }
        Ui.drawCentered(g, "W / S choose   J or ESC close", new Font("SansSerif", Font.ITALIC, 12), 480, 590, new Color(180, 200, 185));
    }

    public void drawMissionJournal(Graphics2D g, ArrayList<Mission> missions, String[] givers) {
        dim(g, 170);
        Ui.drawPanel(g, 100, 50, 760, 540);
        Ui.drawCentered(g, "MISSION JOURNAL", new Font("Serif", Font.BOLD, 34), 480, 96, new Color(250, 210, 90));
        for (int i = 0; i < missions.size(); i++) {
            Mission m = missions.get(i);
            int y = 120 + i * 90;
            g.setColor(new Color(0, 0, 0, 90));
            if (m.getState() == Mission.COMPLETE) {
                g.setColor(new Color(30, 110, 70, 200));
            }
            g.fillRoundRect(120, y, 720, 80, 12, 12);

            g.setFont(new Font("SansSerif", Font.BOLD, 17));
            g.setColor(Color.WHITE);
            g.drawString(m.getTitle(), 140, y + 26);

            String status = "Not started - talk to " + givers[i];
            Color statusColor = new Color(170, 170, 170);
            if (m.getState() == Mission.ACTIVE) {
                status = "In progress";
                statusColor = new Color(250, 210, 90);
                if (m.isDone()) {
                    status = "Ready! Return to " + givers[i];
                }
            } else if (m.getState() == Mission.COMPLETE) {
                status = "COMPLETE  (+" + m.getReward() + ")";
                statusColor = new Color(110, 220, 130);
            }
            g.setFont(new Font("SansSerif", Font.BOLD, 13));
            g.setColor(statusColor);
            g.drawString(status, 560, y + 26);

            g.setFont(new Font("SansSerif", Font.PLAIN, 14));
            g.setColor(new Color(215, 230, 220));
            g.drawString(m.getDescription(), 140, y + 50);

            g.setColor(new Color(60, 60, 60));
            g.fillRoundRect(140, y + 60, 300, 10, 6, 6);
            g.setColor(new Color(80, 190, 100));
            g.fillRoundRect(140, y + 60, 300 * m.getProgress() / m.getGoal(), 10, 6, 6);
            g.setFont(new Font("SansSerif", Font.PLAIN, 12));
            g.setColor(Color.WHITE);
            g.drawString(m.getProgress() + "/" + m.getGoal(), 450, y + 70);
        }
        Ui.drawCentered(g, "K or ESC to close", new Font("SansSerif", Font.ITALIC, 12), 480, 578, new Color(180, 200, 185));
    }

    public void drawDialogue(Graphics2D g, String name, String text) {
        Ui.drawPanel(g, 40, 430, 880, 170);
        g.setFont(new Font("Serif", Font.BOLD, 24));
        g.setColor(new Color(250, 210, 90));
        g.drawString(name, 64, 468);
        g.setFont(new Font("SansSerif", Font.PLAIN, 17));
        g.setColor(Color.WHITE);
        Ui.drawWrapped(g, text, 64, 502, 830, 26);
        g.setFont(new Font("SansSerif", Font.ITALIC, 13));
        g.setColor(new Color(190, 215, 195));
        g.drawString("Press E to continue", 740, 586);
    }

    public void drawFullMap(Graphics2D g, CampusMap campus, boolean outside, double px, double py) {
        dim(g, 170);
        int mw = 680;
        int mh = 521;
        int mx = (GamePanel.WIDTH - mw) / 2;
        int my = 80;
        Ui.drawPanel(g, mx - 10, my - 50, mw + 20, mh + 60);
        Ui.drawCentered(g, "CAMPUS MAP  (M to close)", new Font("SansSerif", Font.BOLD, 18), 480, my - 20, new Color(250, 210, 90));
        g.setFont(new Font("SansSerif", Font.ITALIC, 11));
        g.setColor(new Color(180, 200, 185));
        g.drawString("Simplified layout inspired by DWCC - not an exact map", mx, my - 6);
        g.drawImage(campus.getBigMapImage(), mx, my, null);

        double sx = (double) mw / campus.getWidthPx();
        double sy = (double) mh / campus.getHeightPx();
        g.setFont(new Font("SansSerif", Font.BOLD, 12));
        FontMetrics fm = g.getFontMetrics();
        ArrayList<CampusLocation> locs = campus.getLocations();
        for (int i = 0; i < locs.size(); i++) {
            CampusLocation loc = locs.get(i);
            Rectangle a = loc.getArea();
            String label = "???";
            if (loc.isDiscovered()) {
                label = loc.getName();
            }
            int lx = mx + (int) ((a.x + a.width / 2) * sx) - fm.stringWidth(label) / 2;
            int ly = my + (int) ((a.y + a.height / 2) * sy);
            g.setColor(new Color(0, 0, 0, 170));
            g.fillRoundRect(lx - 5, ly - 13, fm.stringWidth(label) + 10, 18, 6, 6);
            if (loc.isDiscovered()) {
                g.setColor(Color.WHITE);
            } else {
                g.setColor(new Color(170, 170, 170));
            }
            g.drawString(label, lx, ly);
        }
        if (outside) {
            int dx = mx + (int) (px * sx);
            int dy = my + (int) (py * sy);
            g.setColor(Color.WHITE);
            g.fillOval(dx - 7, dy - 7, 14, 14);
            g.setColor(new Color(220, 40, 40));
            g.fillOval(dx - 5, dy - 5, 10, 10);
        }
    }

    public void drawGameOver(Graphics2D g, int score) {
        dim(g, 210);
        int cx = GamePanel.WIDTH / 2;
        Ui.drawPanel(g, cx - 250, 180, 500, 280);
        Ui.drawCentered(g, "GAME OVER", new Font("Serif", Font.BOLD, 56), cx, 270, new Color(230, 70, 70));
        Ui.drawCentered(g, "You ran out of hearts. Stay away from danger zones!", new Font("SansSerif", Font.PLAIN, 15), cx, 310, Color.WHITE);
        Ui.drawCentered(g, "Final score: " + score, new Font("SansSerif", Font.BOLD, 22), cx, 355, new Color(250, 210, 90));
        Ui.drawCentered(g, "Press ENTER for the main menu (use Continue to load your save)", new Font("SansSerif", Font.ITALIC, 13), cx, 420, new Color(190, 215, 195));
    }

    public void drawComplete(Graphics2D g, int score, Inventory inv, AssetManager assets, int tick) {
        dim(g, 200);
        int cx = GamePanel.WIDTH / 2;
        Ui.drawPanel(g, cx - 300, 100, 600, 420);
        for (int i = 0; i < 12; i++) {
            g.setColor(new Color(255, 215, 90, 120));
            Ui.drawStar(g, 200 + (i * 83) % 560, 130 + (i * 61 + tick / 3) % 360, 4 + i % 3);
        }
        Ui.drawCentered(g, "CONGRATULATIONS!", new Font("Serif", Font.BOLD, 46), cx, 170, new Color(250, 210, 90));
        Ui.drawCentered(g, "You completed every mission at DWCC!", new Font("SansSerif", Font.PLAIN, 18), cx, 205, Color.WHITE);
        BufferedImage flag = assets.getImage("ui/finish_flag.png");
        if (flag != null) {
            g.drawImage(flag, cx - 70, 225, 140, 140, null);
        }
        Ui.drawCentered(g, "Final score: " + score, new Font("SansSerif", Font.BOLD, 26), cx, 400, new Color(250, 210, 90));
        int total = 0;
        for (int i = 0; i < Inventory.TYPES; i++) {
            total = total + inv.getCount(i);
        }
        Ui.drawCentered(g, "Items collected: " + total, new Font("SansSerif", Font.PLAIN, 16), cx, 432, Color.WHITE);
        Ui.drawCentered(g, "Press ENTER for the main menu", new Font("SansSerif", Font.ITALIC, 13), cx, 490, new Color(190, 215, 195));
    }

    public void drawSettings(Graphics2D g, boolean hints, boolean saveExists) {
        g.setColor(new Color(10, 50, 30));
        g.fillRect(0, 0, GamePanel.WIDTH, GamePanel.HEIGHT);
        Ui.drawPanel(g, 160, 50, 640, 540);
        Ui.drawCentered(g, "SETTINGS", new Font("Serif", Font.BOLD, 38), 480, 100, new Color(250, 210, 90));

        String[] keys = {"W A S D", "E", "SPACE", "TAB", "J", "K", "M", "ESC"};
        String[] what = {"Move", "Interact / talk / enter doors", "Same as E", "Inventory", "Discovery Journal",
                "Mission Journal", "Campus map", "Pause"};
        g.setFont(new Font("SansSerif", Font.BOLD, 15));
        for (int i = 0; i < keys.length; i++) {
            g.setColor(new Color(250, 210, 90));
            g.drawString(keys[i], 220, 150 + i * 30);
            g.setColor(Color.WHITE);
            g.drawString(what[i], 360, 150 + i * 30);
        }

        String hintText = "OFF";
        if (hints) {
            hintText = "ON";
        }
        g.setColor(Color.WHITE);
        g.drawString("H  -  Control hints on screen: " + hintText, 220, 440);
        String saveText = "no save found";
        if (saveExists) {
            saveText = "save found";
        }
        g.drawString("D  -  Delete saved game (" + saveText + ")", 220, 475);
        Ui.drawCentered(g, "ESC to go back", new Font("SansSerif", Font.ITALIC, 13), 480, 560, new Color(190, 215, 195));
    }
}
