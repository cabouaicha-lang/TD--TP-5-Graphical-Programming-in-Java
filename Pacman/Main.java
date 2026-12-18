
import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.util.ArrayList;
import java.util.Random;

public class Main extends JFrame {

    public Main() {
        setTitle("Pac-Man Clone");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setResizable(false);

        GamePanel game = new GamePanel();
        add(game);

        pack();
        setLocationRelativeTo(null);
        setVisible(true);

        game.requestFocusInWindow();
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(Main::new);
    }
}

class GamePanel extends JPanel {

    // COLORS
    final Color PINK = new Color(255, 75, 160);
    final Color CREAM = new Color(255, 247, 225);
    final Color BLACK = new Color(12, 17, 16);
    final Color YELLOW = new Color(255, 205, 0);

    // MAZE SETTINGS
    final int TILE = 32;
    final int COLS = 19;
    final int ROWS = 15;

    String[] originalMap = {
        "###################",
        "#........#........#",
        "#.###.##.#.##.###.#",
        "#o....##...##....o#",
        "###.#.#####.#.###.#",
        "#...#...#...#.....#",
        "#.#####.#.#####.#.#",
        "#.................#",
        "#.#####.#.#####.#.#",
        "#.....#...#...#...#",
        "#.###.#.#####.#.###",
        "#o....##...##....o#",
        "#.###.##.#.##.###.#",
        "#........#........#",
        "###################"
    };

    char[][] map = new char[ROWS][COLS];

    // PLAYER
    int playerX = 1;
    int playerY = 1;

    int dx = 0;
    int dy = 0;

    int nextDX = 0;
    int nextDY = 0;

    boolean mouthOpen = true;

    // GHOST CLASS
    class Ghost {
        int x, y;
        int startX, startY;
        Color color;

        Ghost(int x, int y, Color color) {
            this.x = x;
            this.y = y;
            this.startX = x;
            this.startY = y;
            this.color = color;
        }

        void reset() {
            x = startX;
            y = startY;
        }
    }

    ArrayList<Ghost> ghosts = new ArrayList<>();

    // GAME VARIABLES
    int score = 0;
    int highScore = 0;
    int lives = 3;
    int level = 1;

    int remainingDots = 0;
    int frightenedTicks = 0;
    int tickCount = 0;

    boolean gameOver = false;
    boolean started = false;

    Random random = new Random();

    javax.swing.Timer timer;

    // CONSTRUCTOR
    GamePanel() {

        setPreferredSize(new Dimension(1000, 620));
        setBackground(CREAM);
        setFocusable(true);

        initializeMap();
        initializeGhosts();
        setupControls();

        timer = new javax.swing.Timer(140, e -> updateGame());
    }

    // INITIALIZE MAP
    void initializeMap() {

        remainingDots = 0;

        for (int r = 0; r < ROWS; r++) {
            for (int c = 0; c < COLS; c++) {

                map[r][c] = originalMap[r].charAt(c);

                if (map[r][c] == '.' || map[r][c] == 'o') {
                    remainingDots++;
                }
            }
        }
    }

    // INITIALIZE GHOSTS
    void initializeGhosts() {

        ghosts.clear();

        ghosts.add(new Ghost(9, 7, Color.RED));

        ghosts.add(new Ghost(
            15, 9, new Color(30, 160, 240)
        ));

        ghosts.add(new Ghost(
            3, 11, new Color(245, 90, 150)
        ));
    }

    // KEYBOARD CONTROLS
    void setupControls() {

        addKeyBinding("UP", 0, -1);
        addKeyBinding("DOWN", 0, 1);
        addKeyBinding("LEFT", -1, 0);
        addKeyBinding("RIGHT", 1, 0);

        getInputMap(WHEN_IN_FOCUSED_WINDOW)
            .put(KeyStroke.getKeyStroke("SPACE"), "start");

        getActionMap().put("start", new AbstractAction() {

            public void actionPerformed(ActionEvent e) {

                if (gameOver) {
                    restartGame();
                } else if (!started) {
                    started = true;
                    timer.start();
                }
            }
        });
    }

