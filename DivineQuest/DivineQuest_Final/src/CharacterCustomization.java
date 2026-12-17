import java.awt.*;

public class CharacterCustomization {

    public static final int DOWN = 0;
    public static final int UP = 1;
    public static final int LEFT = 2;
    public static final int RIGHT = 3;

    private int gender = 0;
    private int hair = 0;
    private int skin = 1;
    private int uniform = 0;
    private int accessory = 2;

    public static String[] genderNames = {"Boy", "Girl"};
    public static String[] hairNames = {"Short", "Long", "Spiky"};
    public static String[] skinNames = {"Light", "Tan", "Brown", "Dark"};
    public static String[] uniformNames = {"DWCC Regular (Old Design)", "Criminology Uniform", "Tourism Uniform",
            "PE Uniform", "Organization Shirt", "Casual Attire"};
    public static String[] accessoryNames = {"None", "Glasses", "Backpack", "Cap"};

    private Color[] skinColors = {new Color(240, 205, 170), new Color(222, 172, 128),
            new Color(180, 125, 85), new Color(120, 80, 55)};

    public int getGender() { return gender; }
    public int getHair() { return hair; }
    public int getSkin() { return skin; }
    public int getUniform() { return uniform; }
    public int getAccessory() { return accessory; }

    public void setGender(int gender) { this.gender = gender; }
    public void setHair(int hair) { this.hair = hair; }
    public void setSkin(int skin) { this.skin = skin; }
    public void setUniform(int uniform) { this.uniform = uniform; }
    public void setAccessory(int accessory) { this.accessory = accessory; }

    public void setAll(int gender, int hair, int skin, int uniform, int accessory) {
        this.gender = gender;
        this.hair = hair;
        this.skin = skin;
        this.uniform = uniform;
        this.accessory = accessory;
    }

    // for the selection screen: change one option by +1 or -1
    public void change(int row, int amount) {
        if (row == 0) {
            gender = wrap(gender + amount, 2);
            hair = gender;
        } else if (row == 1) {
            hair = wrap(hair + amount, 3);
        } else if (row == 2) {
            skin = wrap(skin + amount, 4);
        } else if (row == 3) {
            uniform = wrap(uniform + amount, 6);
        } else if (row == 4) {
            accessory = wrap(accessory + amount, 4);
        }
    }

    private int wrap(int value, int size) {
        if (value < 0) {
            return size - 1;
        }
        if (value >= size) {
            return 0;
        }
        return value;
    }

    public boolean isFromPhoto() {
        return uniform <= 2;
    }

