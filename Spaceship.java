import java.awt.*;

public class Spaceship extends Sprite2D {
    private final int shipWidth;

    public Spaceship(Image shipImage, int windowWidth) {
        super(shipImage, shipImage, windowWidth);
        this.winWidth = windowWidth;
        this.shipWidth = shipImage.getWidth(null);
        x = windowWidth / 2.0 - shipWidth / 2.0;
    }

    public void move() {
        x += xSpeed;

        if (x < 0) {
            x = 0;
        } else if (x + shipWidth > winWidth) {
            x = winWidth - shipWidth;
        }
    }
}