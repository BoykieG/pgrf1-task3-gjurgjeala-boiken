package controller;

import model.*;
import raster.Raster;
import rasterizer.LineRasterizer;
import rasterizer.LineRasterizerTrivial;
import render.Renderer;
import transforms.*;
import view.Panel;

import javax.swing.*;
import java.awt.event.*;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * Ovládání aplikace (podrobně viz README.md nebo klávesa H):
 *  - kamera: W A S D, Q E, Shift (nahoru), Ctrl (dolů), tažení myší (rozhlížení)
 *  - výběr objektu: kliknutí myší na jeho drátový model nebo klávesy 1-7
 *  - transformace aktivního objektu: šipky + PgUp/PgDn (posun), I K / J L / U O (rotace), R F (měřítko)
 *  - M globální/lokální transformace, P perspektivní/pravoúhlá projekce, K ořezání, Mezerník animace
 *  - , a . počet segmentů křivek, H nápověda, C reset scény
 */
public class Controller3D {

    private static final int COLOR_DEFAULT = 0xffffff;
    private static final int COLOR_ACTIVE = 0xffff00;
    private static final int PICK_TOLERANCE = 10; // px

    private static final double MOVE_SPEED = 0.08;
    private static final double TURN_SPEED = 0.025;
    private static final double MOUSE_SENSITIVITY = 0.005;
    private static final double OBJ_MOVE = 0.05;
    private static final double OBJ_ROTATE = 0.03;
    private static final double OBJ_SCALE = 1.02;

    private final Panel panel;
    private final Raster raster;
    private final Renderer renderer;

    private Camera camera;
    private final List<SceneObject> objects = new ArrayList<>();
    private final List<Curve3D> curves = new ArrayList<>();
    private SceneObject active;

    private final Solid axisX = Solid.line(0, 0, 0, 3, 0, 0);
    private final Solid axisY = Solid.line(0, 0, 0, 0, 3, 0);
    private final Solid axisZ = Solid.line(0, 0, 0, 0, 0, 3);
    private final Solid gizmoX = Solid.line(0, 0, 0, 1.3, 0, 0);
    private final Solid gizmoY = Solid.line(0, 0, 0, 0, 1.3, 0);
    private final Solid gizmoZ = Solid.line(0, 0, 0, 0, 0, 1.3);

    private boolean perspective = true;
    private boolean localMode = false;
    private boolean helpVisible = false;
    private int curveSegments = 40;

    private final Set<Integer> pressed = new HashSet<>();
    private int pressX, pressY, lastX, lastY;
    private boolean dragged;

    public Controller3D(Panel panel) {
        this.panel = panel;
        this.raster = panel.getRaster();
        LineRasterizer lineRasterizer = new LineRasterizerTrivial(raster);
        this.renderer = new Renderer(raster, lineRasterizer);

        initScene();
        initListeners();

        new Timer(16, e -> tick()).start();
        render();
    }

    // ------------------------------------------------------------------ scéna

