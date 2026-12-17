import java.awt.*;
import java.awt.event.*;
import java.util.ArrayList;
import javax.swing.JPanel;
import javax.swing.Timer;

public class GamePanel extends JPanel implements ActionListener, KeyListener, MouseListener, MouseMotionListener {

    public static final int WIDTH = 960;
    public static final int HEIGHT = 640;

    public static final int MENU = 0;
    public static final int SELECT = 1;
    public static final int PLAYING = 2;
    public static final int PAUSED = 3;
    public static final int MAP = 4;
    public static final int INVENTORY = 5;
    public static final int JOURNAL = 6;
    public static final int MISSIONS = 7;
    public static final int DIALOGUE = 8;
    public static final int GAMEOVER = 9;
    public static final int COMPLETE = 10;
    public static final int SETTINGS = 11;

    private int state = MENU;
    private Timer timer;
    private int tick = 0;

    private AssetManager assets = new AssetManager();
    private MainMenu menu = new MainMenu();
    private Hud hud = new Hud();
    private Screens screens = new Screens();
    private SaveManager saveManager = new SaveManager();
    private CollisionManager collisions = new CollisionManager();
    private CharacterCustomization selectedLook = new CharacterCustomization();
    private CharacterSelect select;
    private boolean startAfterSelect = false;

    private CampusMap campus;
    private ArrayList<Interior> interiors = new ArrayList<Interior>();
    private ArrayList<GameArea> areas = new ArrayList<GameArea>();
    private GameArea currentArea;
    private Interior currentInterior = null;
    private Player player;
    private Inventory inventory = new Inventory();
    private ArrayList<Mission> missions = new ArrayList<Mission>();
    private String[] givers = {"Mark", "Ana", "Sir Cruz", "Kuya Ben", "Ate Lia"};

    private boolean up, down, left, right;
    private double camX, camY;
    private int score = 0;
    private int hearts = 3;
    private boolean hiddenFound = false;
    private int invincible = 0;
    private double lastSafeX, lastSafeY;
    private boolean hints = true;

    private String toastText = "";
    private int toastTimer = 0;
    private String areaName = "";
    private String prompt = "";
    private CampusLocation nearDoor = null;
    private NPC nearNpc = null;
    private boolean nearExit = false;
    private int journalSelected = 0;
    private String dialogueName = "";
    private String dialogueText = "";

    private int fade = 0;
    private Interior pendingInterior = null;

    public GamePanel() {
        setPreferredSize(new Dimension(WIDTH, HEIGHT));
        setBackground(Color.BLACK);
        setFocusable(true);
        setFocusTraversalKeysEnabled(false);
        addKeyListener(this);
        addMouseListener(this);
        addMouseMotionListener(this);
        select = new CharacterSelect(selectedLook);
        timer = new Timer(16, this);
    }

    public void startGame() {
        timer.start();
        requestFocusInWindow();
    }

    // ---------- starting a game ----------
    private void createWorld() {
        campus = new CampusMap();
        interiors.clear();
        areas.clear();
        areas.add(campus);
        for (int i = 0; i < 6; i++) {
            Interior in = new Interior(i, campus.getLocations().get(i));
            interiors.add(in);
            areas.add(in);
        }
        inventory.clear();
        createMissions();
        score = 0;
        hearts = 3;
        hiddenFound = false;
        invincible = 0;
        currentArea = campus;
        currentInterior = null;
        fade = 0;
        player = new Player(29.5 * 32 - 11, 41 * 32, selectedLook);
        lastSafeX = 29.5 * 32 - 11;
        lastSafeY = 41 * 32;
        snapCamera();
    }

    private void createMissions() {
        missions.clear();
        missions.add(new Mission("Lost Notebook", "Collect three notebooks for Mark.", 3, 50));
        missions.add(new Mission("Library Explorer", "Discover the Library.", 1, 50));
        missions.add(new Mission("Technology Hunt", "Find the special laptop in the Computer Lab.", 1, 50));
        missions.add(new Mission("Campus Explorer", "Discover five locations.", 5, 50));
        missions.add(new Mission("Golden Treasure", "Find the hidden Golden Star.", 1, 100));
    }

    private void newGame() {
        createWorld();
        state = PLAYING;
        showToast("Welcome to DWCC! Look for students with a ! above them.");
    }

