package view;

import javax.swing.*;
import java.awt.*;

public class Window extends JFrame {
    private final Panel panel;
    private final ToolBar toolBar = new ToolBar();

    public Window(int width, int height) {
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setTitle("PGRF1 2024/2025");
        setVisible(true);

        panel = new Panel(width, height);
        add(panel);

        add(toolBar, BorderLayout.NORTH);
        pack();

        panel.setFocusable(true);
        panel.grabFocus();
        setSize(width, height);
    }

    public Panel getPanel() {
        return panel;
    }

    public ToolBar getToolBar() {
        return toolBar;
    }
}