    private void initScene() {
        camera = new Camera(new Vec3D(1.5, -6, 2.5), 1.7586, -0.206);

        objects.clear();
        curves.clear();

        Mat4 pyramidModel = Mat4.rotZ(0.5).mul(Mat4.translation(-3.2, 2, 0));
        objects.add(new SceneObject("Jehlan", new Pyramid(), COLOR_DEFAULT, pyramidModel));
        objects.add(new SceneObject("Kužel", new Cone(20, 0.8, 1.6), COLOR_DEFAULT,
                Mat4.translation(0, 2, 0)));
        objects.add(new SceneObject("Torus", new Torus(1.0, 0.4, 20, 10), COLOR_DEFAULT,
                Mat4.rotX(1.1).mul(Mat4.translation(3.2, 2, 0))));

        // Kubiky: koncové body ve vrcholech jehlanu, ostatní body mimo rovinu, aby byla vidět prostorová křivka.
        // Modelovací matice křivek je na začátku shodná s maticí jehlanu.
        Vec3D baseA = new Vec3D(-0.75, -0.75, -0.75);   // protilehlé vrcholy podstavy jehlanu
        Vec3D baseC = new Vec3D(0.75, 0.75, -0.75);
        Vec3D baseB = new Vec3D(0.75, -0.75, -0.75);
        Vec3D baseD = new Vec3D(-0.75, 0.75, -0.75);
        Vec3D apex = new Vec3D(0, 0, 0.75);

        Curve3D bezier = new Curve3D(new Cubic(Cubic.BEZIER, baseA,
                new Vec3D(-1.2, 0.8, 1.4), new Vec3D(1.2, -0.8, -1.8), baseC)::get, 0, 1, curveSegments);
        Curve3D ferguson = new Curve3D(new Cubic(Cubic.FERGUSON, apex, baseB,
                new Vec3D(3, 3, 0), new Vec3D(0, -3, -3))::get, 0, 1, curveSegments);
        Curve3D coons = new Curve3D(new Cubic(Cubic.COONS, baseD,
                new Vec3D(-1.4, -0.6, 0.3), new Vec3D(1.4, 0.6, 1.0), baseB)::get, 0, 1, curveSegments);
        curves.add(ferguson);
        curves.add(bezier);
        curves.add(coons);

        objects.add(new SceneObject("Fergusonova kubika", ferguson, 0xff66ff, pyramidModel));
        objects.add(new SceneObject("Bézierova kubika", bezier, 0x00ffff, pyramidModel));
        objects.add(new SceneObject("Coonsova kubika", coons, 0xff9933, pyramidModel));

        // Parametrická křivka: Vivianiho křivka (a = 0,5), vystředěná v ose X, nad kuželem
        final double a = 0.5;
        Curve3D viviani = new Curve3D(t -> new Vec3D(a * Math.cos(t), a * Math.sin(t), 2 * a * Math.sin(t / 2)),
                -2 * Math.PI, 2 * Math.PI, curveSegments);
        curves.add(viviani);
        objects.add(new SceneObject("Vivianiho křivka", viviani, 0x88ff44, Mat4.translation(0, 2, 2.1)));

        active = null;
    }

    // ------------------------------------------------------------------ vstupy

    private void initListeners() {
        panel.setFocusable(true);
        panel.setFocusTraversalKeysEnabled(false);

        MouseAdapter mouse = new MouseAdapter() {
            @Override
            public void mousePressed(MouseEvent e) {
                panel.requestFocusInWindow();
                pressX = lastX = e.getX();
                pressY = lastY = e.getY();
                dragged = false;
            }

            @Override
            public void mouseDragged(MouseEvent e) {
                if (!SwingUtilities.isLeftMouseButton(e)) return;
                if (Math.abs(e.getX() - pressX) + Math.abs(e.getY() - pressY) > 4) dragged = true;
                if (dragged) {
                    // rozhlížení: tažení doprava otáčí kameru doprava, tažení dolů naklání pohled dolů
                    camera.addAzimuth(-(e.getX() - lastX) * MOUSE_SENSITIVITY);
                    camera.addZenith(-(e.getY() - lastY) * MOUSE_SENSITIVITY);
                }
                lastX = e.getX();
                lastY = e.getY();
            }

            @Override
            public void mouseReleased(MouseEvent e) {
                if (!dragged && SwingUtilities.isLeftMouseButton(e)) {
                    active = pick(e.getX(), e.getY());
                }
            }
        };
        panel.addMouseListener(mouse);
        panel.addMouseMotionListener(mouse);

        panel.addKeyListener(new KeyAdapter() {
            @Override
            public void keyPressed(KeyEvent e) {
                int code = e.getKeyCode();
                if (!pressed.add(code)) return; // ignoruje automatické opakování klávesy
                switch (code) {
                    case KeyEvent.VK_P -> perspective = !perspective;
                    case KeyEvent.VK_M -> localMode = !localMode;
                    case KeyEvent.VK_K -> renderer.setExactClipping(!renderer.isExactClipping());
                    case KeyEvent.VK_H -> helpVisible = !helpVisible;
                    case KeyEvent.VK_C -> resetAll();
                    case KeyEvent.VK_SPACE -> {
                        if (active != null) active.toggleAnimated();
                    }
                    case KeyEvent.VK_COMMA -> setCurveSegments(curveSegments - 5);
                    case KeyEvent.VK_PERIOD -> setCurveSegments(curveSegments + 5);
                    case KeyEvent.VK_1, KeyEvent.VK_2, KeyEvent.VK_3,
                         KeyEvent.VK_4, KeyEvent.VK_5, KeyEvent.VK_6, KeyEvent.VK_7 -> active = objects.get(code - KeyEvent.VK_1);
                    default -> { }
                }
            }

            @Override
            public void keyReleased(KeyEvent e) {
                pressed.remove(e.getKeyCode());
            }
        });
        panel.addFocusListener(new FocusAdapter() {
            @Override
            public void focusLost(FocusEvent e) {
                pressed.clear();
            }
        });
    }

