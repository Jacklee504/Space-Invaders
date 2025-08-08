import javax.swing.*;
import java.awt.*;
import java.awt.event.KeyEvent;
import java.awt.event.KeyListener;
import java.awt.geom.Rectangle2D;
import java.awt.image.*;
import java.util.ArrayList;
import java.util.Iterator;

public class InvadersApplication extends JFrame implements Runnable, KeyListener {
    public static final Dimension WindowSize = new Dimension(800, 600);
    private static final int NUMALIENS = 30;
    private static final Alien[] AliensArray = new Alien[NUMALIENS];
    private Spaceship PlayerShip;
    public Image shipImage;
    private final Image bulletImage;
    public final Image alienImage1;
    public final Image alienImage2;
    private final ArrayList<Bullet> bulletsList = new ArrayList<>();
    private final BufferStrategy strategy;
    private GameState gameState;
    private int score;
    private boolean isGameInProgress = true;
    private final int alienImageWidth;
    protected static int numWaves;

    public InvadersApplication() {
        this.setTitle("Week 3 Assignment");
        this.setGameState(GameState.MENU);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        addKeyListener(this);
        setFocusable(true);

        shipImage = new ImageIcon("/Users/jacklee/Downloads/ct255-images/player_ship.png").getImage();
        bulletImage = new ImageIcon("/Users/jacklee/Downloads/ct255-images/bullet.png").getImage();
        alienImage1 = new ImageIcon("/Users/jacklee/Downloads/ct255-images/alien_ship_1.png").getImage();
        alienImage2 = new ImageIcon("/Users/jacklee/Downloads/ct255-images/alien_ship_2.png").getImage();
        alienImageWidth = alienImage1.getWidth(null);

        PlayerShip = new Spaceship(shipImage, WindowSize.width);
        PlayerShip.setPosition(WindowSize.width / 2.0, WindowSize.height - 50);

        setAliensPositions();

        setBounds(100, 100, WindowSize.width, WindowSize.height);
        setVisible(true);

        createBufferStrategy(2);
        strategy = getBufferStrategy();

        Thread t = new Thread(this);
        t.start();
    }

    private void setAliensPositions() {
        AliensArray[0] = new Alien(alienImage1, alienImage2, WindowSize.width);
        AliensArray[0].setPosition(30, 50);

        for (int i = 0; i < NUMALIENS; i++) {
            int columns = NUMALIENS / 5;
                int row = i / columns;
                int col = i % columns;

                double xPos = col * (alienImageWidth + 10) + 50;
                double yPos = row * (alienImage1.getHeight(null) + 10) + 50;

                AliensArray[i] = new Alien(alienImage1, alienImage2, WindowSize.width);
                AliensArray[i].setPosition(xPos, yPos);

        }
    }

    public void run() {
        while (isGameInProgress) {
            try {
                PlayerShip.move();

                for (int i = 0; i < NUMALIENS; i++) {
                    AliensArray[i].move();
                }

                for (Alien alien : AliensArray) {
                    if(alien.isAlive) {
                        if (alien.getX() <= 0 || alien.getX() >= WindowSize.width - alien.getWidth()) {
                            for (int i = 0; i < NUMALIENS; i++) {
                                AliensArray[i].reverseDirection();
                            }
                            break;
                        }
                    }
                }
                checkAllCollisions();
                boolean allAliensDead = true;
                for (Alien alien : AliensArray) {
                    if (alien.isAlive) {
                        allAliensDead = false;
                        break;
                    }
                }

                if (allAliensDead) {
                    bulletsList.clear();
                    startNewWave();
                }

                Iterator<Bullet> iterator = bulletsList.iterator();
                while (iterator.hasNext()) {
                    Bullet b = iterator.next();
                    b.move();

                    if (b.getY() <= 0 || b.getY() >= WindowSize.height) {
                        iterator.remove();
                    }

                    for (int i = 0; i < NUMALIENS; i++) {
                        if (AliensArray[i].isAlive && checkCollision(AliensArray[i], b)) {
                            AliensArray[i].isAlive = false;
                            iterator.remove();
                            break;
                        }
                    }
                }

                repaint();
                Thread.sleep(20);
            } catch (InterruptedException e) {
                break;
            }
        }
    }

