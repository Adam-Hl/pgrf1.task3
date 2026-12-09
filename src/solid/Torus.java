package solid;

import transforms.Point3D;

public class Torus extends Solid {

    // Výchozí konstruktor s rozumným rozlišením
    public Torus() {
        this(0.35, 0.15, 24, 16);
    }

    /**
     * @param majorRadius Hlavní poloměr (od středu toru do středu trubice)
     * @param minorRadius Vedlejší poloměr (tloušťka trubice)
     * @param majorSteps  Počet segmentů hlavního kruhu
     * @param minorSteps  Počet segmentů průřezu trubice
     */
    public Torus(double majorRadius, double minorRadius, int majorSteps, int minorSteps) {
        // 1. Generování vrcholů
        for (int i = 0; i < majorSteps; i++) {
            double u = (2.0 * Math.PI * i) / majorSteps;
            double cosU = Math.cos(u);
            double sinU = Math.sin(u);

            for (int j = 0; j < minorSteps; j++) {
                double v = (2.0 * Math.PI * j) / minorSteps;
                double cosV = Math.cos(v);
                double sinV = Math.sin(v);

                double x = (majorRadius + minorRadius * cosV) * cosU;
                double y = (majorRadius + minorRadius * cosV) * sinU;
                double z = minorRadius * sinV;

                vb.add(new Point3D(x, y, z));
            }
        }

        // 2. Generování hran (mřížky)
        for (int i = 0; i < majorSteps; i++) {
            int nextI = (i + 1) % majorSteps; // % zajistí uzavření kruhu na konci

            for (int j = 0; j < minorSteps; j++) {
                int nextJ = (j + 1) % minorSteps;

                int current = i * minorSteps + j;
                int nextAlongMajor = nextI * minorSteps + j;
                int nextAlongMinor = i * minorSteps + nextJ;

                // Hrana podél hlavního obvodu (rovnoběžka)
                ib.add(current);
                ib.add(nextAlongMajor);

                // Hrana kolem průřezu trubice (poledník)
                ib.add(current);
                ib.add(nextAlongMinor);
            }
        }
    }
}