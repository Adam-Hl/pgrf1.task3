package scene;

import solid.Solid;

import java.util.ArrayList;

public class Scene {
    private ArrayList<Solid> axis = new ArrayList<>();
    private ArrayList<Solid> solids = new ArrayList<>();
    private ArrayList<Solid> largeAxis = new ArrayList<>();
    private ArrayList<Solid> nonSelectableSolids = new ArrayList<>();

    public Scene() {
    }

    public void addAxis() {
        // Add axis solids to the scene
        axis.add(new solid.AxisX());
        axis.add(new solid.AxisY());
        axis.add(new solid.AxisZ());
    }

    public void addSolid(Solid solid) {
        solids.add(solid);
    }

    public void addLargeAxis(Solid largeAxis) {
        this.largeAxis.add(largeAxis);
        if (this.largeAxis.size() > 1) {
            this.largeAxis.remove(0); // Keep only the last added large axis
        }
    }

    public void addNonSelectableSolid(Solid solid) {
        nonSelectableSolids.add(solid);
    }

    public ArrayList<Solid> getAxis() {
        return axis;
    }

    public ArrayList<Solid> getSolids() {
        return solids;
    }

    public void setAxis(ArrayList<Solid> axis) {
        this.axis = axis;
    }

    public void setSolids(ArrayList<Solid> solids) {
        this.solids = solids;
    }

    public ArrayList<Solid> getLargeAxis() {
        return largeAxis;
    }

    public void delLargeAxis() {
        this.largeAxis.clear();
    }

    public ArrayList<Solid> getNonSelectableSolids() {
        return nonSelectableSolids;
    }

    public void setNonSelectableSolids(ArrayList<Solid> nonSelectableSolids) {
        this.nonSelectableSolids = nonSelectableSolids;
    }
}
