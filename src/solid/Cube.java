package solid;

import transforms.Point3D;

public class Cube extends Solid {

    public Cube() {
        // Spodní podstava (z = -0.5)
        vb.add(new Point3D(-0.5, -0.5, -0.5)); // 0
        vb.add(new Point3D(0.5, -0.5, -0.5));  // 1
        vb.add(new Point3D(0.5, 0.5, -0.5));   // 2
        vb.add(new Point3D(-0.5, 0.5, -0.5));  // 3

        // Horní podstava (z = 0.5)
        vb.add(new Point3D(-0.5, -0.5, 0.5));  // 4
        vb.add(new Point3D(0.5, -0.5, 0.5));   // 5
        vb.add(new Point3D(0.5, 0.5, 0.5));    // 6
        vb.add(new Point3D(-0.5, 0.5, 0.5));   // 7

        // Spodní podstava (4 hrany)
        ib.add(0); ib.add(1);
        ib.add(1); ib.add(2);
        ib.add(2); ib.add(3);
        ib.add(3); ib.add(0);

        // Horní podstava (4 hrany)
        ib.add(4); ib.add(5);
        ib.add(5); ib.add(6);
        ib.add(6); ib.add(7);
        ib.add(7); ib.add(4);

        // Svislé hrany spojující podstavy (4 hrany)
        ib.add(0); ib.add(4);
        ib.add(1); ib.add(5);
        ib.add(2); ib.add(6);
        ib.add(3); ib.add(7);
    }
}