    private void continueGame() {
        if (!saveManager.saveExists()) {
            showToast("No saved game found.");
            return;
        }
        createWorld();
        boolean ok = saveManager.load(selectedLook, inventory, campus.getLocations(), missions, areas);
        if (!ok) {
            showToast("Could not load the save file.");
            return;
        }
        score = saveManager.getScore();
        hearts = saveManager.getHearts();
        hiddenFound = saveManager.isHiddenFound();
        if (hearts <= 0) {
            hearts = 3;
        }
        state = PLAYING;
        showToast("Game loaded.");
    }

    private void saveGame() {
        boolean ok = saveManager.save(selectedLook, score, hearts, hiddenFound, inventory,
                campus.getLocations(), missions, areas);
        if (ok) {
            showToast("Game saved.");
        } else {
            showToast("Could not save the game.");
        }
    }

    // ---------- game loop ----------
    public void actionPerformed(ActionEvent e) {
        tick++;
        if (toastTimer > 0) {
            toastTimer--;
        }
        if (state == MENU) {
            menu.update();
        } else if (state == SELECT) {
            select.update();
        } else if (state == PLAYING) {
            updateGame();
        }
        repaint();
    }

    private void updateGame() {
        if (fade > 0) {
            fade--;
            if (fade == 15) {
                doTransition();
            }
            return;
        }
        if (invincible > 0) {
            invincible--;
        }
        player.update(up, down, left, right, currentArea, collisions);
        checkItems();
        checkHazards();
        checkPlaces();
        updateMissions();
        updateCamera();
    }

    private void checkItems() {
        ArrayList<Collectible> items = currentArea.getCollectibles();
        for (int i = 0; i < items.size(); i++) {
            Collectible c = items.get(i);
            if (!c.isCollected() && c.getBox().intersects(player.getHitbox())) {
                collect(c);
            }
        }
    }

    private void collect(Collectible c) {
        c.setCollected(true);
        int type = c.getType();
        inventory.add(type);
        int points = inventory.getPoints(type);
        score = score + points;
        String text = "+" + points + "  " + inventory.getName(type);
        if (type == Inventory.SNACK && hearts < 3) {
            hearts++;
            text = text + "  (+1 heart)";
        }
        if (type == Inventory.STAR) {
            hiddenFound = true;
            score = score + 30;
            text = "Hidden treasure discovered!  +30 bonus";
        }
        showToast(text);
    }

    private void checkHazards() {
        Rectangle feet = player.getHitbox();
        boolean touching = false;
        ArrayList<Rectangle> hazards = currentArea.getHazards();
        for (int i = 0; i < hazards.size(); i++) {
            if (hazards.get(i).intersects(feet)) {
                touching = true;
            }
        }
        if (!touching) {
            lastSafeX = feet.x;
            lastSafeY = feet.y;
            return;
        }
        if (invincible == 0) {
            hearts--;
            invincible = 90;
            player.setPosition(lastSafeX, lastSafeY);
            showToast("Ouch! Danger zone  -1 heart");
            if (hearts <= 0) {
                hearts = 0;
                clearMovement();
                state = GAMEOVER;
            }
        } else {
            player.setPosition(lastSafeX, lastSafeY);
        }
    }

    // finds the door, npc or exit near the player
    private void checkPlaces() {
        Rectangle feet = player.getHitbox();
        nearDoor = null;
        nearNpc = null;
        nearExit = false;
        prompt = "";

        if (currentInterior == null) {
            areaName = "Campus Walkway";
            ArrayList<CampusLocation> locs = campus.getLocations();
            for (int i = 0; i < locs.size(); i++) {
                CampusLocation loc = locs.get(i);
                if (loc.isBuilding()) {
                    if (loc.getDoor().intersects(feet)) {
                        nearDoor = loc;
                        areaName = loc.getName() + " (entrance)";
                    }
                } else if (loc.getArea().contains(player.getCenterX(), player.getCenterY())) {
                    areaName = loc.getName();
                    if (!loc.isDiscovered()) {
                        discover(loc);
                    }
                }
            }
        } else {
            areaName = currentInterior.getName();
            if (currentInterior.getExitZone().intersects(feet)) {
                nearExit = true;
            }
        }

        ArrayList<NPC> npcs = currentArea.getNpcs();
        for (int i = 0; i < npcs.size(); i++) {
            NPC n = npcs.get(i);
            Rectangle box = n.getHitbox();
            double dx = player.getCenterX() - (box.x + 11);
            double dy = player.getCenterY() - (box.y + 7);
            if (Math.sqrt(dx * dx + dy * dy) < 52) {
                nearNpc = n;
            }
        }

        if (nearNpc != null) {
            prompt = "E - Talk to " + nearNpc.getName();
        } else if (nearDoor != null) {
            prompt = "E - Enter " + nearDoor.getName();
        } else if (nearExit) {
            prompt = "E - Leave building";
        }
    }

