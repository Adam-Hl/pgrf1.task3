package view;

import controller.Controller3D;
import solid.Cube;
import solid.Icosahedron;
import solid.Torus;

import javax.swing.*;
import java.awt.*;

public class ToolBar extends JToolBar {
    private JLabel modeLabel = new JLabel();
    private Controller3D controller3D;
    JRadioButton bPerspective = new JRadioButton("Perspective");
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

    JPanel ProjectionPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
    JPanel TransformPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
    JPanel AxisPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
    JPanel AddPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));

    // tlačítka pro výběr nástrojů
    public ToolBar() {
        // nastavení skupin
        ProjectionPanel.setBorder(BorderFactory.createTitledBorder("Projection"));
        TransformPanel.setBorder(BorderFactory.createTitledBorder("Transform"));
        AxisPanel.setBorder(BorderFactory.createTitledBorder("Axis"));
        AddPanel.setBorder(BorderFactory.createTitledBorder("Add"));

        // Perspective / Orthographic
        perspectiveGroup.add(bPerspective);
        perspectiveGroup.add(bOrthographic);

        bPerspective.setSelected(true);
        bPerspective.addActionListener(e ->
                controller3D.setPerspectiveType(Controller3D.PerspectiveType.PERSPECTIVE));
        bOrthographic.addActionListener(e ->
                controller3D.setPerspectiveType(Controller3D.PerspectiveType.ORTHOGRAPHIC));

        ProjectionPanel.add(bPerspective);
        ProjectionPanel.add(bOrthographic);
        add(ProjectionPanel);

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

        TransformPanel.add(bTranslate);
        TransformPanel.add(bRotate);
        TransformPanel.add(bScale);
        add(TransformPanel);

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

        AxisPanel.add(bAxisX);
        AxisPanel.add(bAxisY);
        AxisPanel.add(bAxisZ);
        add(AxisPanel);

        // Add buttons
        JButton bAddCube = new JButton("Add Cube");
        bAddCube.addActionListener(e -> {
            controller3D.addSolid(new Cube());
        });
        AddPanel.add(bAddCube);

        JButton bAddIcosahedron = new JButton("Add Icosahedron");
        bAddIcosahedron.addActionListener(e -> {
            controller3D.addSolid(new Icosahedron());
        });
        AddPanel.add(bAddIcosahedron);

        JButton bAddTorus = new JButton("Add Torus");
        bAddTorus.addActionListener(e -> {
            controller3D.addSolid(new Torus());
        });
        AddPanel.add(bAddTorus);

        JButton bAddAxis = new JButton("Add Axis");
        bAddAxis.addActionListener(e -> {
            controller3D.addAxis();
        });
        AddPanel.add(bAddAxis);

        JButton bAddXYPlane = new JButton("Add XY Plane");
        bAddXYPlane.addActionListener(e -> {
            controller3D.addXYPlane();
        });
        AddPanel.add(bAddXYPlane);

        add(AddPanel);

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
