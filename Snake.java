import java.awt.*;
import java.awt.event.*;
import java.io.*;
import javax.swing.*;

public class Snake extends JFrame implements KeyListener, ActionListener {

    private int[] snakeX = new int[750];
    private int[] snakeY = new int[750];
    private int lengthOfSnake = 3;
    private int moves = 0;
    private int score = 0;
    private int highScore = 0;
    private int delay = 100;
    private Timer timer;
    private char direction = 'R';
    private int foodX = 150;
    private int foodY = 150;
    private boolean gameOver = false;
    private boolean paused = false;

    public Snake() {
        setTitle("Snake Game");
        setSize(905, 700);
        setResizable(false);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        addKeyListener(this);
        setVisible(true);
        loadHighScore();
        timer = new Timer(delay, this);
        timer.start();
    }

    public void paint(Graphics g) {
        super.paint(g);
        if (moves == 0) {
            snakeX[0] = 100; snakeY[0] = 100;
            snakeX[1] = 75;  snakeY[1] = 100;
            snakeX[2] = 50;  snakeY[2] = 100;
        }

        // Title
        g.setColor(Color.WHITE);
        g.fillRect(25, 10, 850, 55);
        g.setColor(Color.RED);
        g.setFont(new Font("Arial", Font.BOLD, 30));
        g.drawString("Snake Game", 350, 50);

        // Play area
        g.setColor(Color.WHITE);
        g.fillRect(25, 74, 850, 577);
        g.setColor(Color.BLACK);
        g.drawRect(25, 74, 850, 577);

        // Snake head
        g.setColor(Color.GREEN);
        g.fillRect(snakeX[0], snakeY[0], 25, 25);

        // Snake body
        for (int i = 1; i < lengthOfSnake; i++) {
            g.setColor(Color.YELLOW);
            g.fillRect(snakeX[i], snakeY[i], 25, 25);
        }

        // Food
        g.setColor(Color.ORANGE);
        g.fillOval(foodX, foodY, 25, 25);

        // Score
        g.setColor(Color.BLACK);
        g.setFont(new Font("Arial", Font.BOLD, 18));
        g.drawString("Score: " + score, 700, 30);
        g.drawString("High Score: " + highScore, 700, 55);

        if (gameOver) {
            g.setColor(Color.RED);
            g.setFont(new Font("Arial", Font.BOLD, 40));
            g.drawString("GAME OVER", 340, 300);
            g.setFont(new Font("Arial", Font.PLAIN, 20));
            g.drawString("Press R to Restart", 360, 350);
        } else if (paused) {
            g.setColor(Color.BLUE);
            g.setFont(new Font("Arial", Font.BOLD, 40));
            g.drawString("PAUSED", 370, 300);
        }
    }

    public void actionPerformed(ActionEvent e) {
        if (!gameOver && !paused) {
            for (int i = lengthOfSnake - 1; i > 0; i--) {
                snakeX[i] = snakeX[i - 1];
                snakeY[i] = snakeY[i - 1];
            }

            switch (direction) {
                case 'U': snakeY[0] -= 25; break;
                case 'D': snakeY[0] += 25; break;
                case 'L': snakeX[0] -= 25; break;
                case 'R': snakeX[0] += 25; break;
            }

            // Wrap around
            if (snakeX[0] > 850) snakeX[0] = 25;
            if (snakeX[0] < 25) snakeX[0] = 850;
            if (snakeY[0] > 625) snakeY[0] = 75;
            if (snakeY[0] < 75) snakeY[0] = 625;

            // Check food collision
            if (snakeX[0] == foodX && snakeY[0] == foodY) {
                lengthOfSnake++;
                score += 10;
                spawnFood();
            }

            // Check body collision
            for (int i = 1; i < lengthOfSnake; i++) {
                if (snakeX[i] == snakeX[0] && snakeY[i] == snakeY[0]) {
                    gameOver = true;
                    saveHighScore();
                }
            }
        }
        repaint();
    }

    private void spawnFood() {
        foodX = ((int) (Math.random() * 34) + 1) * 25;
        foodY = ((int) (Math.random() * 23) + 3) * 25;
    }

    private void loadHighScore() {
        try (BufferedReader br = new BufferedReader(new FileReader("highscore.txt"))) {
            String line = br.readLine();
            if (line != null) highScore = Integer.parseInt(line);
        } catch (Exception ignored) {}
    }

    private void saveHighScore() {
        if (score > highScore) {
            highScore = score;
            try (BufferedWriter bw = new BufferedWriter(new FileWriter("highscore.txt"))) {
                bw.write(String.valueOf(highScore));
            } catch (IOException ignored) {}
        }
    }

    public void keyPressed(KeyEvent e) {
        int key = e.getKeyCode();
        if (key == KeyEvent.VK_ENTER && moves == 0) timer.start();
        if (key == KeyEvent.VK_P) paused = !paused;
        if (key == KeyEvent.VK_R && gameOver) resetGame();

        if (!gameOver && !paused) {
            if (key == KeyEvent.VK_W && direction != 'D') { direction = 'U'; moves++; }
            if (key == KeyEvent.VK_S && direction != 'U') { direction = 'D'; moves++; }
            if (key == KeyEvent.VK_A && direction != 'R') { direction = 'L'; moves++; }
            if (key == KeyEvent.VK_D && direction != 'L') { direction = 'R'; moves++; }
        }
    }

    private void resetGame() {
        gameOver = false;
        score = 0;
        moves = 0;
        lengthOfSnake = 3;
        direction = 'R';
        spawnFood();
        timer.start();
    }

    public void keyReleased(KeyEvent e) {}
    public void keyTyped(KeyEvent e) {}

    public static void main(String[] args) {
        new Snake();
    }
}
