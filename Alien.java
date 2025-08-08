import java.awt.*;
public class Alien extends Sprite2D {
    public boolean isAlive = true;
    private int framesDrawn = 0;

    public Alien(Image alienImage, Image alienImage2, int windowWidth) {
        super(alienImage, alienImage2, windowWidth);
        this.xSpeed = 1 + InvadersApplication.numWaves;
    }

    @Override
    public void paint(Graphics g) {
        if (isAlive) {
            framesDrawn++;
            if (framesDrawn % 100 < 50)
                g.drawImage(myImage, (int) x, (int) y, null);
            else
                g.drawImage(myImage2, (int) x, (int) y, null);
        }
    }


    public void move() {
        this.x += this.xSpeed;
    }

    public void reverseDirection() {
        for (Alien alien : InvadersApplication.getAliens()) {
            alien.y += 1;
        }
        this.xSpeed = -this.xSpeed;
    }
}