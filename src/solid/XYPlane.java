package solid;

public class XYPlane extends Solid{
    public XYPlane(double size, int numSquares) {
        // create a plane made of squares with defined size and number of squares
        for (int i = -numSquares; i < numSquares; i++) {
            for (int j = -numSquares; j < numSquares; j++) {
                // create square
                vb.add(new transforms.Point3D(i * size, j * size, 0));
                vb.add(new transforms.Point3D((i + 1) * size, j * size, 0));
                vb.add(new transforms.Point3D((i + 1) * size, (j + 1) * size, 0));
                vb.add(new transforms.Point3D(i * size, (j + 1) * size, 0));
                // create indices for square
                ib.add(vb.size() - 4);
                ib.add(vb.size() - 3);
                ib.add(vb.size() - 3);
                ib.add(vb.size() - 2);
                ib.add(vb.size() - 2);
                ib.add(vb.size() - 1);
                ib.add(vb.size() - 1);
                ib.add(vb.size() - 4);
            }
        }

        color = 0x404040; // dark gray
    }

}
