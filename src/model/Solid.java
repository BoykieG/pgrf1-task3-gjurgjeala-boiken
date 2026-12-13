package model;

import transforms.Point3D;

import java.util.ArrayList;
import java.util.List;

/** Drátový model: seznam vrcholů a hran (dvojice indexů vrcholů). */
public class Solid {
    protected final List<Point3D> vertices = new ArrayList<>();
    protected final List<int[]> edges = new ArrayList<>();

    public List<Point3D> getVertices() { return vertices; }
    public List<int[]> getEdges() { return edges; }

    protected int addVertex(double x, double y, double z) {
        vertices.add(new Point3D(x, y, z));
        return vertices.size() - 1;
    }

    protected void addEdge(int a, int b) {
        edges.add(new int[]{a, b});
    }

    /** Pomocný model s jedinou úsečkou. */
    public static Solid line(double x1, double y1, double z1, double x2, double y2, double z2) {
        Solid s = new Solid();
        s.addEdge(s.addVertex(x1, y1, z1), s.addVertex(x2, y2, z2));
        return s;
    }
}
