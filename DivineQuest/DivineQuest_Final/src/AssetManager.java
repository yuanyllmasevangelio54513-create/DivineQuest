import java.awt.image.BufferedImage;
import java.io.File;
import java.util.ArrayList;
import javax.imageio.ImageIO;

public class AssetManager {

    private ArrayList<String> paths = new ArrayList<String>();
    private ArrayList<BufferedImage> images = new ArrayList<BufferedImage>();

    // for loading an image once, then reusing it
    public BufferedImage getImage(String path) {
        if (path == null) {
            return null;
        }
        for (int i = 0; i < paths.size(); i++) {
            if (paths.get(i).equals(path)) {
                return images.get(i);
            }
        }
        BufferedImage img = null;
        File file = new File("assets/" + path);
        if (file.exists()) {
            try {
                img = ImageIO.read(file);
            } catch (Exception e) {
                System.out.println("Cannot load " + path);
            }
        }
        paths.add(path);
        images.add(img);
        return img;
    }
}