    // bx = center x, by = bottom of the feet
    public void draw(Graphics2D g, int bx, int by, int dir, int frame, boolean moving) {
        Color skinColor = skinColors[skin];
        Color hairColor = new Color(35, 28, 25);
        if (gender == 1) {
            hairColor = new Color(50, 33, 28);
        }

        // colors of the chosen uniform
        Color shirt = new Color(245, 243, 225);
        Color pants = new Color(40, 95, 90);
        Color trim = new Color(20, 120, 65);
        boolean longSleeves = false;
        if (uniform == 1) {
            shirt = new Color(25, 70, 200);
            pants = new Color(70, 70, 105);
            trim = new Color(235, 195, 60);
        } else if (uniform == 2) {
            shirt = new Color(30, 40, 90);
            pants = new Color(30, 40, 90);
            trim = new Color(170, 200, 235);
            longSleeves = true;
        } else if (uniform == 3) {
            shirt = new Color(40, 150, 80);
            pants = new Color(90, 90, 105);
            trim = Color.WHITE;
        } else if (uniform == 4) {
            shirt = new Color(240, 200, 40);
            pants = new Color(60, 90, 150);
            trim = new Color(20, 120, 65);
        } else if (uniform == 5) {
            shirt = new Color(140, 150, 160);
            pants = new Color(60, 80, 130);
            trim = new Color(110, 120, 130);
            longSleeves = true;
        }
        boolean skirt = (gender == 1 && uniform <= 2);
        Color skirtColor = new Color(170, 205, 160);
        if (uniform == 1) {
            skirtColor = new Color(30, 50, 120);
        } else if (uniform == 2) {
            skirtColor = new Color(30, 40, 90);
        }

        int step = 0;
        if (moving && frame == 1) {
            step = 3;
        }
        if (moving && frame == 3) {
            step = -3;
        }

        // shadow
        g.setColor(new Color(0, 0, 0, 60));
        g.fillOval(bx - 12, by - 6, 24, 9);

        // legs
        Color legColor = pants;
        if (skirt) {
            legColor = skinColor;
        }
        if (dir == LEFT || dir == RIGHT) {
            g.setColor(legColor);
            g.fillRect(bx - 4 + step, by - 16, 6, 14);
            g.fillRect(bx - 2 - step, by - 16, 6, 14);
            g.setColor(new Color(30, 30, 30));
            g.fillRect(bx - 4 + step, by - 4, 7, 4);
            g.fillRect(bx - 2 - step, by - 4, 7, 4);
        } else {
            int liftL = 0;
            int liftR = 0;
            if (step > 0) {
                liftL = 2;
            }
            if (step < 0) {
                liftR = 2;
            }
            g.setColor(legColor);
            g.fillRect(bx - 7, by - 16, 6, 14 - liftL);
            g.fillRect(bx + 1, by - 16, 6, 14 - liftR);
            g.setColor(new Color(30, 30, 30));
            g.fillRect(bx - 7, by - 4 - liftL, 6, 4);
            g.fillRect(bx + 1, by - 4 - liftR, 6, 4);
        }

        // backpack on the side
        if (accessory == 2 && (dir == LEFT || dir == RIGHT)) {
            g.setColor(new Color(215, 120, 80));
            int packX = bx - 12;
            if (dir == LEFT) {
                packX = bx + 6;
            }
            g.fillRoundRect(packX, by - 31, 6, 14, 4, 4);
        }

        // body
        g.setColor(shirt);
        g.fillRoundRect(bx - 10, by - 33, 20, 19, 7, 7);
        g.setColor(new Color(0, 0, 0, 40));
        g.drawRoundRect(bx - 10, by - 33, 20, 19, 7, 7);

        if (skirt) {
            int[] sxs = {bx - 9, bx + 9, bx + 12, bx - 12};
            int[] sys = {by - 18, by - 18, by - 8, by - 8};
            g.setColor(skirtColor);
            g.fillPolygon(sxs, sys, 4);
            if (uniform == 0) {
                g.setColor(new Color(120, 165, 115));
                for (int i = -9; i <= 9; i += 6) {
                    g.drawLine(bx + i, by - 18, bx + i + i / 4, by - 8);
                }
                g.drawLine(bx - 11, by - 13, bx + 11, by - 13);
            }
        }

        if (dir == DOWN) {
            if (uniform == 0) {
                g.setColor(trim);
                g.drawLine(bx - 4, by - 33, bx, by - 22);
                g.drawLine(bx + 4, by - 33, bx, by - 22);
                g.setColor(Color.WHITE);
                g.fillRect(bx - 3, by - 24, 6, 8);
                g.setColor(trim);
                g.drawRect(bx - 3, by - 24, 6, 8);
            } else if (uniform == 1) {
                g.setColor(new Color(20, 30, 80));
                g.fillRect(bx - 2, by - 33, 4, 15);
                g.setColor(trim);
                g.fillRect(bx - 9, by - 31, 3, 2);
                g.fillRect(bx + 6, by - 31, 3, 2);
                g.setColor(new Color(20, 30, 70));
                g.fillRect(bx - 10, by - 17, 20, 3);
                g.setColor(new Color(220, 190, 90));
                g.fillRect(bx - 2, by - 17, 4, 3);
            } else if (uniform == 2) {
                g.setColor(trim);
                int[] vx = {bx - 5, bx + 5, bx};
                int[] vy = {by - 33, by - 33, by - 22};
                g.fillPolygon(vx, vy, 3);
                if (gender == 1) {
                    g.fillOval(bx - 6, by - 31, 12, 7);
                }
            } else if (uniform == 3) {
                g.setColor(Color.WHITE);
                g.fillRect(bx - 10, by - 25, 20, 3);
            } else if (uniform == 4) {
                g.setColor(trim);
                g.fillOval(bx - 3, by - 28, 7, 7);
            } else if (uniform == 5) {
                g.setColor(trim);
                g.fillRect(bx - 6, by - 22, 12, 6);
            }
            if (accessory == 2) {
                g.setColor(new Color(215, 120, 80));
                g.fillRect(bx - 8, by - 33, 2, 14);
                g.fillRect(bx + 6, by - 33, 2, 14);
            }
        } else if (dir == UP) {
            if (uniform == 1) {
                g.setColor(trim);
                g.fillRect(bx - 9, by - 33, 3, 2);
                g.fillRect(bx + 6, by - 33, 3, 2);
            }
            if (accessory == 2) {
                g.setColor(new Color(215, 120, 80));
                g.fillRoundRect(bx - 9, by - 32, 18, 16, 6, 6);
                g.setColor(new Color(180, 90, 55));
                g.drawRoundRect(bx - 9, by - 32, 18, 16, 6, 6);
            }
        }

        // arms
        int sleeve = 7;
        if (longSleeves) {
            sleeve = 12;
        }
        int swing = 0;
        if (step > 0) {
            swing = 2;
        }
        if (step < 0) {
            swing = -2;
        }
        if (dir == DOWN || dir == UP) {
            g.setColor(shirt);
            g.fillRect(bx - 13, by - 32 + swing, 4, sleeve);
            g.fillRect(bx + 9, by - 32 - swing, 4, sleeve);
            g.setColor(skinColor);
            g.fillRect(bx - 13, by - 32 + sleeve + swing, 4, 13 - sleeve);
            g.fillRect(bx + 9, by - 32 + sleeve - swing, 4, 13 - sleeve);
        } else {
            g.setColor(shirt);
            g.fillRect(bx - 2 + step, by - 31, 4, sleeve);
            g.setColor(skinColor);
            g.fillRect(bx - 2 + step, by - 31 + sleeve, 4, 13 - sleeve);
        }

        // head
        g.setColor(skinColor);
        g.fillOval(bx - 9, by - 50, 18, 18);

        // hair
        g.setColor(hairColor);
        if (dir == UP) {
            g.fillOval(bx - 10, by - 52, 20, 19);
            if (hair == 1) {
                g.fillRoundRect(bx - 10, by - 46, 20, 20, 8, 8);
            }
        } else {
            g.fillArc(bx - 10, by - 53, 20, 16, 0, 180);
            if (dir == DOWN) {
                g.fillRect(bx - 10, by - 46, 3, 6);
                g.fillRect(bx + 7, by - 46, 3, 6);
                if (hair == 1) {
                    g.fillRect(bx - 11, by - 46, 4, 18);
                    g.fillRect(bx + 7, by - 46, 4, 18);
                }
            } else if (dir == LEFT) {
                g.fillRect(bx + 2, by - 46, 8, 9);
                if (hair == 1) {
                    g.fillRect(bx + 2, by - 46, 8, 20);
                }
            } else {
                g.fillRect(bx - 10, by - 46, 8, 9);
                if (hair == 1) {
                    g.fillRect(bx - 10, by - 46, 8, 20);
                }
            }
        }
        if (hair == 2) {
            int[] tx = {bx - 8, bx - 5, bx - 2, bx + 1, bx + 4, bx + 8};
            int[] ty = {by - 50, by - 57, by - 51, by - 58, by - 51, by - 56};
            g.fillPolygon(tx, ty, 6);
        }

        // face
        g.setColor(new Color(35, 25, 20));
        if (dir == DOWN) {
            g.fillRect(bx - 5, by - 41, 3, 4);
            g.fillRect(bx + 2, by - 41, 3, 4);
        } else if (dir == LEFT) {
            g.fillRect(bx - 7, by - 41, 3, 4);
        } else if (dir == RIGHT) {
            g.fillRect(bx + 4, by - 41, 3, 4);
        }

        // glasses
        if (accessory == 1 && dir != UP) {
            g.setColor(new Color(30, 30, 30));
            if (dir == DOWN) {
                g.drawRect(bx - 7, by - 43, 6, 6);
                g.drawRect(bx + 1, by - 43, 6, 6);
                g.drawLine(bx - 1, by - 41, bx + 1, by - 41);
            } else if (dir == LEFT) {
                g.drawRect(bx - 9, by - 43, 6, 6);
            } else {
                g.drawRect(bx + 3, by - 43, 6, 6);
            }
        }

        // cap (accessory or tourism girl uniform)
        boolean cap = (accessory == 3);
        Color capColor = new Color(20, 110, 65);
        if (uniform == 2 && gender == 1) {
            cap = true;
            capColor = new Color(30, 40, 90);
        }
        if (cap) {
            g.setColor(capColor);
            g.fillArc(bx - 10, by - 54, 20, 16, 0, 180);
            if (dir == DOWN) {
                g.fillRect(bx - 10, by - 46, 20, 3);
            } else if (dir == LEFT) {
                g.fillRect(bx - 14, by - 46, 8, 3);
            } else if (dir == RIGHT) {
                g.fillRect(bx + 6, by - 46, 8, 3);
            }
        }
    }
}
