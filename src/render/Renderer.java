package render;

import model.Solid;
import raster.Raster;
import rasterizer.LineRasterizer;
import transforms.Mat4;
import transforms.Point3D;

import java.util.ArrayList;
import java.util.List;

/**
 * Zobrazovací řetězec drátového modelu: modelovací * pohledová * projekční matice -> ořezání
 * zobrazovacím objemem (v homogenních souřadnicích) -> dehomogenizace -> transformace do okna.
 */
public class Renderer {

    private final Raster raster;
    private final LineRasterizer lineRasterizer;
    private boolean exactClipping = false;

    public Renderer(Raster raster, LineRasterizer lineRasterizer) {
        this.raster = raster;
        this.lineRasterizer = lineRasterizer;
    }

    public boolean isExactClipping() { return exactClipping; }
    public void setExactClipping(boolean exactClipping) { this.exactClipping = exactClipping; }

    /** Vykreslí model; mvp = model * view * projection. */
    public void draw(Solid solid, Mat4 mvp, int color) {
        lineRasterizer.setColor(color);
        for (double[] s : project(solid, mvp)) {
            lineRasterizer.rasterize((int) Math.round(s[0]), (int) Math.round(s[1]),
                    (int) Math.round(s[2]), (int) Math.round(s[3]));
        }
    }

    /** Vrátí hrany v souřadnicích okna jako {x1, y1, x2, y2} po ořezání zobrazovacím objemem. */
    public List<double[]> project(Solid solid, Mat4 mvp) {
        List<Point3D> src = solid.getVertices();
        Point3D[] c = new Point3D[src.size()];
        for (int i = 0; i < c.length; i++) c[i] = src.get(i).mul(mvp);

        List<double[]> out = new ArrayList<>();
        for (int[] e : solid.getEdges()) {
            Point3D a = c[e[0]], b = c[e[1]];
            if (exactClipping) {
                double[] t = clipParams(a, b);
                if (t == null) continue;
                Point3D na = lerp(a, b, t[0]);
                Point3D nb = lerp(a, b, t[1]);
                a = na;
                b = nb;
            } else if (!inside(a) || !inside(b)) {
                continue; // striktní ořezání: celá hrana pryč, pokud částečně leží mimo objem
            }
            out.add(new double[]{sx(a), sy(a), sx(b), sy(b)});
        }
        return out;
    }

    // ---- ořezání ----

    /** Bod je uvnitř zobrazovacího objemu: -w <= x <= w, -w <= y <= w, 0 <= z <= w. */
    private static boolean inside(Point3D p) {
        return p.w > 0 && -p.w <= p.x && p.x <= p.w && -p.w <= p.y && p.y <= p.w && 0 <= p.z && p.z <= p.w;
    }

    /** Vzdálenost bodu od i-té ořezávací roviny (nezáporná = uvnitř). */
    private static double boundary(Point3D p, int plane) {
        return switch (plane) {
            case 0 -> p.w + p.x;
            case 1 -> p.w - p.x;
            case 2 -> p.w + p.y;
            case 3 -> p.w - p.y;
            case 4 -> p.z;
            default -> p.w - p.z;
        };
    }

    /** Liang-Barsky v homogenních souřadnicích; vrací {t0, t1} nebo null, pokud je hrana celá venku. */
    private static double[] clipParams(Point3D a, Point3D b) {
        double t0 = 0, t1 = 1;
        for (int plane = 0; plane < 6; plane++) {
            double ba = boundary(a, plane), bb = boundary(b, plane);
            if (ba < 0 && bb < 0) return null;
            if (ba >= 0 && bb >= 0) continue;
            double t = ba / (ba - bb);
            if (ba < 0) t0 = Math.max(t0, t);
            else t1 = Math.min(t1, t);
            if (t0 > t1) return null;
        }
        return new double[]{t0, t1};
    }

    private static Point3D lerp(Point3D a, Point3D b, double t) {
        return new Point3D(a.x + (b.x - a.x) * t, a.y + (b.y - a.y) * t,
                a.z + (b.z - a.z) * t, a.w + (b.w - a.w) * t);
    }

    // ---- dehomogenizace a transformace do okna ----

    private double sx(Point3D p) {
        return (p.x / p.w + 1) * 0.5 * (raster.getWidth() - 1);
    }

    private double sy(Point3D p) {
        return (1 - p.y / p.w) * 0.5 * (raster.getHeight() - 1);
    }
}
