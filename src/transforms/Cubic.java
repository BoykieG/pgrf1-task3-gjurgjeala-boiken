package transforms;

/**
 * Kubika zadaná maticí báze: p(t) = [t^3 t^2 t 1] * M * G, kde řádky G jsou zadané body/vektory.
 */
public class Cubic {

    /** Fergusonova kubika; řádky G: P1, P4, tečný vektor v P1, tečný vektor v P4. */
    public static final Mat4 FERGUSON = new Mat4(new double[][]{
            {2, -2, 1, 1},
            {-3, 3, -2, -1},
            {0, 0, 1, 0},
            {1, 0, 0, 0}});

    /** Bézierova kubika; řádky G: řídicí body P1, P2, P3, P4. */
    public static final Mat4 BEZIER = new Mat4(new double[][]{
            {-1, 3, -3, 1},
            {3, -6, 3, 0},
            {-3, 3, 0, 0},
            {1, 0, 0, 0}});

    /** Coonsova kubika (B-spline); řádky G: P1, P2, P3, P4. Křivka body P1 a P4 neprochází. */
    public static final Mat4 COONS = new Mat4(new double[][]{
            {-1.0 / 6, 3.0 / 6, -3.0 / 6, 1.0 / 6},
            {3.0 / 6, -6.0 / 6, 3.0 / 6, 0},
            {-3.0 / 6, 0, 3.0 / 6, 0},
            {1.0 / 6, 4.0 / 6, 1.0 / 6, 0}});

    private final Mat4 coefficients; // M * G

    public Cubic(Mat4 basis, Vec3D g1, Vec3D g2, Vec3D g3, Vec3D g4) {
        Mat4 g = new Mat4(new double[][]{
                {g1.x, g1.y, g1.z, 0},
                {g2.x, g2.y, g2.z, 0},
                {g3.x, g3.y, g3.z, 0},
                {g4.x, g4.y, g4.z, 0}});
        coefficients = basis.mul(g);
    }

    /** Bod křivky pro parametr t in <0,1>. */
    public Vec3D get(double t) {
        double[] tv = {t * t * t, t * t, t, 1};
        double[] r = new double[3];
        for (int j = 0; j < 3; j++)
            for (int i = 0; i < 4; i++)
                r[j] += tv[i] * coefficients.m[i][j];
        return new Vec3D(r[0], r[1], r[2]);
    }
}
