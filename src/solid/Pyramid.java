package solid;

import transforms.Point3D;

public class Pyramid extends Solid {

    public Pyramid() {
        // 4 vrcholy čtvercové podstavy (z = -0.5)
        vb.add(new Point3D(-0.5, -0.5, -0.5)); // 0
        vb.add(new Point3D(0.5, -0.5, -0.5));  // 1
        vb.add(new Point3D(0.5, 0.5, -0.5));   // 2
        vb.add(new Point3D(-0.5, 0.5, -0.5));  // 3

        // Hlavní vrchol jehlanu (z = 0.5)
        vb.add(new Point3D(0.0, 0.0, 0.5));    // 4

        // Hrany podstavy (4 hrany)
        ib.add(0); ib.add(1);
        ib.add(1); ib.add(2);
        ib.add(2); ib.add(3);
        ib.add(3); ib.add(0);

        // Boční hrany sbíhající se do vrcholu (4 hrany)
        ib.add(0); ib.add(4);
        ib.add(1); ib.add(4);
        ib.add(2); ib.add(4);
        ib.add(3); ib.add(4);
    }
}