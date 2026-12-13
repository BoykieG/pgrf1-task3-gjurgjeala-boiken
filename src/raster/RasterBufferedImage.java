package raster;

import java.awt.*;
import java.awt.image.BufferedImage;

public class RasterBufferedImage implements Raster {

    public static final int BACKGROUND_COLOR = 0x000000;

    private final BufferedImage image;

    public RasterBufferedImage(int width, int height) {
        image = new BufferedImage(width, height, BufferedImage.TYPE_INT_RGB);
        clear();
    }

    @Override
    public void setPixel(int x, int y, int color) {
        // ošetření vykreslení mimo plátno
        if (x < 0 || y < 0 || x >= image.getWidth() || y >= image.getHeight()) {
            return;
        }
        image.setRGB(x, y, color);
    }

    @Override
    public int getPixel(int x, int y) {
        if (x < 0 || y < 0 || x >= image.getWidth() || y >= image.getHeight()) {
            return -1;
        }
        // maska odstraní alfa bajt (0xFF), aby odpovídala 24bitovým barvám RGB
        return image.getRGB(x, y) & 0xFFFFFF;
    }

    @Override
    public int getWidth() {
        return image.getWidth();
    }

    @Override
    public int getHeight() {
        return image.getHeight();
    }

    public BufferedImage getImage() {
        return image;
    }

    @Override
    public void clear() {
        Graphics g = image.getGraphics();
        g.setColor(new Color(BACKGROUND_COLOR));
        g.fillRect(0, 0, image.getWidth(), image.getHeight());
        g.dispose();
    }
}
