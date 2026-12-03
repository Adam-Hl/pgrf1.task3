package view;

import controller.Controller3D;
import solid.Cube;

import javax.swing.*;

public class ToolBar extends JToolBar {
    private JLabel modeLabel = new JLabel();
    private Controller3D controller3D;
    JRadioButton bPerspective = new JRadioButton("Normal Perspective");
    JRadioButton bOrthographic = new JRadioButton("Orthographic");
    JRadioButton bTranslate = new JRadioButton("Translate - G");
    JRadioButton bRotate = new JRadioButton("Rotate - R");
    JRadioButton bScale = new JRadioButton("Scale - T");
    JRadioButton bAxisX = new JRadioButton("Axis X - X");
    JRadioButton bAxisY = new JRadioButton("Axis Y - Y");
    JRadioButton bAxisZ = new JRadioButton("Axis Z - Z");
    ButtonGroup perspectiveGroup = new ButtonGroup();
    ButtonGroup editGroup = new ButtonGroup();
    ButtonGroup axisGroup = new ButtonGroup();

    // tlačítka pro výběr nástrojů
    public ToolBar() {

        // Perspective / Orthographic
        perspectiveGroup.add(bPerspective);
        perspectiveGroup.add(bOrthographic);

        bPerspective.setSelected(true);
        bPerspective.addActionListener(e ->
                controller3D.setPerspectiveType(Controller3D.PerspectiveType.PERSPECTIVE));
        bOrthographic.addActionListener(e ->
                controller3D.setPerspectiveType(Controller3D.PerspectiveType.ORTHOGRAPHIC));

        add(bPerspective);
        add(bOrthographic);

        // Edit modes
        editGroup.add(bTranslate);
        editGroup.add(bRotate);
        editGroup.add(bScale);

        bTranslate.addActionListener(e ->
                controller3D.setEditMode(Controller3D.EditMode.TRANSLATE));
        bRotate.addActionListener(e ->
                controller3D.setEditMode(Controller3D.EditMode.ROTATE));
        bScale.addActionListener(e ->
                controller3D.setEditMode(Controller3D.EditMode.SCALE));

        add(bTranslate);
        add(bRotate);
        add(bScale);

        // Axis selection
        axisGroup.add(bAxisX);
        axisGroup.add(bAxisY);
        axisGroup.add(bAxisZ);

        bAxisX.addActionListener(e ->
                controller3D.setAxis(Controller3D.AvailableAxis.X_AXIS));
        bAxisY.addActionListener(e ->
                controller3D.setAxis(Controller3D.AvailableAxis.Y_AXIS));
        bAxisZ.addActionListener(e ->
                controller3D.setAxis(Controller3D.AvailableAxis.Z_AXIS));

        add(bAxisX);
        add(bAxisY);
        add(bAxisZ);

        // Add buttons
        JButton bAddCube = new JButton("Add Cube");
        bAddCube.addActionListener(e -> {
            controller3D.addSolid(new Cube());
        });
        add(bAddCube);

        JButton bAddAxis = new JButton("Add Axis");
        bAddAxis.addActionListener(e -> {
            controller3D.addAxis();
        });
        add(bAddAxis);

        JButton bAddXYPlane = new JButton("Add XY Plane");
        bAddXYPlane.addActionListener(e -> {
            controller3D.addXYPlane();
        });
        add(bAddXYPlane);

        // Del
        JButton bClear = new JButton("Clear");
        bClear.addActionListener(e -> {
            controller3D.clear();
        });
        add(bClear);

        // pružné roztažení mezi tlačítky a štítkem
        add(Box.createHorizontalGlue());
        add(modeLabel);

    }

    public JRadioButton getbTranslate() {
        return bTranslate;
    }

    public JRadioButton getbRotate() {
        return bRotate;
    }

    public JRadioButton getbScale() {
        return bScale;
    }

    public JRadioButton getbAxisX() {
        return bAxisX;
    }

    public JRadioButton getbAxisY() {
        return bAxisY;
    }

    public JRadioButton getbAxisZ() {
        return bAxisZ;
    }

    public void clearSelectionModes() {
        editGroup.clearSelection();
    }

    public void clearSelectionAxis() {
        axisGroup.clearSelection();
    }

    public void setController3D(Controller3D controller3D) {
        this.controller3D = controller3D;
    }
}
