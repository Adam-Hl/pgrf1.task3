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

            // model space -> world space -> view space -> clip space
            pA = pA.mul(MVP);
            pB = pB.mul(MVP);;

            // ořezání
            Point3D[] clipped = clipLine(pA, pB);
            if (clipped == null) {
                continue;
            }
            pA = clipped[0];
            pB = clipped[1];

            // dehomogenizace
            Vec3D vA = pA.mul(1.0 / pA.getW()).ignoreW();
            Vec3D vB = pB.mul(1.0 / pB.getW()).ignoreW();

            // transformace do okna obrazovky
            // předělat na zvlášt metodu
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
        for (ClipPlane plane : ClipPlane.values()) {
            boolean aInside = isInside(pA, plane);
            boolean bInside = isInside(pB, plane);

            int state = (aInside ? 1 : 0) + (bInside ? 2 : 0);

            switch (state) {
                case 0: // oba body jsou venku -> celá úsečka je mimo
                    return null;
                case 1: // pA je uvnitř, pB je venku -> pB se posune na hranici
                    pB = intersect(pA, pB, plane);
                    break;
                case 2: // pA je venku, pB je uvnitř -> pA se posune na hranici
                    pA = intersect(pA, pB, plane);
                    break;
                case 3: // oba body jsou uvnitř -> nic se nemění
                    break;
            }
        }
        return new Point3D[]{pA, pB};
    }

    private boolean isInside(Point3D p, ClipPlane plane) {
        switch (plane) {
            case LEFT:   return p.getX() >= -p.getW();
            case RIGHT:  return p.getX() <= p.getW();
            case BOTTOM: return p.getY() >= -p.getW();
            case TOP:    return p.getY() <= p.getW();
            case NEAR:   return p.getZ() >= 0;
            case FAR:    return p.getZ() <= p.getW();
            default:     return false;
        }
    }

    private Point3D intersect(Point3D pA, Point3D pB, ClipPlane plane) {
        double t = 0;
        switch (plane) {
            case LEFT:
                t = (pA.getW() + pA.getX()) / ((pA.getW() + pA.getX()) - (pB.getW() + pB.getX()));
                break;
            case RIGHT:
                t = (pA.getW() - pA.getX()) / ((pA.getW() - pA.getX()) - (pB.getW() - pB.getX()));
                break;
            case BOTTOM:
                t = (pA.getW() + pA.getY()) / ((pA.getW() + pA.getY()) - (pB.getW() + pB.getY()));
                break;
            case TOP:
                t = (pA.getW() - pA.getY()) / ((pA.getW() - pA.getY()) - (pB.getW() - pB.getY()));
                break;
            case NEAR:
                t = pA.getZ() / (pA.getZ() - pB.getZ());
                break;
            case FAR:
                t = (pA.getW() - pA.getZ()) / ((pA.getW() - pA.getZ()) - (pB.getW() - pB.getZ()));
                break;
        }
        // lineární interpolace v homogenních souřadnicích: pA * (1 - t) + pB * t
        return pA.mul(1 - t).add(pB.mul(t));
    }
}
