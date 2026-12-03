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
        // reverse zobrazovací pipeline: obrazovka -> NDC -> světový prostor
        // Převod souřadnic z obrazovky na NDC (Normalized Device Coordinates)
        double ndcX = (2.0 * x) / raster.getWidth() - 1.0;
        double ndcY = 1.0 - (2.0 * y) / raster.getHeight(); // invertováno, protože y roste dolů

        // Vytvoření bodu v NDC prostoru
        Point3D ndcPoint = new Point3D(ndcX, ndcY, 0, 1); // Z=0 pro rovinu projekce

        // Invertování projekční a pohledové matice
        Optional <transforms.Mat4> invProjection = projectionMatrix.inverse();
        Optional <transforms.Mat4> invView = camera.getViewMatrix().inverse();

        if (invProjection.isEmpty() || invView.isEmpty()) {
            // Pokud některá z matic nemá inverzi, nelze provést transformaci
            return null;
        }

        // Transformace bodu z NDC do světového prostoru
        Point3D worldPoint = ndcPoint.mul(invProjection.get()).mul(invView.get());

        // Normalizace homogenních souřadnic
        if (worldPoint.getW() != 0) {
            worldPoint = new Point3D(worldPoint.getX() / worldPoint.getW(),
                                     worldPoint.getY() / worldPoint.getW(),
                                     worldPoint.getZ() / worldPoint.getW(),
                                     1);
            return worldPoint;
        } else {
            // Pokud je w=0, nelze provést normalizaci
            return null;
        }
    }

    public Point2D get2DCoordinates(Point3D point3D, Mat4 projectionMatrix, Camera camera) {
        // klasická zobrazovací pipeline: světový prostor -> NDC -> obrazovka
        // Transformace bodu z světového prostoru do NDC
        Point3D ndcPoint = point3D.mul(camera.getViewMatrix()).mul(projectionMatrix);

        // Normalizace homogenních souřadnic
        if (ndcPoint.getW() != 0) {
            ndcPoint = new Point3D(ndcPoint.getX() / ndcPoint.getW(),
                                   ndcPoint.getY() / ndcPoint.getW(),
                                   ndcPoint.getZ() / ndcPoint.getW(),
                                   1);
        } else {
            return null; // Nelze normalizovat
        }

        // Převod z NDC na obrazovkové souřadnice
        int screenX = (int) ((ndcPoint.getX() + 1) * 0.5 * raster.getWidth());
        int screenY = (int) ((1 - (ndcPoint.getY() + 1) * 0.5) * raster.getHeight()); // invertováno

        return new Point2D(screenX, screenY);
    }
}