    private boolean down(int code) {
        return pressed.contains(code);
    }

    /** Jeden krok smyčky: průběžné ovládání klávesami (podržení klávesy), animace, překreslení. */
    private void tick() {
        // kamera
        if (down(KeyEvent.VK_W)) camera.forward(MOVE_SPEED);
        if (down(KeyEvent.VK_S)) camera.backward(MOVE_SPEED);
        if (down(KeyEvent.VK_A)) camera.left(MOVE_SPEED);
        if (down(KeyEvent.VK_D)) camera.right(MOVE_SPEED);
        if (down(KeyEvent.VK_Q)) camera.addAzimuth(TURN_SPEED);
        if (down(KeyEvent.VK_E)) camera.addAzimuth(-TURN_SPEED);
        if (down(KeyEvent.VK_SHIFT)) camera.up(MOVE_SPEED);
        if (down(KeyEvent.VK_CONTROL)) camera.down(MOVE_SPEED);

        // transformace aktivního objektu
        if (active != null) {
            double mx = (down(KeyEvent.VK_RIGHT) ? 1 : 0) - (down(KeyEvent.VK_LEFT) ? 1 : 0);
            double my = (down(KeyEvent.VK_UP) ? 1 : 0) - (down(KeyEvent.VK_DOWN) ? 1 : 0);
            double mz = (down(KeyEvent.VK_PAGE_UP) ? 1 : 0) - (down(KeyEvent.VK_PAGE_DOWN) ? 1 : 0);
            if (mx != 0 || my != 0 || mz != 0) {
                active.translate(new Vec3D(mx * OBJ_MOVE, my * OBJ_MOVE, mz * OBJ_MOVE), localMode);
            }
            rotateBy(0, down(KeyEvent.VK_I), down(KeyEvent.VK_K));
            rotateBy(1, down(KeyEvent.VK_J), down(KeyEvent.VK_L));
            rotateBy(2, down(KeyEvent.VK_U), down(KeyEvent.VK_O));
            if (down(KeyEvent.VK_R)) active.scale(OBJ_SCALE, localMode);
            if (down(KeyEvent.VK_F)) active.scale(1 / OBJ_SCALE, localMode);
        }

        // animace vybraných těles v čase (bonus)
        for (SceneObject o : objects) {
            if (o.isAnimated()) {
                o.rotate(2, 0.02, true);
                o.rotate(0, 0.013, true);
            }
        }

        render();
    }

    private void rotateBy(int axis, boolean plus, boolean minus) {
        if (plus != minus) active.rotate(axis, plus ? OBJ_ROTATE : -OBJ_ROTATE, localMode);
    }

    private void setCurveSegments(int n) {
        curveSegments = Math.max(3, Math.min(200, n));
        for (Curve3D c : curves) c.setSegments(curveSegments);
    }

    private void resetAll() {
        curveSegments = 40;
        perspective = true;
        localMode = false;
        renderer.setExactClipping(false);
        initScene(); // znovu vytvoří scénu i kameru
    }

    // ------------------------------------------------------------------ výběr objektu

