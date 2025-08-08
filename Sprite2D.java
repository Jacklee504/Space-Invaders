import java.awt.*;
public class Sprite2D {
    protected double x;
    protected double y;
    protected double width;
    protected double height;
    protected double xSpeed = 0;
    protected Image myImage, myImage2;
    public int winWidth;

    public Sprite2D(Image i, Image i2, int WindowWidth) {
        winWidth = WindowWidth;
        this.myImage = i;
        this.myImage2 = i2;
        x = (Math.random() * 500.0) + 50;
        y = (Math.random() * 200.0) + 50;
        this.width = myImage.getWidth(null);
        this.height = myImage.getHeight(null);
    }

    public double getX() { return x; }
    public double getY() { return y; }
    public double getWidth() { return width; }
    public double getHeight() { return height; }

    public void setPosition(double xx, double yy) {
        this.x = xx;
        this.y = yy;
    }

    public void setXSpeed(double dx) {
        xSpeed = dx;
    }

    public void paint(Graphics g) {
        g.drawImage(myImage, (int) x, (int) y, null);
    }
}
