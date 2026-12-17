import java.io.*;
import java.util.ArrayList;

public class SaveManager {

    private String fileName = "savegame.txt";
    private int score = 0;
    private int hearts = 3;
    private boolean hiddenFound = false;

    public int getScore() { return score; }
    public int getHearts() { return hearts; }
    public boolean isHiddenFound() { return hiddenFound; }

    public boolean saveExists() {
        File f = new File(fileName);
        return f.exists();
    }

    public void deleteSave() {
        File f = new File(fileName);
        if (f.exists()) {
            f.delete();
        }
    }

    // writes everything into one text file
    public boolean save(CharacterCustomization look, int score, int hearts, boolean hiddenFound, Inventory inventory,
                        ArrayList<CampusLocation> locations, ArrayList<Mission> missions, ArrayList<GameArea> areas) {
        try {
            PrintWriter out = new PrintWriter(new FileWriter(fileName));
            out.println("look=" + look.getGender() + "," + look.getHair() + "," + look.getSkin() + ","
                    + look.getUniform() + "," + look.getAccessory());
            out.println("score=" + score);
            out.println("hearts=" + hearts);
            out.println("hidden=" + hiddenFound);

            String line = "inventory=";
            for (int i = 0; i < Inventory.TYPES; i++) {
                line = line + inventory.getCount(i) + ",";
            }
            out.println(line);

            line = "discovered=";
            for (int i = 0; i < locations.size(); i++) {
                if (locations.get(i).isDiscovered()) {
                    line = line + "1,";
                } else {
                    line = line + "0,";
                }
            }
            out.println(line);

            line = "missions=";
            for (int i = 0; i < missions.size(); i++) {
                line = line + missions.get(i).getState() + ",";
            }
            out.println(line);

            for (int a = 0; a < areas.size(); a++) {
                line = "area" + a + "=";
                ArrayList<Collectible> items = areas.get(a).getCollectibles();
                for (int i = 0; i < items.size(); i++) {
                    if (items.get(i).isCollected()) {
                        line = line + "1,";
                    } else {
                        line = line + "0,";
                    }
                }
                out.println(line);
            }
            out.close();
            return true;
        } catch (IOException e) {
            return false;
        }
    }

    // reads the file and fills the objects
    public boolean load(CharacterCustomization look, Inventory inventory, ArrayList<CampusLocation> locations,
                        ArrayList<Mission> missions, ArrayList<GameArea> areas) {
        try {
            BufferedReader in = new BufferedReader(new FileReader(fileName));
            String line = in.readLine();
            while (line != null) {
                int eq = line.indexOf("=");
                if (eq > 0) {
                    String key = line.substring(0, eq);
                    String value = line.substring(eq + 1);
                    readLine(key, value, look, inventory, locations, missions, areas);
                }
                line = in.readLine();
            }
            in.close();
            return true;
        } catch (Exception e) {
            return false;
        }
    }

    private void readLine(String key, String value, CharacterCustomization look, Inventory inventory,
                          ArrayList<CampusLocation> locations, ArrayList<Mission> missions, ArrayList<GameArea> areas) {
        String[] parts = value.split(",");
        if (key.equals("look")) {
            look.setAll(Integer.parseInt(parts[0]), Integer.parseInt(parts[1]), Integer.parseInt(parts[2]),
                    Integer.parseInt(parts[3]), Integer.parseInt(parts[4]));
        } else if (key.equals("score")) {
            score = Integer.parseInt(value);
        } else if (key.equals("hearts")) {
            hearts = Integer.parseInt(value);
        } else if (key.equals("hidden")) {
            hiddenFound = value.equals("true");
        } else if (key.equals("inventory")) {
            for (int i = 0; i < Inventory.TYPES && i < parts.length; i++) {
                inventory.setCount(i, Integer.parseInt(parts[i]));
            }
        } else if (key.equals("discovered")) {
            for (int i = 0; i < locations.size() && i < parts.length; i++) {
                locations.get(i).setDiscovered(parts[i].equals("1"));
            }
        } else if (key.equals("missions")) {
            for (int i = 0; i < missions.size() && i < parts.length; i++) {
                missions.get(i).setState(Integer.parseInt(parts[i]));
            }
        } else if (key.startsWith("area")) {
            int a = Integer.parseInt(key.substring(4));
            if (a < areas.size()) {
                ArrayList<Collectible> items = areas.get(a).getCollectibles();
                for (int i = 0; i < items.size() && i < parts.length; i++) {
                    items.get(i).setCollected(parts[i].equals("1"));
                }
            }
        }
    }
}