    private void discover(CampusLocation loc) {
        loc.setDiscovered(true);
        score = score + loc.getPoints();
        showToast("Discovered: " + loc.getName() + "   +" + loc.getPoints());
    }

    private int countDiscovered() {
        int count = 0;
        ArrayList<CampusLocation> locs = campus.getLocations();
        for (int i = 0; i < locs.size(); i++) {
            if (locs.get(i).isDiscovered()) {
                count++;
            }
        }
        return count;
    }

    private void updateMissions() {
        missions.get(0).setProgress(inventory.getCount(Inventory.NOTEBOOK));
        if (campus.getLocations().get(0).isDiscovered()) {
            missions.get(1).setProgress(1);
        }
        missions.get(2).setProgress(inventory.getCount(Inventory.LAPTOP));
        missions.get(3).setProgress(countDiscovered());
        missions.get(4).setProgress(inventory.getCount(Inventory.STAR));
    }

    private Mission getActiveMission() {
        for (int i = 0; i < missions.size(); i++) {
            if (missions.get(i).getState() == Mission.ACTIVE) {
                return missions.get(i);
            }
        }
        return null;
    }

    private boolean allMissionsComplete() {
        for (int i = 0; i < missions.size(); i++) {
            if (missions.get(i).getState() != Mission.COMPLETE) {
                return false;
            }
        }
        return true;
    }

    // ---------- interaction ----------
    private void interact() {
        if (fade > 0) {
            return;
        }
        if (nearNpc != null) {
            talkTo(nearNpc);
        } else if (nearDoor != null) {
            int index = campus.getLocations().indexOf(nearDoor);
            pendingInterior = interiors.get(index);
            fade = 30;
            clearMovement();
        } else if (nearExit) {
            pendingInterior = null;
            fade = 30;
            clearMovement();
        }
    }

    private void doTransition() {
        if (pendingInterior != null) {
            currentInterior = pendingInterior;
            currentArea = currentInterior;
            player.setPosition(15 * 32 - 11, 17 * 32);
            CampusLocation loc = currentInterior.getLocation();
            if (!loc.isDiscovered()) {
                discover(loc);
            }
        } else {
            Rectangle door = currentInterior.getLocation().getDoor();
            currentInterior = null;
            currentArea = campus;
            player.setPosition(door.x + 21, door.y + 8);
        }
        lastSafeX = player.getHitbox().x;
        lastSafeY = player.getHitbox().y;
        snapCamera();
    }

    private void talkTo(NPC npc) {
        updateMissions();
        Mission m = missions.get(npc.getMissionIndex());
        dialogueName = npc.getName();
        if (m.getState() == Mission.NOT_STARTED) {
            m.setState(Mission.ACTIVE);
            if (m.isDone()) {
                dialogueText = "You already have what I need! " + completeMission(m, npc);
            } else {
                dialogueText = npc.getIntroText() + "  [New mission: " + m.getTitle() + "]";
            }
        } else if (m.getState() == Mission.ACTIVE) {
            if (m.isDone()) {
                dialogueText = completeMission(m, npc);
            } else {
                dialogueText = npc.getReminderText() + "  (Progress " + m.getProgress() + "/" + m.getGoal() + ")";
            }
        } else {
            dialogueText = npc.getDoneText();
        }
        clearMovement();
        state = DIALOGUE;
    }

    private String completeMission(Mission m, NPC npc) {
        m.setState(Mission.COMPLETE);
        score = score + m.getReward();
        showToast("Mission complete: " + m.getTitle() + "  +" + m.getReward());
        saveGame();
        return npc.getDoneText() + "  (+" + m.getReward() + " points)";
    }

    private void closeDialogue() {
        state = PLAYING;
        if (allMissionsComplete()) {
            state = COMPLETE;
        }
    }

