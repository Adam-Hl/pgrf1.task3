package solid;

import transforms.Point3D;

public class Curve extends Solid{

    public Curve() {
        // není kubikum
        int n = 100;
        int periods = 4;
        double amplitude = 0.5;

        for (int i = 0; i <= n; i++) {
            double t = i / (double) n;

            double x = t;
            double y = t; //hloubka
            double z = amplitude * Math.sin(periods * 2 * Math.PI * t);

            vb.add(new Point3D(x, y, z));
        }

        for (int i = 0; i < vb.size() - 1; i++) {
            ib.add(i);
            ib.add(i + 1);
        }
    }
}