    void addKeyBinding(String key, int x, int y) {

        getInputMap(WHEN_IN_FOCUSED_WINDOW)
            .put(KeyStroke.getKeyStroke(key), key);

        getActionMap().put(key, new AbstractAction() {

            public void actionPerformed(ActionEvent e) {

                nextDX = x;
                nextDY = y;

                if (!started && !gameOver) {
                    started = true;
                    timer.start();
                }
            }
        });
    }

    // GAME LOOP
    void updateGame() {

        if (gameOver) {
            timer.stop();
            return;
        }

        tickCount++;

        // Change direction when possible
        if (canMove(playerX + nextDX, playerY + nextDY)) {
            dx = nextDX;
            dy = nextDY;
        }

        // Move Pac-Man
        if (canMove(playerX + dx, playerY + dy)) {
            playerX += dx;
            playerY += dy;
        }

        // Animate mouth
        mouthOpen = !mouthOpen;

        // Collect dots
        char cell = map[playerY][playerX];

        if (cell == '.') {
            score += 10;
            map[playerY][playerX] = ' ';
            remainingDots--;
        }

        // Collect power pellet
        if (cell == 'o') {
            score += 50;
            map[playerY][playerX] = ' ';
            remainingDots--;
            frightenedTicks = 30;
        }

        highScore = Math.max(highScore, score);

        // Move ghosts
        if (tickCount % 3 == 0) {
            moveGhosts();
        }

        if (frightenedTicks > 0) {
            frightenedTicks--;
        }

        // Check collisions
        checkGhostCollision();

        // Next level
        if (remainingDots <= 0 && !gameOver) {
            nextLevel();
        }

        repaint();
    }

    // CHECK WALL COLLISION
    boolean canMove(int x, int y) {

        return x >= 0 && x < COLS &&
               y >= 0 && y < ROWS &&
               map[y][x] != '#';
    }

    // GHOST MOVEMENT
    void moveGhosts() {

        int[][] directions = {
            {0, -1},
            {0, 1},
            {-1, 0},
            {1, 0}
        };

        for (Ghost ghost : ghosts) {

            ArrayList<int[]> possibleMoves = new ArrayList<>();

            for (int[] d : directions) {

                int nx = ghost.x + d[0];
                int ny = ghost.y + d[1];

                if (canMove(nx, ny)) {
                    possibleMoves.add(d);
                }
            }

            if (!possibleMoves.isEmpty()) {

                int[] move = possibleMoves.get(
                    random.nextInt(possibleMoves.size())
                );

                ghost.x += move[0];
                ghost.y += move[1];
            }
        }
    }

    // GHOST COLLISION
    void checkGhostCollision() {

        for (Ghost ghost : ghosts) {

            if (ghost.x == playerX && ghost.y == playerY) {

                if (frightenedTicks > 0) {

                    score += 200;
                    highScore = Math.max(highScore, score);

                    ghost.reset();

                } else {

                    lives--;
                    resetPositions();

                    if (lives <= 0) {
                        gameOver = true;
                        timer.stop();
                    }
                }

                break;
            }
        }
    }

    // RESET POSITIONS
    void resetPositions() {

        playerX = 1;
        playerY = 1;

        dx = 0;
        dy = 0;

        nextDX = 0;
        nextDY = 0;

        for (Ghost ghost : ghosts) {
            ghost.reset();
        }
    }

    // NEXT LEVEL
    void nextLevel() {

        timer.stop();

        level++;

        initializeMap();
        resetPositions();

        frightenedTicks = 0;
        tickCount = 0;

        timer.setDelay(
            Math.max(65, 140 - (level - 1) * 12)
        );

        timer.start();
    }