    // ---------- camera ----------
    private void snapCamera() {
        camX = player.getCenterX() - WIDTH / 2.0;
        camY = player.getCenterY() - HEIGHT / 2.0;
        clampCamera();
    }

    private void updateCamera() {
        double targetX = player.getCenterX() - WIDTH / 2.0;
        double targetY = player.getCenterY() - HEIGHT / 2.0;
        camX = camX + (targetX - camX) * 0.12;
        camY = camY + (targetY - camY) * 0.12;
        clampCamera();
    }

    private void clampCamera() {
        double maxX = currentArea.getWidthPx() - WIDTH;
        double maxY = currentArea.getHeightPx() - HEIGHT;
        if (camX > maxX) {
            camX = maxX;
        }
        if (camY > maxY) {
            camY = maxY;
        }
        if (camX < 0) {
            camX = 0;
        }
        if (camY < 0) {
            camY = 0;
        }
    }

    private void showToast(String text) {
        toastText = text;
        toastTimer = 160;
    }

    private void clearMovement() {
        up = false;
        down = false;
        left = false;
        right = false;
    }

    // ---------- menu choices ----------
    private void handleMenuChoice(int choice) {
        if (choice == MainMenu.NEW_GAME) {
            startAfterSelect = true;
            state = SELECT;
        } else if (choice == MainMenu.CONTINUE) {
            continueGame();
        } else if (choice == MainMenu.CHARACTER) {
            startAfterSelect = false;
            state = SELECT;
        } else if (choice == MainMenu.SETTINGS) {
            state = SETTINGS;
        } else if (choice == MainMenu.EXIT) {
            System.exit(0);
        }
    }

    private void confirmCharacter() {
        if (startAfterSelect) {
            newGame();
        } else {
            state = MENU;
            showToast("Character saved. Start a New Game to play.");
        }
    }

    // ---------- keyboard ----------
    public void keyPressed(KeyEvent e) {
        int code = e.getKeyCode();

        if (state == MENU) {
            handleMenuChoice(menu.keyPressed(code));
        } else if (state == SELECT) {
            int result = select.keyPressed(code);
            if (result == 1) {
                confirmCharacter();
            } else if (result == 2) {
                state = MENU;
            }
        } else if (state == PLAYING) {
            if (code == KeyEvent.VK_W || code == KeyEvent.VK_UP) {
                up = true;
            }
            if (code == KeyEvent.VK_S || code == KeyEvent.VK_DOWN) {
                down = true;
            }
            if (code == KeyEvent.VK_A || code == KeyEvent.VK_LEFT) {
                left = true;
            }
            if (code == KeyEvent.VK_D || code == KeyEvent.VK_RIGHT) {
                right = true;
            }
            if (code == KeyEvent.VK_E || code == KeyEvent.VK_SPACE) {
                interact();
            }
            if (code == KeyEvent.VK_TAB) {
                openScreen(INVENTORY);
            }
            if (code == KeyEvent.VK_J) {
                openScreen(JOURNAL);
            }
            if (code == KeyEvent.VK_K) {
                openScreen(MISSIONS);
            }
            if (code == KeyEvent.VK_M) {
                openScreen(MAP);
            }
            if (code == KeyEvent.VK_ESCAPE) {
                openScreen(PAUSED);
            }
        } else if (state == PAUSED) {
            if (code == KeyEvent.VK_ESCAPE) {
                state = PLAYING;
            } else if (code == KeyEvent.VK_S) {
                saveGame();
            } else if (code == KeyEvent.VK_Q) {
                state = MENU;
            }
        } else if (state == MAP) {
            if (code == KeyEvent.VK_M || code == KeyEvent.VK_ESCAPE) {
                state = PLAYING;
            }
        } else if (state == INVENTORY) {
            if (code == KeyEvent.VK_TAB || code == KeyEvent.VK_ESCAPE) {
                state = PLAYING;
            }
        } else if (state == JOURNAL) {
            keyInJournal(code);
        } else if (state == MISSIONS) {
            if (code == KeyEvent.VK_K || code == KeyEvent.VK_ESCAPE) {
                state = PLAYING;
            }
        } else if (state == DIALOGUE) {
            if (code == KeyEvent.VK_E || code == KeyEvent.VK_ENTER || code == KeyEvent.VK_SPACE || code == KeyEvent.VK_ESCAPE) {
                closeDialogue();
            }
        } else if (state == GAMEOVER || state == COMPLETE) {
            if (code == KeyEvent.VK_ENTER) {
                state = MENU;
            }
        } else if (state == SETTINGS) {
            if (code == KeyEvent.VK_ESCAPE) {
                state = MENU;
            } else if (code == KeyEvent.VK_H) {
                hints = !hints;
            } else if (code == KeyEvent.VK_D) {
                saveManager.deleteSave();
                showToast("Saved game deleted.");
            }
        }
    }

