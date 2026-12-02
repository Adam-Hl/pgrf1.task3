package renderer;

import rasterize.LineRasterizer;
import solid.Solid;
import transforms.Mat4;
import transforms.Point3D;
import transforms.Vec3D;

public class Renderer {
    private int with;
    private int height;
    private LineRasterizer lineRasterizer;
    private Mat4 viewMatrix;
    private Mat4 projectionMatrix;

    public Renderer(int with, int height, LineRasterizer lineRasterizer, Mat4 viewMatrix) {
        this.with = with;
        this.height = height;
        this.lineRasterizer = lineRasterizer;
        this.viewMatrix = viewMatrix;
    }

    public void render(Solid solid) {
        for (int i = 0; i < solid.getIb().size()-1; i += 2) {
            int indexA = solid.getIb().get(i);
            int indexB = solid.getIb().get(i + 1);

            Point3D pA = solid.getVb().get(indexA);
            Point3D pB = solid.getVb().get(indexB);

            // model space -> world space -> view space -> clip space
            pA = pA.mul(solid.getModel()).mul(viewMatrix).mul(projectionMatrix);
            pB = pB.mul(solid.getModel()).mul(viewMatrix).mul(projectionMatrix);

            //TODO: ořezání

            // dehomogenizace
            // TODO: ošetření w = 0
            Vec3D vA = pA.mul(1.0 / pA.getW()).ignoreW();
            Vec3D vB = pB.mul(1.0 / pB.getW()).ignoreW();

            // transformace do okna obrazovky
            // předělat na zvlášt metodu
            vA = vA.mul(new Vec3D(1, -1, 1)).add(new Vec3D(1, 1, 0)).mul(new Vec3D((with - 1) / 2.0, (height - 1) / 2.0, 1));
            vB = vB.mul(new Vec3D(1, -1, 1)).add(new Vec3D(1, 1, 0)).mul(new Vec3D((with - 1) / 2.0, (height - 1) / 2.0, 1));

            lineRasterizer.rasterize((int) Math.round(vA.getX()), (int) Math.round(vA.getY()), (int) Math.round(vB.getX()), (int) Math.round(vB.getY()));
        }
    }

    public void setViewMatrix(Mat4 viewMatrix) {
        this.viewMatrix = viewMatrix;
    }

    public void setProjectionMatrix(Mat4 projectionMatrix) {
        this.projectionMatrix = projectionMatrix;
    }
}
