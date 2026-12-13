package transforms;

/**
 * Matice 4x4 pro ŘÁDKOVÉ vektory (stejná konvence jako knihovna transforms z cvičení):
 * p' = p * M, složení "nejdřív A, pak B" je A.mul(B). Pravotočivý systém, osa Z míří vzhůru.
 */
public class Mat4 {
    public final double[][] m;

    public Mat4(double[][] m) {
        this.m = m;
    }

    public static Mat4 identity() {
        return new Mat4(new double[][]{{1, 0, 0, 0}, {0, 1, 0, 0}, {0, 0, 1, 0}, {0, 0, 0, 1}});
    }

    /** this * o  (nejdřív this, potom o). */
    public Mat4 mul(Mat4 o) {
        double[][] r = new double[4][4];
        for (int i = 0; i < 4; i++)
            for (int j = 0; j < 4; j++)
                for (int k = 0; k < 4; k++)
                    r[i][j] += m[i][k] * o.m[k][j];
        return new Mat4(r);
    }

    // ---- modelovací transformace ----

    public static Mat4 translation(double dx, double dy, double dz) {
        Mat4 t = identity();
        t.m[3][0] = dx;
        t.m[3][1] = dy;
        t.m[3][2] = dz;
        return t;
    }

    public static Mat4 translation(Vec3D v) {
        return translation(v.x, v.y, v.z);
    }

    public static Mat4 scale(double sx, double sy, double sz) {
        Mat4 s = identity();
        s.m[0][0] = sx;
        s.m[1][1] = sy;
        s.m[2][2] = sz;
        return s;
    }

    public static Mat4 rotX(double a) {
        double c = Math.cos(a), s = Math.sin(a);
        return new Mat4(new double[][]{{1, 0, 0, 0}, {0, c, s, 0}, {0, -s, c, 0}, {0, 0, 0, 1}});
    }

    public static Mat4 rotY(double a) {
        double c = Math.cos(a), s = Math.sin(a);
        return new Mat4(new double[][]{{c, 0, -s, 0}, {0, 1, 0, 0}, {s, 0, c, 0}, {0, 0, 0, 1}});
    }

    public static Mat4 rotZ(double a) {
        double c = Math.cos(a), s = Math.sin(a);
        return new Mat4(new double[][]{{c, s, 0, 0}, {-s, c, 0, 0}, {0, 0, 1, 0}, {0, 0, 0, 1}});
    }

    // ---- pohledová transformace ----

    /** Pohledová matice: kamera v bodě eye hledí ve směru dir, "nahoru" je osa Z. */
    public static Mat4 viewRH(Vec3D eye, Vec3D dir) {
        Vec3D f = dir.normalized();
        Vec3D s = f.cross(new Vec3D(0, 0, 1)).normalized(); // doprava
        Vec3D u = s.cross(f);                                // nahoru
        return new Mat4(new double[][]{
                {s.x, u.x, -f.x, 0},
                {s.y, u.y, -f.y, 0},
                {s.z, u.z, -f.z, 0},
                {-s.dot(eye), -u.dot(eye), f.dot(eye), 1}});
    }

    // ---- projekční transformace (po dehomogenizaci: x,y in <-1,1>, z in <0,1>) ----

    /** Perspektivní projekce. alpha = vertikální úhel záběru, aspect = šířka/výška. */
    public static Mat4 perspRH(double alpha, double aspect, double zn, double zf) {
        double e = 1.0 / Math.tan(alpha / 2);
        return new Mat4(new double[][]{
                {e / aspect, 0, 0, 0},
                {0, e, 0, 0},
                {0, 0, zf / (zn - zf), -1},
                {0, 0, zf * zn / (zn - zf), 0}});
    }

    /** Pravoúhlá projekce; w, h = rozměry zobrazovaného kvádru v souřadnicích scény. */
    public static Mat4 orthoRH(double w, double h, double zn, double zf) {
        return new Mat4(new double[][]{
                {2 / w, 0, 0, 0},
                {0, 2 / h, 0, 0},
                {0, 0, 1 / (zn - zf), 0},
                {0, 0, zn / (zn - zf), 1}});
    }
}
