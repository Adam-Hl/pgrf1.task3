package solid;

import transforms.Point3D;

public class Arrow extends Solid {

    public Arrow() {
        vb.add(new Point3D(0, 0, 0));
        vb.add(new Point3D(0.8, 0, 0));
        vb.add(new Point3D(0.8, -0.25, 0));
        vb.add(new Point3D(1.0, 0, 0));
        vb.add(new Point3D(0.8, 0.25, 0));

        ib.add(0);
        ib.add(1);

        ib.add(4);
        ib.add(2);

        ib.add(2);
        ib.add(3);

        ib.add(4);
        ib.add(3);
    }
}
