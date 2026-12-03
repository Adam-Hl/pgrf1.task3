package solid;

import transforms.Point3D;

public class LargeAxisZ extends Solid {
    public LargeAxisZ(Point3D center) {
        vb.add(new Point3D(center.getX(), center.getY(), center.getZ() - 10));
        vb.add(new Point3D(center.getX(), center.getY(), center.getZ() + 10));

        ib.add(0);
        ib.add(1);

        color = 0xFF0000FF; // blue color
    }
}