    // RESTART GAME
    void restartGame() {

        score = 0;
        lives = 3;
        level = 1;

        gameOver = false;
        started = true;

        frightenedTicks = 0;
        tickCount = 0;

        timer.setDelay(140);

        initializeMap();
        initializeGhosts();
        resetPositions();

        timer.start();
        repaint();
    }

    // DRAW GAME
    @Override
    protected void paintComponent(Graphics g) {

        super.paintComponent(g);

        Graphics2D g2 = (Graphics2D) g.create();

        g2.setRenderingHint(
            RenderingHints.KEY_ANTIALIASING,
            RenderingHints.VALUE_ANTIALIAS_ON
        );

        drawHeader(g2);
        drawMaze(g2);
        drawSidebar(g2);
        drawFooter(g2);

        if (!started && !gameOver) {
            drawMessage(g2, "PRESS AN ARROW KEY TO START");
        }

        if (gameOver) {
            drawMessage(g2, "GAME OVER! PRESS SPACE TO RESTART");
        }

        g2.dispose();
    }

    // HEADER
    void drawHeader(Graphics2D g) {

        g.setColor(PINK);
        g.fillRoundRect(5, 5, 990, 58, 22, 22);

        g.setColor(BLACK);
        g.setStroke(new BasicStroke(4));
        g.drawRoundRect(5, 5, 990, 58, 22, 22);

        drawPacman(g, 30, 17, 34, false);

        g.setFont(new Font("Arial", Font.BOLD, 28));
        g.drawString("PAC-MAN CLONE", 78, 43);
    }

    // DRAW MAZE
    void drawMaze(Graphics2D g) {

        int startX = 18;
        int startY = 85;

        int mazeWidth = COLS * TILE;
        int mazeHeight = ROWS * TILE;

        g.setColor(BLACK);

        g.fillRoundRect(
            startX - 5,
            startY - 5,
            mazeWidth + 10,
            mazeHeight + 10,
            18, 18
        );

        for (int r = 0; r < ROWS; r++) {

            for (int c = 0; c < COLS; c++) {

                int x = startX + c * TILE;
                int y = startY + r * TILE;

                if (map[r][c] == '#') {

                    g.setColor(CREAM);
                    g.fillRoundRect(x, y, TILE, TILE, 9, 9);

                } else if (map[r][c] == '.') {

                    g.setColor(YELLOW);
                    g.fillOval(x + 12, y + 12, 7, 7);

                } else if (map[r][c] == 'o') {

                    g.setColor(YELLOW);
                    g.fillOval(x + 5, y + 5, 22, 22);
                }
            }
        }

        // Draw Pac-Man
        drawPacman(
            g,
            startX + playerX * TILE,
            startY + playerY * TILE,
            TILE,
            true
        );

        // Draw ghosts
        for (Ghost ghost : ghosts) {

            Color ghostColor = frightenedTicks > 0
                ? new Color(50, 100, 255)
                : ghost.color;

            drawGhost(
                g,
                startX + ghost.x * TILE,
                startY + ghost.y * TILE,
                ghostColor
            );
        }

        g.setColor(CREAM);
        g.setStroke(new BasicStroke(4));

        g.drawRoundRect(
            startX - 5,
            startY - 5,
            mazeWidth + 10,
            mazeHeight + 10,
            18, 18
        );
    }

    // DRAW PAC-MAN
    void drawPacman(
        Graphics2D g,
        int x,
        int y,
        int size,
        boolean animated
    ) {

        g.setColor(YELLOW);

        int angle = animated && mouthOpen ? 40 : 10;

        int startAngle = 30;

        if (dx < 0) {
            startAngle = 210;
        } else if (dy < 0) {
            startAngle = 120;
        } else if (dy > 0) {
            startAngle = 300;
        }

        g.fillArc(
            x, y, size, size,
            startAngle + angle,
            360 - angle * 2
        );

        g.setColor(BLACK);
        g.fillOval(x + size / 2, y + 7, 5, 5);
    }

