
import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.awt.geom.*;
import java.util.prefs.Preferences;

public class BrickBreaker3D extends JPanel
        implements ActionListener, KeyListener, MouseMotionListener {

    private static final int WIDTH = 1000;
    private static final int HEIGHT = 700;

    private Timer timer;
    private final Preferences prefs =
            Preferences.userNodeForPackage(BrickBreaker3D.class);

    private double ballX = 490;
    private double ballY = 530;
    private double ballDX = 4;
    private double ballDY = -5;

    private final int ballSize = 18;

    private int paddleX = 410;
    private final int paddleY = 620;
    private final int paddleWidth = 180;
    private final int paddleHeight = 20;

    private static final int ROWS = 5;
    private static final int COLS = 9;
    private static final int BRICK_WIDTH = 94;
    private static final int BRICK_HEIGHT = 27;
    private static final int BRICK_GAP = 9;
    private static final int BRICK_LEFT = 38;
    private static final int BRICK_TOP = 115;

    private boolean[][] bricks = new boolean[ROWS][COLS];

    private int score = 0;
    private int lives = 3;
    private int level = 1;

    private int highScore;
    private int remainingBricks;

    private boolean started = false;
    private boolean paused = false;
    private boolean gameOver = false;
    private boolean won = false;

    private int animation = 0;

    private final Color[] brickColors = {
        new Color(255, 75, 100),
        new Color(255, 155, 50),
        new Color(255, 215, 65),
        new Color(55, 205, 255),
        new Color(145, 105, 255)
    };

    public BrickBreaker3D() {
        setPreferredSize(new Dimension(WIDTH, HEIGHT));
        setBackground(new Color(8, 13, 32));
        setFocusable(true);

        highScore = prefs.getInt("highScore", 0);

        addKeyListener(this);
        addMouseMotionListener(this);

        initializeBricks();

        timer = new Timer(16, this);
        timer.start();
    }

    private void initializeBricks() {
        remainingBricks = 0;

        for (int r = 0; r < ROWS; r++) {
            for (int c = 0; c < COLS; c++) {
                bricks[r][c] = true;
                remainingBricks++;
            }
        }
    }

    private void resetBall() {
        ballX = paddleX + paddleWidth / 2.0 - ballSize / 2.0;
        ballY = 570;

        ballDX = 4 + level * 0.3;
        ballDY = -5 - level * 0.3;
    }

    private void restartGame() {
        score = 0;
        lives = 3;
        level = 1;

        started = false;
        paused = false;
        gameOver = false;
        won = false;

        paddleX = 410;

        initializeBricks();
        resetBall();

        repaint();
    }

    @Override
    public void actionPerformed(ActionEvent e) {

        animation++;

        if (started && !paused && !gameOver && !won) {
            updateGame();
        }

        repaint();
    }

    private void updateGame() {

        ballX += ballDX;
        ballY += ballDY;

        // Left and right walls
        if (ballX <= 10) {
            ballX = 10;
            ballDX = Math.abs(ballDX);
        }

        if (ballX + ballSize >= WIDTH - 10) {
            ballX = WIDTH - 10 - ballSize;
            ballDX = -Math.abs(ballDX);
        }

        // Top wall
        if (ballY <= 80) {
            ballY = 80;
            ballDY = Math.abs(ballDY);
        }

        // Paddle collision
        Rectangle2D.Double ballRect =
                new Rectangle2D.Double(
                        ballX, ballY, ballSize, ballSize);

        Rectangle paddleRect = new Rectangle(
                paddleX, paddleY, paddleWidth, paddleHeight);

        if (ballDY > 0 && ballRect.intersects(paddleRect)) {

            ballY = paddleY - ballSize;

            double hitPosition =
                    (ballX + ballSize / 2.0
                    - (paddleX + paddleWidth / 2.0))
                    / (paddleWidth / 2.0);

            hitPosition = Math.max(-1, Math.min(1, hitPosition));

            ballDX = hitPosition * 7;

            if (Math.abs(ballDX) < 1.5) {
                ballDX = ballDX < 0 ? -1.5 : 1.5;
            }

            ballDY = -Math.abs(ballDY);
        }

        // Brick collisions
        for (int r = 0; r < ROWS; r++) {
            for (int c = 0; c < COLS; c++) {

                if (!bricks[r][c]) {
                    continue;
                }

                int bx = BRICK_LEFT + c * (BRICK_WIDTH + BRICK_GAP);
                int by = BRICK_TOP + r * (BRICK_HEIGHT + BRICK_GAP);

                Rectangle brickRect = new Rectangle(
                        bx, by, BRICK_WIDTH, BRICK_HEIGHT);

                if (ballRect.intersects(brickRect)) {

                    bricks[r][c] = false;
                    remainingBricks--;

                    score += 10 * level;

                    if (score > highScore) {
                        highScore = score;
                        prefs.putInt("highScore", highScore);
                    }

                    // Determine collision direction
                    double ballCenterX = ballX + ballSize / 2.0;
                    double ballCenterY = ballY + ballSize / 2.0;

                    double brickCenterX = bx + BRICK_WIDTH / 2.0;
                    double brickCenterY = by + BRICK_HEIGHT / 2.0;

                    double overlapX =
                            ballSize / 2.0 + BRICK_WIDTH / 2.0
                            - Math.abs(ballCenterX - brickCenterX);

                    double overlapY =
                            ballSize / 2.0 + BRICK_HEIGHT / 2.0
                            - Math.abs(ballCenterY - brickCenterY);

                    if (overlapX < overlapY) {
                        ballDX = -ballDX;
                    } else {
                        ballDY = -ballDY;
                    }

                    break;
                }
            }
        }

        // Ball falls below the paddle
        if (ballY > HEIGHT) {

            lives--;

            if (lives <= 0) {
                gameOver = true;
                started = false;
            } else {
                started = false;
                resetBall();
            }
        }

        // Level completed
        if (remainingBricks == 0) {

            if (level >= 5) {
                won = true;
                started = false;
            } else {
                level++;
                initializeBricks();
                started = false;
                resetBall();
            }
        }
    }

    // Background graphics
    private void drawBackground(Graphics2D g) {

        GradientPaint bg = new GradientPaint(
                0, 0, new Color(12, 20, 48),
                WIDTH, HEIGHT, new Color(4, 7, 20));

        g.setPaint(bg);
        g.fillRect(0, 0, WIDTH, HEIGHT);

        // Background grid
        g.setColor(new Color(40, 100, 160, 35));

        for (int x = 0; x < WIDTH; x += 40) {
            g.drawLine(x, 75, x, HEIGHT);
        }

        for (int y = 80; y < HEIGHT; y += 40) {
            g.drawLine(0, y, WIDTH, y);
        }

        // Decorative glowing circles
        for (int i = 0; i < 12; i++) {
            int x = (i * 173 + animation / 3) % WIDTH;
            int y = 90 + (i * 79) % 500;

            g.setColor(new Color(50, 150, 255, 20));
            g.fillOval(x, y, 60, 60);
        }
    }

    // Header
    private void drawHeader(Graphics2D g) {

        g.setColor(new Color(5, 12, 32));
        g.fillRect(0, 0, WIDTH, 75);

        g.setColor(new Color(45, 170, 255));
        g.fillRect(0, 73, WIDTH, 2);

        g.setFont(new Font("Arial", Font.BOLD, 27));
        g.setColor(Color.WHITE);
        g.drawString("BRICK", 30, 43);

        g.setColor(new Color(50, 190, 255));
        g.drawString("BREAKER", 112, 43);

        drawInfo(g, 380, "SCORE", String.valueOf(score));
        drawInfo(g, 525, "LIVES", String.valueOf(lives));
        drawInfo(g, 665, "LEVEL", String.valueOf(level));
        drawInfo(g, 805, "BEST", String.valueOf(highScore));
    }

    private void drawInfo(Graphics2D g, int x,
                          String label, String value) {

        g.setFont(new Font("Arial", Font.BOLD, 10));
        g.setColor(new Color(135, 165, 210));
        g.drawString(label, x, 25);

        g.setFont(new Font("Arial", Font.BOLD, 19));
        g.setColor(Color.WHITE);
        g.drawString(value, x, 50);
    }

    // 3D style brick
    private void drawBrick(Graphics2D g, int x, int y,
                           Color color) {

        // Shadow
        g.setColor(new Color(0, 0, 0, 110));
        g.fillRoundRect(x + 4, y + 5,
                BRICK_WIDTH, BRICK_HEIGHT, 10, 10);

        // Main body
        GradientPaint gradient = new GradientPaint(
                x, y, color.brighter(),
                x, y + BRICK_HEIGHT, color.darker());

        g.setPaint(gradient);

        g.fillRoundRect(x, y,
                BRICK_WIDTH, BRICK_HEIGHT, 10, 10);

        // Highlight
        g.setColor(new Color(255, 255, 255, 110));
        g.fillRoundRect(x + 5, y + 3,
                BRICK_WIDTH - 10, 5, 5, 5);

        // Border
        g.setColor(color.brighter());
        g.setStroke(new BasicStroke(1.3f));

        g.drawRoundRect(x, y,
                BRICK_WIDTH, BRICK_HEIGHT, 10, 10);
    }

    private void drawBricks(Graphics2D g) {

        for (int r = 0; r < ROWS; r++) {
            for (int c = 0; c < COLS; c++) {

                if (!bricks[r][c]) {
                    continue;
                }

                int x = BRICK_LEFT +
                        c * (BRICK_WIDTH + BRICK_GAP);

                int y = BRICK_TOP +
                        r * (BRICK_HEIGHT + BRICK_GAP);

                drawBrick(g, x, y, brickColors[r]);
            }
        }
    }

    // Paddle
    private void drawPaddle(Graphics2D g) {

        g.setColor(new Color(40, 160, 255, 50));

        g.fillRoundRect(paddleX - 5, paddleY - 5,
                paddleWidth + 10, paddleHeight + 10, 20, 20);

        GradientPaint paint = new GradientPaint(
                paddleX, paddleY,
                new Color(160, 230, 255),
                paddleX, paddleY + paddleHeight,
                new Color(15, 80, 210));

        g.setPaint(paint);

        g.fillRoundRect(paddleX, paddleY,
                paddleWidth, paddleHeight, 14, 14);

        g.setColor(new Color(255, 255, 255, 190));

        g.fillRoundRect(paddleX + 8, paddleY + 3,
                paddleWidth - 16, 4, 5, 5);

        g.setColor(new Color(60, 180, 255));

        g.drawRoundRect(paddleX, paddleY,
                paddleWidth, paddleHeight, 14, 14);
    }

    // Ball
    private void drawBall(Graphics2D g) {

        int x = (int) ballX;
        int y = (int) ballY;

        g.setColor(new Color(30, 180, 255, 35));
        g.fillOval(x - 10, y - 10,
                ballSize + 20, ballSize + 20);

        GradientPaint ballPaint = new GradientPaint(
                x, y, Color.WHITE,
                x + ballSize, y + ballSize,
                new Color(20, 120, 255));

        g.setPaint(ballPaint);

        g.fillOval(x, y, ballSize, ballSize);

        g.setColor(Color.WHITE);
        g.fillOval(x + 4, y + 3, 5, 5);

        g.setColor(new Color(255, 255, 255, 100));
        g.drawOval(x, y, ballSize, ballSize);
    }

    // Bottom instructions
    private void drawFooter(Graphics2D g) {

        g.setFont(new Font("Arial", Font.BOLD, 13));
        g.setColor(new Color(140, 170, 210));

        String message =
                "MOVE: LEFT / RIGHT ARROWS OR MOUSE"
                + "      SPACE: PAUSE / RESUME"
                + "      R: RESTART";

        FontMetrics fm = g.getFontMetrics();

        g.drawString(message,
                (WIDTH - fm.stringWidth(message)) / 2,
                675);
    }

    // Game overlay
    private void drawOverlay(Graphics2D g) {

        if (started && !paused) {
            return;
        }

        g.setColor(new Color(0, 0, 0, 175));
        g.fillRoundRect(245, 260, 510, 175, 25, 25);

        g.setColor(new Color(55, 170, 255));
        g.setStroke(new BasicStroke(2));
        g.drawRoundRect(245, 260, 510, 175, 25, 25);

        String title;
        String subtitle;

        if (gameOver) {
            title = "GAME OVER";
            subtitle = "Press R to play again";
        } else if (won) {
            title = "YOU WIN!";
            subtitle = "You completed all 5 levels! Press R";
        } else if (paused) {
            title = "PAUSED";
            subtitle = "Press SPACE to continue";
        } else if (level > 1) {
            title = "LEVEL " + level;
            subtitle = "Press SPACE to continue";
        } else {
            title = "BRICK BREAKER";
            subtitle = "Press SPACE to start playing";
        }

        g.setFont(new Font("Arial", Font.BOLD, 38));
        g.setColor(Color.WHITE);

        FontMetrics fm = g.getFontMetrics();

        g.drawString(title,
                (WIDTH - fm.stringWidth(title)) / 2,
                330);

        g.setFont(new Font("Arial", Font.PLAIN, 17));
        g.setColor(new Color(120, 210, 255));

        fm = g.getFontMetrics();

        g.drawString(subtitle,
                (WIDTH - fm.stringWidth(subtitle)) / 2,
                380);
    }

    @Override
    protected void paintComponent(Graphics graphics) {

        super.paintComponent(graphics);

        Graphics2D g = (Graphics2D) graphics.create();

        g.setRenderingHint(
                RenderingHints.KEY_ANTIALIASING,
                RenderingHints.VALUE_ANTIALIAS_ON);

        g.setRenderingHint(
                RenderingHints.KEY_RENDERING,
                RenderingHints.VALUE_RENDER_QUALITY);

        drawBackground(g);
        drawHeader(g);
        drawBricks(g);
        drawPaddle(g);
        drawBall(g);
        drawFooter(g);
        drawOverlay(g);

        g.dispose();
    }

    @Override
    public void keyPressed(KeyEvent e) {

        int key = e.getKeyCode();

        if (key == KeyEvent.VK_LEFT) {
            paddleX -= 35;
        }

        if (key == KeyEvent.VK_RIGHT) {
            paddleX += 35;
        }

        if (key == KeyEvent.VK_SPACE) {

            if (gameOver || won) {
                return;
            }

            if (!started) {
                started = true;
                paused = false;
            } else {
                paused = !paused;
            }
        }

        if (key == KeyEvent.VK_R) {
            restartGame();
        }

        paddleX = Math.max(10,
                Math.min(WIDTH - paddleWidth - 10, paddleX));

        repaint();
    }

    @Override
    public void mouseMoved(MouseEvent e) {

        paddleX = e.getX() - paddleWidth / 2;

        paddleX = Math.max(10,
                Math.min(WIDTH - paddleWidth - 10, paddleX));

        repaint();
    }

    @Override
    public void mouseDragged(MouseEvent e) {
        mouseMoved(e);
    }

    @Override
    public void keyReleased(KeyEvent e) {}

    @Override
    public void keyTyped(KeyEvent e) {}

    public static void main(String[] args) {

        SwingUtilities.invokeLater(() -> {

            JFrame frame = new JFrame(
                    "BRICK BREAKER - 3D STYLE");

            BrickBreaker3D game = new BrickBreaker3D();

            frame.add(game);

            frame.setDefaultCloseOperation(
                    JFrame.EXIT_ON_CLOSE);

            frame.setResizable(false);
            frame.pack();
            frame.setLocationRelativeTo(null);
            frame.setVisible(true);

            game.requestFocusInWindow();
        });
    }
}
