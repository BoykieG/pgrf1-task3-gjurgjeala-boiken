package model;

/**
 * Torus (3. skupina těles): R = vzdálenost středu trubice od středu tělesa, r = poloměr trubice,
 * m = počet dělení kolem hlavní osy, n = počet dělení trubice. Osa tori je osa Z.
 */
public class Torus extends Solid {
    public Torus(double R, double r, int m, int n) {
        int[][] idx = new int[m][n];
        for (int i = 0; i < m; i++) {
            double u = 2 * Math.PI * i / m;
            for (int j = 0; j < n; j++) {
                double v = 2 * Math.PI * j / n;
                double rho = R + r * Math.cos(v);
                idx[i][j] = addVertex(rho * Math.cos(u), rho * Math.sin(u), r * Math.sin(v));
            }
        }
        for (int i = 0; i < m; i++) {
            for (int j = 0; j < n; j++) {
                addEdge(idx[i][j], idx[(i + 1) % m][j]);   // rovnoběžky
                addEdge(idx[i][j], idx[i][(j + 1) % n]);   // řezy trubicí
            }
        }
    }
}
