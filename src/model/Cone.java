package model;

/** Kužel (2. skupina těles): podstava je pravidelný n-úhelník, vrchol nad středem. */
public class Cone extends Solid {
    public Cone(int n, double radius, double height) {
        int[] ring = new int[n];
        for (int i = 0; i < n; i++) {
            double u = 2 * Math.PI * i / n;
            ring[i] = addVertex(radius * Math.cos(u), radius * Math.sin(u), -height / 2);
        }
        int top = addVertex(0, 0, height / 2);
        for (int i = 0; i < n; i++) {
            addEdge(ring[i], ring[(i + 1) % n]);
            addEdge(ring[i], top);
        }
    }
}
