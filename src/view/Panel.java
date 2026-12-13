package view;

import raster.Raster;
import raster.RasterBufferedImage;

import javax.swing.*;
import java.awt.*;

public class Panel extends JPanel {

    private final Raster raster;
    private String statusText = "";
    private String[] helpLines = new String[0];

    public Panel(int width, int height) {
        setPreferredSize(new Dimension(width, height));
        raster = new RasterBufferedImage(width, height);
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        g.drawImage(((RasterBufferedImage) raster).getImage(), 0, 0, null);

        // texty nad plátnem (nejsou součástí rastru)
        int y = getHeight() - 10;
        g.setColor(Color.GRAY);
        for (int i = helpLines.length - 1; i >= 0; i--) {
            g.drawString(helpLines[i], 10, y);
            y -= 14;
        }
        g.setColor(Color.LIGHT_GRAY);
        g.drawString(statusText, 10, y);
    }

    public Raster getRaster() {
        return raster;
    }

    public void setInfoText(String statusText, String[] helpLines) {
        this.statusText = statusText;
        this.helpLines = helpLines;
    }
}
