package renderer;

import rasterize.LineRasterizer;
import solid.Solid;
import transforms.Mat4;
import transforms.Point3D;
import transforms.Vec3D;

public class Renderer {
    private int width;
    private int height;
    private LineRasterizer lineRasterizer;
    private Mat4 viewMatrix;
    private Mat4 projectionMatrix;
    // ořezávací plochy
    private enum ClipPlane {
        NEAR, FAR, LEFT, RIGHT, BOTTOM, TOP
    }

    public Renderer(int with, int height, LineRasterizer lineRasterizer, Mat4 viewMatrix) {
        this.width = with;
        this.height = height;
        this.lineRasterizer = lineRasterizer;
        this.viewMatrix = viewMatrix;
    }

    public void render(Solid solid) {
        Mat4 MVP = solid.getModel().mul(viewMatrix).mul(projectionMatrix);
        for (int i = 0; i < solid.getIb().size()-1; i += 2) {
            int indexA = solid.getIb().get(i);
            int indexB = solid.getIb().get(i + 1);

            Point3D pA = solid.getVb().get(indexA);
            Point3D pB = solid.getVb().get(indexB);

            // model space -M-> world space -V-> view space -P-> clip space
            pA = pA.mul(MVP);
            pB = pB.mul(MVP);;

            // ořezání
            Point3D[] clipped = clipLine(pA, pB);
            if (clipped == null) {
                continue;
            }
            pA = clipped[0];
            pB = clipped[1];

            // dehomogenizace -> NDC
            Vec3D vA = pA.mul(1.0 / pA.getW()).ignoreW();
            Vec3D vB = pB.mul(1.0 / pB.getW()).ignoreW();

            // transformace do okna obrazovky
            // TODO:předělat na zvlášt metodu
            vA = vA.mul(new Vec3D(1, -1, 1)).add(new Vec3D(1, 1, 0)).mul(new Vec3D((width - 1) / 2.0, (height - 1) / 2.0, 1));
            vB = vB.mul(new Vec3D(1, -1, 1)).add(new Vec3D(1, 1, 0)).mul(new Vec3D((width - 1) / 2.0, (height - 1) / 2.0, 1));

            lineRasterizer.setColor(solid.getColor());
            lineRasterizer.rasterize((int) Math.round(vA.getX()), (int) Math.round(vA.getY()), (int) Math.round(vB.getX()), (int) Math.round(vB.getY()));
        }
    }

    public void setViewMatrix(Mat4 viewMatrix) {
        this.viewMatrix = viewMatrix;
    }

    public void setProjectionMatrix(Mat4 projectionMatrix) {
        this.projectionMatrix = projectionMatrix;
    }

    private Point3D[] clipLine(Point3D pA, Point3D pB) {
        boolean aInside = isInside(pA);
        boolean bInside = isInside(pB);

        if (aInside && bInside) {
            return new Point3D[]{pA, pB}; // oba body jsou uvnitř
        } else {
            return null; // alespoň jeden bod je mimo
        }
    }

    private boolean isInside(Point3D p) {
        return p.getX() >= -p.getW() && p.getX() <= p.getW() &&
               p.getY() >= -p.getW() && p.getY() <= p.getW() &&
               p.getZ() >= 0 && p.getZ() <= p.getW();
    }
}