    @Override
    public void keyPressed(KeyEvent e) {
        int keyCode = e.getKeyCode();
        if (this.gameState == GameState.MENU) {
            if (keyCode == KeyEvent.VK_ENTER) {
                this.setGameState(GameState.PLAYING);
            }
        } else if (this.gameState == GameState.PLAYING) {
            if ((keyCode == KeyEvent.VK_LEFT) || (keyCode == KeyEvent.VK_A)) {
                PlayerShip.setXSpeed(-10.0);
            } else if ((keyCode == KeyEvent.VK_RIGHT) || (keyCode == KeyEvent.VK_D)) {
                PlayerShip.setXSpeed(10.0);
            } else if (keyCode == KeyEvent.VK_SPACE) {
                shootBullet();
            }
        } else if (this.gameState == GameState.GAME_OVER) {
            if (keyCode == KeyEvent.VK_R) {
                startNewGame();
            }
        }
    }

    private void setGameState(GameState gameState) {
        this.gameState = gameState;
    }


    public void keyReleased(KeyEvent e) {
        int keyCode = e.getKeyCode();
        if ((keyCode == KeyEvent.VK_LEFT) || (keyCode == KeyEvent.VK_A)) {
            PlayerShip.setXSpeed(0);
        } else if ((keyCode == KeyEvent.VK_RIGHT) || (keyCode == KeyEvent.VK_D)) {
            PlayerShip.setXSpeed(0);
        }
    }

    public void keyTyped(KeyEvent e){}

    public void shootBullet() {
        Bullet b = new Bullet(bulletImage, WindowSize.width, PlayerShip);
        if(b.getY() <= 1){
            bulletsList.remove(b);
        }
        b.setPosition(PlayerShip.getX() + 54.0 / 2, PlayerShip.getY());
        if(bulletsList.size() < 5) {
            bulletsList.add(b);
        }

    }

    public boolean checkCollision(Sprite2D a, Sprite2D b) {
        Rectangle2D.Double r1 = new Rectangle2D.Double(a.getX(), a.getY(), a.getWidth(), a.getHeight());
        Rectangle2D.Double r2 = new Rectangle2D.Double(b.getX(), b.getY(), b.getWidth(), b.getHeight());

            if (r1.intersects(r2)) {
            if (a instanceof Alien && b instanceof Bullet || a instanceof Bullet && b instanceof Alien) {
                score += 10*(numWaves+1);

            }
            return true;
        }
        return false;
    }

    public void checkAllCollisions() {
        for (Alien alien : AliensArray) {
            if(alien.isAlive) {
                if (checkCollision(PlayerShip, alien)) {
                    this.setGameState(GameState.GAME_OVER);
                    break;
                }
            }
        }
    }

    @Override
    public void paint(Graphics g) {
        strategy.getDrawGraphics();
        g.setColor(Color.BLACK);
        g.fillRect(0, 0, getWidth(), getHeight());
        g.setColor(Color.WHITE);
        g.drawString("Score: " + score, 20, 50);
        if (this.gameState == GameState.MENU) {
            drawMenuScreen(g);
        } else if (this.gameState == GameState.PLAYING) {
            PlayerShip.paint(g);
            for (Sprite2D alien : AliensArray) {
                alien.paint(g);
            }
            for (Bullet bullet : bulletsList) {
                bullet.paint(g);
            }
        } else if (this.gameState == GameState.GAME_OVER) {
            drawGameOverScreen(g);
        }
    }

    public void drawMenuScreen(Graphics g) {
        g.setFont(new Font("Arial", Font.BOLD, 30));
        g.setColor(Color.WHITE);
        g.drawString("SPACE INVADERS", 200, 200);
        g.drawString("Press enter to Start", 200, 300);
    }

    private void drawGameOverScreen(Graphics g) {
        g.setFont(new Font("Arial", Font.BOLD, 30));
        g.setColor(Color.RED);
        g.drawString("GAME OVER!", 200, 100);
        g.drawString("You scored: " + score, 200, 200);
        g.drawString("Press R to Restart", 200, 300);
    }

    private void startNewGame() {
        this.setGameState(GameState.PLAYING);
        this.score = 0;
        numWaves = 0;
        this.bulletsList.clear();
        PlayerShip.x = WindowSize.width / 2.0 - PlayerShip.width / 2;
        setAliensPositions();
        checkAllCollisions();
    }

    public static void main(String[] args) {
        InvadersApplication w = new InvadersApplication();
    }

    public static Alien[] getAliens() {
        return AliensArray;
    }

    private void startNewWave(){
        numWaves++;
        setAliensPositions();
        run();
    }

    public enum GameState {
        MENU,
        PLAYING,
        GAME_OVER
    }
}