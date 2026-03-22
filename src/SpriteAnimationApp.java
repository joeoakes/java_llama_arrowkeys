import javax.imageio.ImageIO;
import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.image.BufferedImage;
import java.io.File;

public class SpriteAnimationApp extends JPanel {
    private BufferedImage spriteSheet;

    private static final int FRAME_WIDTH = 48;
    private static final int FRAME_HEIGHT = 48;
    private static final int TOTAL_FRAMES = 6;
    private static final int COLUMNS = 2;
    private static final int SCALE = 4;
    private static final int MOVE_SPEED = 6;

    private int currentFrame = 0;
    private int llamaX = 50;
    private int llamaY = 50;

    private boolean movingUp;
    private boolean movingDown;
    private boolean movingLeft;
    private boolean movingRight;

    public SpriteAnimationApp() {
        try {
            spriteSheet = ImageIO.read(new File("src/llama.png"));
        } catch (Exception e) {
            e.printStackTrace();
            System.exit(1);
        }

        setPreferredSize(new Dimension(640, 480));
        setBackground(Color.DARK_GRAY);
        setFocusable(true);

        setupKeyBindings();
        setupGameLoop();

        SwingUtilities.invokeLater(this::requestFocusInWindow);
    }

    private void setupKeyBindings() {
        bindKey("pressed UP", "upPressed", e -> movingUp = true);
        bindKey("released UP", "upReleased", e -> movingUp = false);

        bindKey("pressed DOWN", "downPressed", e -> movingDown = true);
        bindKey("released DOWN", "downReleased", e -> movingDown = false);

        bindKey("pressed LEFT", "leftPressed", e -> movingLeft = true);
        bindKey("released LEFT", "leftReleased", e -> movingLeft = false);

        bindKey("pressed RIGHT", "rightPressed", e -> movingRight = true);
        bindKey("released RIGHT", "rightReleased", e -> movingRight = false);
    }

    private void bindKey(String keyStroke, String actionName, java.util.function.Consumer<ActionEvent> action) {
        InputMap inputMap = getInputMap(WHEN_IN_FOCUSED_WINDOW);
        ActionMap actionMap = getActionMap();

        inputMap.put(KeyStroke.getKeyStroke(keyStroke), actionName);
        actionMap.put(actionName, new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent e) {
                action.accept(e);
            }
        });
    }

    private void setupGameLoop() {
        Timer timer = new Timer(100, e -> {
            boolean isMoving = movingUp || movingDown || movingLeft || movingRight;

            if (movingUp) {
                llamaY -= MOVE_SPEED;
            }
            if (movingDown) {
                llamaY += MOVE_SPEED;
            }
            if (movingLeft) {
                llamaX -= MOVE_SPEED;
            }
            if (movingRight) {
                llamaX += MOVE_SPEED;
            }

            int drawWidth = FRAME_WIDTH * SCALE;
            int drawHeight = FRAME_HEIGHT * SCALE;

            llamaX = Math.max(0, Math.min(llamaX, getWidth() - drawWidth));
            llamaY = Math.max(0, Math.min(llamaY, getHeight() - drawHeight));

            if (isMoving) {
                currentFrame = (currentFrame + 1) % TOTAL_FRAMES;
            } else {
                currentFrame = 0;
            }

            repaint();
        });
        timer.start();
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);

        int col = currentFrame % COLUMNS;
        int row = currentFrame / COLUMNS;

        int sx = col * FRAME_WIDTH;
        int sy = row * FRAME_HEIGHT;

        BufferedImage frame = spriteSheet.getSubimage(sx, sy, FRAME_WIDTH, FRAME_HEIGHT);

        Graphics2D g2d = (Graphics2D) g;
        g2d.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_NEAREST_NEIGHBOR);

        int drawWidth = FRAME_WIDTH * SCALE;
        int drawHeight = FRAME_HEIGHT * SCALE;

        g2d.drawImage(frame, llamaX, llamaY, drawWidth, drawHeight, null);

        g2d.setColor(Color.WHITE);
        g2d.setFont(new Font("SansSerif", Font.BOLD, 16));
        g2d.drawString("Use arrow keys to move the llama", 16, 24);
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            JFrame frame = new JFrame("Sprite Sheet Animation - Move the Llama");
            frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            frame.setContentPane(new SpriteAnimationApp());
            frame.pack();
            frame.setLocationRelativeTo(null);
            frame.setVisible(true);
        });
    }
}