    private SceneObject pick(int mx, int my) {
        Mat4 vp = camera.getViewMatrix().mul(projection());
        SceneObject best = null;
        double bestDist = PICK_TOLERANCE;
        for (SceneObject o : objects) {
            for (double[] s : renderer.project(o.getSolid(), o.getModel().mul(vp))) {
                double d = distToSegment(mx, my, s[0], s[1], s[2], s[3]);
                if (d < bestDist) {
                    bestDist = d;
                    best = o;
                }
            }
        }
        return best;
    }

    private static double distToSegment(double px, double py, double x1, double y1, double x2, double y2) {
        double dx = x2 - x1, dy = y2 - y1;
        double len2 = dx * dx + dy * dy;
        double t = len2 == 0 ? 0 : ((px - x1) * dx + (py - y1) * dy) / len2;
        t = Math.max(0, Math.min(1, t));
        return Math.hypot(px - (x1 + t * dx), py - (y1 + t * dy));
    }

    // ------------------------------------------------------------------ vykreslení

    private Mat4 projection() {
        double aspect = (double) raster.getWidth() / raster.getHeight();
        return perspective
                ? Mat4.perspRH(Math.PI / 3, aspect, 0.1, 100)
                : Mat4.orthoRH(14, 14 / aspect, 0.1, 100);
    }

    public void render() {
        raster.clear();
        Mat4 vp = camera.getViewMatrix().mul(projection());

        // osy scény: pouze pohledová a projekční transformace (bez modelovací)
        renderer.draw(axisX, vp, 0xff0000);
        renderer.draw(axisY, vp, 0x00ff00);
        renderer.draw(axisZ, vp, 0x0000ff);

        for (SceneObject o : objects) {
            renderer.draw(o.getSolid(), o.getModel().mul(vp), o == active ? COLOR_ACTIVE : o.getColor());
        }

        if (active != null) drawGizmo(vp);

        panel.setInfoText(statusText(), helpVisible ? HELP : new String[]{"H = nápověda"});
        panel.repaint();
    }

    /** Gizmo ve středu aktivního objektu: osy objektu (lokální režim) nebo osy scény (globální režim). */
    private void drawGizmo(Mat4 vp) {
        Vec3D c = active.getCenter();
        Vec3D ex = localMode ? active.getAxis(0) : new Vec3D(1, 0, 0);
        Vec3D ey = localMode ? active.getAxis(1) : new Vec3D(0, 1, 0);
        Vec3D ez = localMode ? active.getAxis(2) : new Vec3D(0, 0, 1);
        Mat4 g = new Mat4(new double[][]{
                {ex.x, ex.y, ex.z, 0},
                {ey.x, ey.y, ey.z, 0},
                {ez.x, ez.y, ez.z, 0},
                {c.x, c.y, c.z, 1}});
        Mat4 mvp = g.mul(vp);
        renderer.draw(gizmoX, mvp, 0xff0000);
        renderer.draw(gizmoY, mvp, 0x00ff00);
        renderer.draw(gizmoZ, mvp, 0x0000ff);
    }

    private String statusText() {
        return "Projekce: " + (perspective ? "perspektivní" : "pravoúhlá")
                + " | Transformace: " + (localMode ? "lokální" : "globální")
                + " | Ořezání: " + (renderer.isExactClipping() ? "přesné" : "přísné")
                + " | Segmenty křivek: " + curveSegments
                + " | Aktivní: " + (active == null ? "žádný" : active.getName()
                + (active.isAnimated() ? " (animace)" : ""));
    }

    private static final String[] HELP = {
            "Kamera: W A S D pohyb, Q E otáčení, Shift nahoru, Ctrl dolů, tažení myší = rozhlížení",
            "Výběr: kliknutí na těleso / klávesy 1 jehlan, 2 kužel, 3 torus, 4 Ferguson, 5 Bézier, 6 Coons, 7 Viviani",
            "Posun: šipky (X, Y), PgUp/PgDn (Z) | Rotace: I K (X), J L (Y), U O (Z) | Měřítko: R větší, F menší",
            "M globální/lokální transformace | P perspektivní/pravoúhlá | K přísné/přesné ořezání",
            "Mezerník animace aktivního tělesa | , a . méně/více segmentů křivek | C reset scény | H skrýt nápovědu"
    };
}
