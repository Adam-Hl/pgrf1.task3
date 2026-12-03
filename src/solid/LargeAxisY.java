package solid;

import transforms.Point3D;

public class LargeAxisY extends Solid {
    public LargeAxisY(Point3D center) {
        vb.add(new Point3D(center.getX(), center.getY() - 10, center.getZ()));
        vb.add(new Point3D(center.getX(), center.getY() + 10, center.getZ()));

        ib.add(0);
        ib.add(1);

        color = 0xFF00FF00; // green color
    }
}
