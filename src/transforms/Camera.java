package transforms;

/**
 * Kamera (pozorovatel scény): poloha + azimut (otočení kolem osy Z) + zenit (náklon nahoru/dolů).
 */
public class Camera {
    private static final double MAX_ZENITH = Math.toRadians(89);

    private Vec3D position;
    private double azimuth;
    private double zenith;

    public Camera(Vec3D position, double azimuth, double zenith) {
        this.position = position;
        this.azimuth = azimuth;
        this.zenith = clampZenith(zenith);
    }

    public Vec3D getPosition() { return position; }

    /** Směr pohledu (jednotkový vektor). */
    public Vec3D getDirection() {
        return new Vec3D(Math.cos(azimuth) * Math.cos(zenith),
                Math.sin(azimuth) * Math.cos(zenith),
                Math.sin(zenith));
    }

    /** Směr doprava (vždy vodorovný). */
    public Vec3D getRight() {
        return new Vec3D(Math.sin(azimuth), -Math.cos(azimuth), 0);
    }

    public Mat4 getViewMatrix() {
        return Mat4.viewRH(position, getDirection());
    }

    public void forward(double d) { position = position.add(getDirection().mul(d)); }
    public void backward(double d) { forward(-d); }
    public void right(double d) { position = position.add(getRight().mul(d)); }
    public void left(double d) { right(-d); }
    public void up(double d) { position = position.add(new Vec3D(0, 0, d)); }
    public void down(double d) { up(-d); }

    /** Otočení doleva (kladný úhel) / doprava (záporný úhel). */
    public void addAzimuth(double a) { azimuth += a; }

    /** Náklon nahoru (kladný úhel) / dolů (záporný úhel). */
    public void addZenith(double a) { zenith = clampZenith(zenith + a); }

    private static double clampZenith(double z) {
        return Math.max(-MAX_ZENITH, Math.min(MAX_ZENITH, z));
    }
}