    private void openScreen(int newState) {
        clearMovement();
        state = newState;
    }

    private void keyInJournal(int code) {
        int last = campus.getLocations().size();
        if (code == KeyEvent.VK_J || code == KeyEvent.VK_ESCAPE) {
            state = PLAYING;
        } else if (code == KeyEvent.VK_W || code == KeyEvent.VK_UP) {
            journalSelected = journalSelected - 1;
            if (journalSelected < 0) {
                journalSelected = last;
            }
        } else if (code == KeyEvent.VK_S || code == KeyEvent.VK_DOWN) {
            journalSelected = journalSelected + 1;
            if (journalSelected > last) {
                journalSelected = 0;
            }
        }
    }

    public void keyReleased(KeyEvent e) {
        int code = e.getKeyCode();
        if (code == KeyEvent.VK_W || code == KeyEvent.VK_UP) {
            up = false;
        }
        if (code == KeyEvent.VK_S || code == KeyEvent.VK_DOWN) {
            down = false;
        }
        if (code == KeyEvent.VK_A || code == KeyEvent.VK_LEFT) {
            left = false;
        }
        if (code == KeyEvent.VK_D || code == KeyEvent.VK_RIGHT) {
            right = false;
        }
    }

    public void keyTyped(KeyEvent e) { }

    // ---------- mouse ----------
    public void mouseMoved(MouseEvent e) {
        if (state == MENU) {
            menu.mouseMoved(e.getX(), e.getY());
        }
    }

    public void mouseClicked(MouseEvent e) {
        if (state == MENU) {
            handleMenuChoice(menu.mouseClicked(e.getX(), e.getY()));
        } else if (state == SELECT) {
            if (select.mouseClicked(e.getX(), e.getY()) == 1) {
                confirmCharacter();
            }
        } else if (state == PLAYING) {
            int button = hud.getButtonAt(e.getX(), e.getY());
            if (button == 0) {
                openScreen(INVENTORY);
            } else if (button == 1) {
                openScreen(JOURNAL);
            } else if (button == 2) {
                openScreen(MISSIONS);
            }
        }
    }

    public void mouseDragged(MouseEvent e) { }
    public void mousePressed(MouseEvent e) { }
    public void mouseReleased(MouseEvent e) { }
    public void mouseEntered(MouseEvent e) { }
    public void mouseExited(MouseEvent e) { }

    // ---------- drawing ----------
    protected void paintComponent(Graphics graphics) {
        super.paintComponent(graphics);
        Graphics2D g = (Graphics2D) graphics;
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

        if (state == MENU) {
            menu.draw(g, assets);
        } else if (state == SELECT) {
            select.draw(g, assets);
        } else if (state == SETTINGS) {
            screens.drawSettings(g, hints, saveManager.saveExists());
        } else {
            drawWorld(g);
            drawHud(g);
            drawOverlayScreen(g);
        }
        drawToast(g);
    }

    private void drawHud(Graphics2D g) {
        CampusMap mapForHud = null;
        if (currentInterior == null) {
            mapForHud = campus;
        }
        String shownPrompt = "";
        if (state == PLAYING) {
            shownPrompt = prompt;
        }
        hud.draw(g, assets, score, hearts, areaName, mapForHud, player.getCenterX(), player.getCenterY(),
                getActiveMission(), hints, shownPrompt);
    }

