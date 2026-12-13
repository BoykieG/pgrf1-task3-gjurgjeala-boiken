package model;

import transforms.Mat4;
import transforms.Vec3D;

/**
 * Objekt scény = drátový model + modelovací matice + barva.
 * Transformace lze provádět lokálně (v souřadném systému objektu) i globálně (podle os scény,
 * se středem v těžišti objektu).
 */
public class SceneObject {
    private final String name;
    private final Solid solid;
    private final int color;
    private Mat4 model;
    private final Mat4 initialModel;
    private boolean animated;

    public SceneObject(String name, Solid solid, int color, Mat4 model) {
        this.name = name;
        this.solid = solid;
        this.color = color;
        this.model = model;
        this.initialModel = model;
    }

    public String getName() { return name; }
    public Solid getSolid() { return solid; }
    public int getColor() { return color; }
    public Mat4 getModel() { return model; }
    public boolean isAnimated() { return animated; }
    public void toggleAnimated() { animated = !animated; }

    public void reset() {
        model = initialModel;
        animated = false;
    }

    /** Střed objektu ve scéně (obraz počátku modelu). */
    public Vec3D getCenter() {
        return new Vec3D(model.m[3][0], model.m[3][1], model.m[3][2]);
    }

    /** Jednotkový vektor osy objektu (0 = x, 1 = y, 2 = z) ve scéně. */
    public Vec3D getAxis(int axis) {
        return new Vec3D(model.m[axis][0], model.m[axis][1], model.m[axis][2]).normalized();
    }

    public void translate(Vec3D d, boolean local) {
        Mat4 t = Mat4.translation(d);
        model = local ? t.mul(model) : model.mul(t);
    }

    /** axis: 0 = X, 1 = Y, 2 = Z. */
    public void rotate(int axis, double angle, boolean local) {
        Mat4 r = switch (axis) {
            case 0 -> Mat4.rotX(angle);
            case 1 -> Mat4.rotY(angle);
            default -> Mat4.rotZ(angle);
        };
        model = local ? r.mul(model) : aroundCenter(r);
    }

    /** Rovnoměrná změna měřítka (násobek f). */
    public void scale(double f, boolean local) {
        Mat4 s = Mat4.scale(f, f, f);
        model = local ? s.mul(model) : aroundCenter(s);
    }

    private Mat4 aroundCenter(Mat4 op) {
        Vec3D c = getCenter();
        return model.mul(Mat4.translation(c.mul(-1))).mul(op).mul(Mat4.translation(c));
    }
}
