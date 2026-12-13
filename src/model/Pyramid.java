package model;

/** Čtyřboký jehlan (1. skupina těles): čtvercová podstava, vrchol nad středem. Střed tělesa v počátku. */
public class Pyramid extends Solid {
    public Pyramid() {
        double a = 0.75;
        int b0 = addVertex(-a, -a, -a);
        int b1 = addVertex(a, -a, -a);
        int b2 = addVertex(a, a, -a);
        int b3 = addVertex(-a, a, -a);
        int top = addVertex(0, 0, a);
        addEdge(b0, b1);
        addEdge(b1, b2);
        addEdge(b2, b3);
        addEdge(b3, b0);
        addEdge(b0, top);
        addEdge(b1, top);
        addEdge(b2, top);
        addEdge(b3, top);
    }
}