    // DRAW GHOST
    void drawGhost(Graphics2D g, int x, int y, Color color) {

        g.setColor(BLACK);
        g.fillRoundRect(x + 1, y + 1, 30, 31, 17, 17);

        g.setColor(color);
        g.fillRoundRect(x + 3, y + 3, 26, 26, 14, 14);

        int[] px = {
            x + 3, x + 3, x + 9,
            x + 14, x + 19, x + 25, x + 29
        };

        int[] py = {
            y + 19, y + 27, y + 23,
            y + 28, y + 23, y + 28, y + 19
        };

        g.fillPolygon(px, py, px.length);

        // Eyes
        g.setColor(Color.WHITE);
        g.fillOval(x + 7, y + 10, 9, 12);
        g.fillOval(x + 18, y + 10, 9, 12);

        g.setColor(BLACK);
        g.fillOval(x + 10, y + 14, 5, 6);
        g.fillOval(x + 21, y + 14, 5, 6);
    }

    // SIDEBAR
    void drawSidebar(Graphics2D g) {

        int x = 650;
        int y = 90;
        int width = 325;

        drawCard(
            g, x, y, width, 105,
            "SCORE", String.valueOf(score)
        );

        drawCard(
            g, x, y + 120, width, 95,
            "LEVEL", String.valueOf(level)
        );

        drawCard(
            g, x, y + 230, width, 100,
            "LIVES", String.valueOf(lives)
        );

        drawCard(
            g, x, y + 345, width, 105,
            "HIGH SCORE", String.valueOf(highScore)
        );

        // Decorative button
        g.setColor(PINK);
        g.fillRoundRect(x + 65, y + 470, 195, 55, 20, 20);

        g.setColor(BLACK);
        g.setStroke(new BasicStroke(3));

        g.drawRoundRect(
            x + 65, y + 470, 195, 55, 20, 20
        );

        g.setFont(new Font("Arial", Font.BOLD, 17));
        g.drawString("ARROW KEYS", x + 95, y + 503);
    }

    // DRAW INFORMATION CARDS
    void drawCard(
        Graphics2D g,
        int x,
        int y,
        int w,
        int h,
        String title,
        String value
    ) {

        g.setColor(PINK);
        g.fillRoundRect(x, y, w, h, 22, 22);

        g.setColor(BLACK);
        g.setStroke(new BasicStroke(3));
        g.drawRoundRect(x, y, w, h, 22, 22);

        g.setColor(BLACK);
        g.fillRoundRect(x + 5, y + 5, w - 10, 35, 15, 15);

        g.setColor(PINK);
        g.setFont(new Font("Arial", Font.BOLD, 19));
        g.drawString(title, x + 15, y + 29);

        g.setColor(CREAM);
        g.setFont(new Font("Arial", Font.BOLD, 30));

        FontMetrics fm = g.getFontMetrics();

        int textX = x + (w - fm.stringWidth(value)) / 2;

        g.drawString(value, textX, y + h - 17);
    }

    // FOOTER
    void drawFooter(Graphics2D g) {

        g.setColor(PINK);
        g.fillRoundRect(12, 580, 610, 32, 15, 15);

        g.setColor(BLACK);
        g.setFont(new Font("Arial", Font.BOLD, 15));

        g.drawString(
            "EAT THE DOTS - AVOID THE GHOSTS!",
            95, 602
        );
    }

    // DISPLAY MESSAGES
    void drawMessage(Graphics2D g, String message) {

        g.setColor(new Color(0, 0, 0, 190));
        g.fillRoundRect(105, 265, 490, 65, 18, 18);

        g.setColor(PINK);
        g.setFont(new Font("Arial", Font.BOLD, 19));

        FontMetrics fm = g.getFontMetrics();

        int x = (getWidth() - fm.stringWidth(message)) / 2;

        g.drawString(message, x, 305);
    }
}

