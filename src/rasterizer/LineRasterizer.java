package rasterizer;

import raster.Raster;

public abstract class LineRasterizer {
    protected final Raster raster;
    protected int color = 0xffffff;

    public LineRasterizer(Raster raster) {
        this.raster = raster;
    }

    public void setColor(int color) {
        this.color = color;
    }

    public abstract void rasterize(int x1, int y1, int x2, int y2);
}
