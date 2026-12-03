package scene;

import renderer.Renderer;
import solid.Solid;
import view.Panel;

import java.util.ArrayList;

public class SceneRenderer {
    private Panel panel;
    private Renderer renderer;
    private Scene scene;

    public SceneRenderer(Panel panel, Renderer renderer, Scene scene) {
        this.panel = panel;
        this.renderer = renderer;
        this.scene = scene;
    }

    public void renderScene() {
        // Clear the raster before rendering
        panel.getRaster().clear();

        // Render axis
        for (Solid axis : scene.getAxis()) {
            renderer.render(axis);
        }

        // Render large axis if present
        if (!scene.getLargeAxis().isEmpty()) {
            for (Solid largeAxis : scene.getLargeAxis()) {
                renderer.render(largeAxis);
            }
        }

        // Render non-selectable solids
        for (Solid nonSelectableSolid : scene.getNonSelectableSolids()) {
            renderer.render(nonSelectableSolid);
        }

        // Render solids
        for (var solid : scene.getSolids()) {
            renderer.render(solid);
        }

        // Repaint the panel to display the updated raster
        panel.repaint();
    }

    public void clearScene() {
        for (Solid solid : scene.getSolids()) {
            System.out.println("Removing solid: " + solid.getClass().getSimpleName() + " with center: " + solid.getCenter());
        }
        scene.setAxis(new ArrayList<>());
        scene.setSolids(new ArrayList<>());
        scene.setNonSelectableSolids(new ArrayList<>());
        panel.getRaster().clear();
        panel.repaint();
    }
}
