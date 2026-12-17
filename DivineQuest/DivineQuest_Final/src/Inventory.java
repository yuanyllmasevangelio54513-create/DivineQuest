public class Inventory {

    public static final int PENCIL = 0;
    public static final int NOTEBOOK = 1;
    public static final int BOOK = 2;
    public static final int BADGE = 3;
    public static final int STAR = 4;
    public static final int LAPTOP = 5;
    public static final int SNACK = 6;
    public static final int TYPES = 7;

    private String[] names = {"Pencil", "Notebook", "Book", "School Badge", "Golden Star", "Special Laptop", "Canteen Snack"};
    private int[] points = {5, 10, 15, 20, 25, 30, 5};
    private String[] images = {"collectibles/pencil.png", "collectibles/notebook.png", "collectibles/book.png",
            "collectibles/school_badge.png", "collectibles/golden_star.png", "collectibles/laptop.png", "collectibles/food.png"};
    private String[] descriptions = {
            "A sharp pencil for class.",
            "Notes from a busy student.",
            "A book full of knowledge.",
            "A badge of a true DWCC student.",
            "The legendary hidden treasure!",
            "A special laptop from the lab.",
            "Tasty! Restores one heart."};
    private int[] counts = new int[TYPES];

    public void add(int type) {
        counts[type] = counts[type] + 1;
    }

    public void setCount(int type, int amount) {
        counts[type] = amount;
    }

    public int getCount(int type) { return counts[type]; }
    public String getName(int type) { return names[type]; }
    public int getPoints(int type) { return points[type]; }
    public String getImage(int type) { return images[type]; }
    public String getDescription(int type) { return descriptions[type]; }

    public void clear() {
        for (int i = 0; i < TYPES; i++) {
            counts[i] = 0;
        }
    }
}
