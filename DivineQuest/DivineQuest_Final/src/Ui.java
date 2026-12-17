import java.awt.*;
import java.awt.image.BufferedImage;

public class Ui {

    // for the dark green boxes
    public static void drawPanel(Graphics2D g, int x, int y, int w, int h) {
        g.setColor(new Color(12, 40, 26, 248));
        g.fillRoundRect(x, y, w, h, 14, 14);
        g.setColor(new Color(230, 190, 80));
        g.setStroke(new BasicStroke(2));
        g.drawRoundRect(x, y, w, h, 14, 14);
        g.setStroke(new BasicStroke(1));
    }

    // for centered text
    public static void drawCentered(Graphics2D g, String text, Font font, int centerX, int y, Color color) {
        g.setFont(font);
        FontMetrics fm = g.getFontMetrics();
        g.setColor(color);
        g.drawString(text, centerX - fm.stringWidth(text) / 2, y);
    }

    // for long text
    public static void drawWrapped(Graphics2D g, String text, int x, int y, int maxWidth, int lineHeight) {
        FontMetrics fm = g.getFontMetrics();
        String[] words = text.split(" ");
        String line = "";
        for (int i = 0; i < words.length; i++) {
            String test = line + " " + words[i];
            if (line.equals("")) {
                test = words[i];
            }
            if (fm.stringWidth(test) > maxWidth) {
                g.drawString(line, x, y);
                y = y + lineHeight;
                line = words[i];
            } else {
                line = test;
            }
        }
        g.drawString(line, x, y);
    }

    // for pictures that must not be stretched
    public static void drawImageFit(Graphics2D g, BufferedImage img, int x, int y, int w, int h) {
        double scale = (double) w / img.getWidth();
        if ((double) h / img.getHeight() < scale) {
            scale = (double) h / img.getHeight();
        }
        int dw = (int) (img.getWidth() * scale);
        int dh = (int) (img.getHeight() * scale);
        g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
        g.drawImage(img, x + (w - dw) / 2, y + (h - dh) / 2, dw, dh, null);
    }

    // for a background picture that fills the screen
    public static void drawImageCover(Graphics2D g, BufferedImage img, int x, int y, int w, int h) {
        double scale = (double) w / img.getWidth();
        if ((double) h / img.getHeight() > scale) {
            scale = (double) h / img.getHeight();
        }
        int dw = (int) (img.getWidth() * scale);
        int dh = (int) (img.getHeight() * scale);
        g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
        g.setClip(x, y, w, h);
        g.drawImage(img, x + (w - dw) / 2, y + (h - dh) / 2, dw, dh, null);
        g.setClip(null);
    }

    // for sparkles
    public static void drawStar(Graphics2D g, int cx, int cy, int r) {
        int[] xs = {cx, cx + r / 3, cx + r, cx + r / 3, cx, cx - r / 3, cx - r, cx - r / 3};
        int[] ys = {cy - r, cy - r / 3, cy, cy + r / 3, cy + r, cy + r / 3, cy, cy - r / 3};
        g.fillPolygon(xs, ys, 8);
    }

    // for an empty heart
    public static void drawHeartShape(Graphics2D g, int x, int y, int size, Color color) {
        int half = size / 2;
        int[] xs = {x, x + size, x + half};
        int[] ys = {y + size / 3 + 2, y + size / 3 + 2, y + size};
        g.setColor(color);
        g.fillOval(x, y, half + 1, half + 1);
        g.fillOval(x + half - 1, y, half + 1, half + 1);
        g.fillPolygon(xs, ys, 3);
    }
}
