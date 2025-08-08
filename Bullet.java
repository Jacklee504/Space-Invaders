import java.awt.*;
public class Bullet extends Sprite2D {

    public Bullet(Image bulletImage, int windowWidth, Spaceship spaceship) {
        super(bulletImage, bulletImage, windowWidth);
        this.x = spaceship.getX() + spaceship.getWidth() / 2 - this.getWidth() / 2;
        this.y = spaceship.getY();
    }

    public void move() {
        y -= 5;
    }
}