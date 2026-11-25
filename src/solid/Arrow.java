package solid;

import transforms.Point3D;

public class Arrow extends Solid {

    public Arrow() {
        vb.add(new Point3D(200, 200, 0));
        vb.add(new Point3D(300, 200, 0));
        vb.add(new Point3D(300, 250, 0));
        vb.add(new Point3D(350, 200, 0));
        vb.add(new Point3D(300, 150, 0));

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
