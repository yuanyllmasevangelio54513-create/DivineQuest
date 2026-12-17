import javax.swing.JFrame;

public class GameWindow extends JFrame {

    public GameWindow() {
        super("Divine Quest: The Lost Treasures");
        GamePanel panel = new GamePanel();
        add(panel);
        pack();
        setResizable(false);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setVisible(true);
        panel.startGame();
    }
}