    private void drawOverlayScreen(Graphics2D g) {
        if (state == PAUSED) {
            screens.drawPause(g);
        } else if (state == MAP) {
            screens.drawFullMap(g, campus, currentInterior == null, player.getCenterX(), player.getCenterY());
        } else if (state == INVENTORY) {
            screens.drawInventory(g, inventory, assets);
        } else if (state == JOURNAL) {
            screens.drawDiscoveryJournal(g, campus.getLocations(), hiddenFound, journalSelected, assets);
        } else if (state == MISSIONS) {
            screens.drawMissionJournal(g, missions, givers);
        } else if (state == DIALOGUE) {
            screens.drawDialogue(g, dialogueName, dialogueText);
        } else if (state == GAMEOVER) {
            screens.drawGameOver(g, score);
        } else if (state == COMPLETE) {
            screens.drawComplete(g, score, inventory, assets, tick);
        }
    }

    private void drawWorld(Graphics2D g) {
        int cx = (int) camX;
        int cy = (int) camY;

        currentArea.drawGround(g, cx, cy);

        ArrayList<Collectible> items = currentArea.getCollectibles();
        for (int i = 0; i < items.size(); i++) {
            Collectible c = items.get(i);
            if (c.isVisible(player.getCenterX(), player.getCenterY())) {
                c.draw(g, cx, cy, assets, inventory, tick);
            }
        }

        // things higher on the screen are drawn first, so the player walks behind or in front
        ArrayList<Obstacle> obstacles = currentArea.getObstacles();
        ArrayList<NPC> npcs = currentArea.getNpcs();
        int playerY = player.getSortY();
        for (int i = 0; i < obstacles.size(); i++) {
            if (obstacles.get(i).getSortY() <= playerY) {
                obstacles.get(i).draw(g, cx, cy, assets);
            }
        }
        for (int i = 0; i < npcs.size(); i++) {
            if (npcs.get(i).getSortY() <= playerY) {
                npcs.get(i).draw(g, cx, cy, getMarker(npcs.get(i)), tick);
            }
        }
        boolean flash = invincible > 0 && (invincible / 6) % 2 == 0;
        player.draw(g, cx, cy, flash);
        for (int i = 0; i < obstacles.size(); i++) {
            if (obstacles.get(i).getSortY() > playerY) {
                obstacles.get(i).draw(g, cx, cy, assets);
            }
        }
        for (int i = 0; i < npcs.size(); i++) {
            if (npcs.get(i).getSortY() > playerY) {
                npcs.get(i).draw(g, cx, cy, getMarker(npcs.get(i)), tick);
            }
        }

        currentArea.drawOverlay(g, cx, cy);

        if (nearDoor != null && state == PLAYING) {
            Rectangle d = nearDoor.getDoor();
            int pulse = (int) (60 + 50 * Math.sin(tick * 0.15));
            g.setColor(new Color(255, 220, 80, pulse));
            g.fillRoundRect(d.x - cx, d.y - cy, d.width, d.height, 10, 10);
        }

        if (fade > 0) {
            int alpha = 255 - Math.abs(fade - 15) * 17;
            if (alpha < 0) {
                alpha = 0;
            }
            g.setColor(new Color(0, 0, 0, alpha));
            g.fillRect(0, 0, WIDTH, HEIGHT);
        }
    }

    // 1 = "!" new or ready, 2 = "?" in progress
    private int getMarker(NPC npc) {
        Mission m = missions.get(npc.getMissionIndex());
        if (m.getState() == Mission.NOT_STARTED) {
            return 1;
        }
        if (m.getState() == Mission.ACTIVE) {
            if (m.isDone()) {
                return 1;
            }
            return 2;
        }
        return 0;
    }

    private void drawToast(Graphics2D g) {
        if (toastTimer <= 0 || toastText.equals("")) {
            return;
        }
        int alpha = toastTimer * 8;
        if (alpha > 255) {
            alpha = 255;
        }
        g.setFont(new Font("SansSerif", Font.BOLD, 16));
        int tw = g.getFontMetrics().stringWidth(toastText);
        int x = WIDTH / 2 - tw / 2 - 20;
        int y = HEIGHT - 70;
        if (state == PLAYING || state == DIALOGUE) {
            y = 92;
        }
        g.setColor(new Color(15, 60, 38, Math.min(alpha, 235)));
        g.fillRoundRect(x, y, tw + 40, 36, 14, 14);
        g.setColor(new Color(250, 210, 90, alpha));
        g.drawRoundRect(x, y, tw + 40, 36, 14, 14);
        g.setColor(new Color(255, 255, 255, alpha));
        g.drawString(toastText, x + 20, y + 24);
    }
}
