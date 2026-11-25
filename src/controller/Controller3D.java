package controller;

import raster.Raster;
import rasterize.LineRasterizer;
import rasterize.LineRasterizerTrivial;
import renderer.Renderer;
import solid.*;
import transforms.Camera;
import transforms.Mat4;
import transforms.Mat4PerspRH;
import transforms.Vec3D;
import view.Panel;

public class Controller3D {
    private final Panel panel;
    private final Raster raster;
    private int color;
    private LineRasterizer lineRasterizer;
    private Renderer renderer;
    private Camera camera;
    private Mat4 projectionMatrix;

    private Solid arrow;
    private Solid axisX;
    private Solid axisY;
    private Solid axisZ;

    public Controller3D(Panel panel) {
        this.panel = panel;
        color = 0xc93b2b; // barva pro vykreslování tvarů
        int backgroundColor = 0x000000; // barva pozadí
        // raster
        this.lineRasterizer = new LineRasterizerTrivial(panel.getRaster(), color);
        this.raster = panel.getRaster();

        // 3D
        this.camera = new Camera()
                .withPosition(new Vec3D(0.2, -1.5, 1.0))
                // deleva je plus
                .withAzimuth(Math.toRadians(90))
                // dolu je minus
                .withZenith(Math.toRadians(-23))
                .withFirstPerson(true);

        // perspektivní (a ortografická) projekce
        this.projectionMatrix = new Mat4PerspRH(Math.toRadians(90), panel.getRaster().getHeight() / (double) panel.getRaster().getWidth(), 0.1, 100.0);

        this.renderer = new Renderer(panel.getWidth(), panel.getHeight(), lineRasterizer, camera.getViewMatrix());
        this.renderer.setProjectionMatrix(projectionMatrix);

        arrow = new Arrow();
        axisX = new AxisX();
        axisY = new AxisY();
        axisZ = new AxisZ();

        renderer.render(arrow);
        renderer.render(axisX);
        renderer.render(axisY);
        renderer.render(axisZ);
        panel.repaint();

        initListeners();
    }

    private void initListeners() {

    }
}
