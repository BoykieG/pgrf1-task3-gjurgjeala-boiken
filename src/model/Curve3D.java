package model;

import transforms.Vec3D;

import java.util.function.DoubleFunction;

/**
 * Prostorová křivka dána funkcí parametru t in <tMin, tMax> (kubika, Vivianiho křivka, ...),
 * vykreslená jako lomená čára o zadaném počtu segmentů.
 */
public class Curve3D extends Solid {
    private final DoubleFunction<Vec3D> function;
    private final double tMin, tMax;
    private int segments;

    public Curve3D(DoubleFunction<Vec3D> function, double tMin, double tMax, int segments) {
        this.function = function;
        this.tMin = tMin;
        this.tMax = tMax;
        setSegments(segments);
    }

    public int getSegments() { return segments; }

    /** Řízení přesnosti vykreslení křivky. */
    public void setSegments(int segments) {
        this.segments = Math.max(2, segments);
        vertices.clear();
        edges.clear();
        for (int i = 0; i <= this.segments; i++) {
            Vec3D p = function.apply(tMin + (tMax - tMin) * i / this.segments);
            int v = addVertex(p.x, p.y, p.z);
            if (i > 0) addEdge(v - 1, v);
        }
    }
}
