package solid;

import transforms.Point3D;

public class Icosahedron extends Solid {

    public Icosahedron() {
        double phi = (1.0 + Math.sqrt(5.0)) / 2.0;
        // Normalizační faktor, aby těleso mělo podobnou velikost jako krychle (-0.5 až 0.5)
        double scale = 0.5 / Math.sqrt(1.0 + phi * phi);
        double a = 1.0 * scale;
        double b = phi * scale;

        // 12 vrcholů (3 kolmé obdélníky ve zlatém řezu)
        // Roviny YZ
        vb.add(new Point3D(0, -a,  b)); // 0
        vb.add(new Point3D(0,  a,  b)); // 1
        vb.add(new Point3D(0, -a, -b)); // 2
        vb.add(new Point3D(0,  a, -b)); // 3

        // Roviny XZ
        vb.add(new Point3D( b, 0,  a)); // 4
        vb.add(new Point3D(-b, 0,  a)); // 5
        vb.add(new Point3D( b, 0, -a)); // 6
        vb.add(new Point3D(-b, 0, -a)); // 7

        // Roviny XY
        vb.add(new Point3D( a,  b, 0)); // 8
        vb.add(new Point3D(-a,  b, 0)); // 9
        vb.add(new Point3D( a, -b, 0)); // 10
        vb.add(new Point3D(-a, -b, 0)); // 11

        // 30 hran
        // Spoje kolem horní části (+Z)
        ib.add(0); ib.add(1);
        ib.add(0); ib.add(4);
        ib.add(0); ib.add(5);
        ib.add(0); ib.add(10);
        ib.add(0); ib.add(11);

        ib.add(1); ib.add(4);
        ib.add(1); ib.add(5);
        ib.add(1); ib.add(8);
        ib.add(1); ib.add(9);

        // Spoje kolem spodní části (-Z)
        ib.add(2); ib.add(3);
        ib.add(2); ib.add(6);
        ib.add(2); ib.add(7);
        ib.add(2); ib.add(10);
        ib.add(2); ib.add(11);

        ib.add(3); ib.add(6);
        ib.add(3); ib.add(7);
        ib.add(3); ib.add(8);
        ib.add(3); ib.add(9);

        // Středový pás (propojení zbylých vrcholů)
        ib.add(4); ib.add(6);
        ib.add(4); ib.add(8);
        ib.add(4); ib.add(10);

        ib.add(5); ib.add(7);
        ib.add(5); ib.add(9);
        ib.add(5); ib.add(11);

        ib.add(6); ib.add(8);
        ib.add(6); ib.add(10);

        ib.add(7); ib.add(9);
        ib.add(7); ib.add(11);

        ib.add(8); ib.add(9);
        ib.add(10); ib.add(11);
    }
}