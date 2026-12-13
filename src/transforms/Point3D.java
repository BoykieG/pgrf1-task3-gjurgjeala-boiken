package transforms;

/** Bod v homogenních souřadnicích (řádkový vektor, násobí se maticí zprava: p * M). */
public class Point3D {
    public final double x, y, z, w;

    public Point3D(double x, double y, double z, double w) {
        this.x = x;
        this.y = y;
        this.z = z;
        this.w = w;
    }

    public Point3D(double x, double y, double z) {
        this(x, y, z, 1);
    }

    public Point3D(Vec3D v) {
        this(v.x, v.y, v.z, 1);
    }

    public Point3D mul(Mat4 m) {
        double[][] a = m.m;
        return new Point3D(
                x * a[0][0] + y * a[1][0] + z * a[2][0] + w * a[3][0],
                x * a[0][1] + y * a[1][1] + z * a[2][1] + w * a[3][1],
                x * a[0][2] + y * a[1][2] + z * a[2][2] + w * a[3][2],
                x * a[0][3] + y * a[1][3] + z * a[2][3] + w * a[3][3]);
    }
}
