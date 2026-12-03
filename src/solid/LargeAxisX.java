package solid;

import transforms.Point3D;

public class LargeAxisX extends Solid {
    public LargeAxisX(Point3D center) {
        vb.add(new Point3D(center.getX() - 10, center.getY(), center.getZ()));
        vb.add(new Point3D(center.getX() + 10, center.getY(), center.getZ()));

        ib.add(0);
        ib.add(1);

        color = 0xFFFF0000; // red color
    }
}
