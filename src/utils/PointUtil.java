package utils;

import raster.Raster;
import transforms.Camera;
import transforms.Mat4;
import transforms.Point2D;
import transforms.Point3D;

import java.util.Optional;

public class PointUtil {
    private Raster raster;

    public PointUtil(Raster raster) {
        this.raster = raster;
    }

    public Point3D get3DCoordinates(int x, int y, Mat4 projectionMatrix, Camera camera) {
        // reverse zobrazovací pipeline: okno -> NDC -> world space
        // Převod souřadnic z okna do NDC
        double ndcX = (2.0 * x) / raster.getWidth() - 1.0;
        double ndcY = 1.0 - (2.0 * y) / raster.getHeight(); // invertováno, protože y roste dolů

        // Vytvoření bodu v NDC prostoru
        Point3D ndcPoint = new Point3D(ndcX, ndcY, 0, 1); // z=0 pro rovinu projekce

        // Invertování projekční a pohledové matice
        Optional <transforms.Mat4> invProjection = projectionMatrix.inverse();
        Optional <transforms.Mat4> invView = camera.getViewMatrix().inverse();

        if (invProjection.isEmpty() || invView.isEmpty()) {
            // Pokud některá z matic nemá inverzi, nelze provést transformaci
            return null;
        }

        // Dehomogenizace před transformací do world space
        if (ndcPoint.getW() == 0) {
            return null;
        }
        Point3D normNdcPoint = new Point3D(
                ndcPoint.getX() / ndcPoint.getW(),
                ndcPoint.getY() / ndcPoint.getW(),
                ndcPoint.getZ() / ndcPoint.getW(),
                1
        );

        // Inverzní projekce: NDC -> view space
        Point3D viewPoint = normNdcPoint.mul(invProjection.get());

        // Inverzní pohledová transformace: view space -> world space
        return viewPoint.mul(invView.get());
    }

    public Point2D get2DCoordinates(Point3D point3D, Mat4 projectionMatrix, Camera camera) {
        // klasická zobrazovací pipeline: world space -> NDC -> okno
        // Transformace bodu z world space do NDC
        Point3D ndcPoint = point3D.mul(camera.getViewMatrix()).mul(projectionMatrix);
        Point3D normNdcPoint = null;

        // dehomogenizace
        if (ndcPoint.getW() != 0) {
            normNdcPoint = new Point3D(ndcPoint.getX() / ndcPoint.getW(),
                                   ndcPoint.getY() / ndcPoint.getW(),
                                   ndcPoint.getZ() / ndcPoint.getW(),
                                   1);
        } else {
            return null;
        }

        // Převod z NDC do okna
        int screenX = (int) ((normNdcPoint.getX() + 1) * 0.5 * raster.getWidth());
        int screenY = (int) ((1 - (normNdcPoint.getY() + 1) * 0.5) * raster.getHeight()); // invertováno

        return new Point2D(screenX, screenY);
    }
}
