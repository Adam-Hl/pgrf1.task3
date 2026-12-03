package controller;

import raster.Raster;
import rasterize.LineRasterizer;
import rasterize.LineRasterizerTrivial;
import renderer.Renderer;
import scene.Scene;
import scene.SceneRenderer;
import solid.*;
import transforms.*;
import utils.PointUtil;
import view.Panel;
import view.ToolBar;

import javax.swing.AbstractAction;
import javax.swing.JComponent;
import javax.swing.KeyStroke;
import java.awt.event.InputEvent;
import java.awt.event.KeyEvent;
import java.awt.event.MouseEvent;

public class Controller3D {
    private final Panel panel;
    private final Raster raster;
    private int color;
    private LineRasterizer lineRasterizer;
    private Renderer renderer;
    private Camera camera;
    private Mat4 projectionMatrix;
    private Scene scene;
    private SceneRenderer sceneRenderer;
    private FindClosest findClosest;
    private EditMode editMode;
    private PerspectiveType perspectiveType;
    private double orthographicHeight;
    private Solid selectedSolid;
    private PointUtil pointUtil; // utilita pro získání 3D souřadnic z 2D souřadnic myši
    private ToolBar toolBar;
    private AvailableAxis selectedAxis;
    MouseEvent mouseEvent; // propojení mouseMoved a setEditMode

    public enum PerspectiveType {
        PERSPECTIVE,
        ORTHOGRAPHIC
    }
    public enum EditMode {
        NONE,
        TRANSLATE,
        ROTATE,
        SCALE
    }
    public enum AvailableAxis {
        NONE,
        X_AXIS,
        Y_AXIS,
        Z_AXIS
    }

    public Controller3D(Panel panel) {
        this.panel = panel;
        color = 0x000000; // barva pro vykreslování tvarů
        int backgroundColor = 0x000000; // barva pozadí
        // raster
        this.lineRasterizer = new LineRasterizerTrivial(panel.getRaster(), color);
        this.raster = panel.getRaster();
        this.scene = new Scene();
        this.perspectiveType = PerspectiveType.PERSPECTIVE;
        this.orthographicHeight = 10; // výška projekčního boxu pro ortografickou projekci

        // nastavení pohledu kamery
        this.camera = new Camera()
                .withPosition(new Vec3D(0, 0, 0))
                // deleva je plus
                .withAzimuth(Math.PI * 1.25)
                // dolu je minus
                .withZenith(Math.PI * -0.125)
                .withRadius(3)
                .withFirstPerson(false);


        this.renderer = new Renderer(raster.getWidth(), raster.getHeight(), lineRasterizer, camera.getViewMatrix());

        // nastavení pohledu kamery 2
        renderer.setViewMatrix(camera.getViewMatrix());

        this.sceneRenderer = new SceneRenderer(panel, renderer, scene);
        // nastavení projekce
        setPerspectiveType(PerspectiveType.PERSPECTIVE);
        this.renderer.setProjectionMatrix(projectionMatrix);

        // init utils
        this.pointUtil = new PointUtil(raster);
        this.findClosest = new FindClosest(scene, 100);

        sceneRenderer.renderScene();

        initListeners();
    }

    private int oldX, oldY;
    private Point3D oldPoint;

    private void initListeners() {
        // 1. Uložení výchozí pozice při stisku tlačítka myši
        panel.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mousePressed(java.awt.event.MouseEvent e) {
                // BUTTON1 = levé, BUTTON2 = prostřední (kolečko), BUTTON3 = pravé
                if (e.getButton() == java.awt.event.MouseEvent.BUTTON2) {
                    oldX = e.getX();
                    oldY = e.getY();
                } else if (e.getButton() == java.awt.event.MouseEvent.BUTTON3) {
                    // výběr objektu při kliknutí pravým tlačítkem myši
                    if (selectedSolid != null) {
                        selectedSolid.setColor(0xFFFFFF); // reset barvy předchozího vybraného objektu
                    }
                    selectedSolid = findClosest.findClosestSolid(e.getX(), e.getY(), raster, projectionMatrix, camera);
                    if (selectedSolid != null) {
                        selectedSolid.setColor(0xFFFF00); // žlutá barva pro vybraný objekt
                        sceneRenderer.renderScene();
                    }
                } else if (e.getButton() == java.awt.event.MouseEvent.BUTTON1) {
                    setEditMode(EditMode.NONE);
                    setAxis(AvailableAxis.NONE);
                    scene.delLargeAxis();
                    sceneRenderer.renderScene();
                }
            }
        });

        // 2. Otáčení kamery kolem cílového bodu při tažení myší
        panel.addMouseMotionListener(new java.awt.event.MouseMotionAdapter() {
            @Override
            public void mouseDragged(java.awt.event.MouseEvent e) {
                // Kontrola, zda je držené levé tlačítko (pro pravé použij BUTTON3_DOWN_MASK, pro kolečko BUTTON2_DOWN_MASK)
                if ((e.getModifiersEx() & java.awt.event.InputEvent.BUTTON2_DOWN_MASK) != 0) {
                    int dx = e.getX() - oldX;
                    int dy = e.getY() - oldY;

                    oldX = e.getX();
                    oldY = e.getY();

                    // Přepočet posunu myši na radiány (snímek 41 a 45)
                    double dAzimuth = Math.PI * dx / panel.getWidth();
                    double dZenith = Math.PI * dy / panel.getHeight();

                    camera = camera
                            .addAzimuth(-dAzimuth) // znaménko minus, aby se scéna točila přirozeně za myší
                            .addZenith(-dZenith);

                    renderer.setViewMatrix(camera.getViewMatrix());
                    sceneRenderer.renderScene();


                }
            }
            @Override
            public void mouseMoved(MouseEvent e) {
                mouseEvent = e;
                //TODO: transformace kolem lokální osy objektu, nikoliv světové osy
                if (selectedSolid != null && editMode != null) {
                    if (!editMode.equals(EditMode.NONE)) {
                        // při pohybu myší s vybraným objektem a aktivním editovacím režimem (TRANSLATE, ROTATE, SCALE) provádíme transformace objektu
                        Point3D newPoint = pointUtil.get3DCoordinates(e.getX(), e.getY(), projectionMatrix, camera);
                        Point3D originalCenter = selectedSolid.getCenter();

                        double dx3d = newPoint.getX() - oldPoint.getX();
                        double dy3d = newPoint.getY() - oldPoint.getY();
                        double dz3d = newPoint.getZ() - oldPoint.getZ();

                        int dx = e.getX() - oldX;
                        int dy = e.getY() - oldY;
                        if (editMode.equals(EditMode.TRANSLATE) && selectedAxis != null) {
                            if (selectedSolid != null && !selectedAxis.equals(AvailableAxis.NONE)) {
                                if (selectedAxis == AvailableAxis.X_AXIS) {
                                    dy3d = 0;
                                    dz3d = 0;
                                } else if (selectedAxis == AvailableAxis.Y_AXIS) {
                                    dx3d = 0;
                                    dz3d = 0;
                                } else if (selectedAxis == AvailableAxis.Z_AXIS) {
                                    dx3d = 0;
                                    dy3d = 0;
                                }
                                if (perspectiveType == PerspectiveType.PERSPECTIVE) {
                                    dx3d *= 30;
                                    dy3d *= 30;
                                    dz3d *= 30;
                                } else if (perspectiveType == PerspectiveType.ORTHOGRAPHIC) {
                                    dx3d *= (orthographicHeight / raster.getHeight()) * 40;
                                    dy3d *= (orthographicHeight / raster.getHeight()) * 40;
                                    dz3d *= (orthographicHeight / raster.getHeight()) * 40;
                                }
                                selectedSolid.setModel(selectedSolid.getModel().mul(new Mat4Transl(dx3d, dy3d, dz3d))); // přidání translace k modelu solidu
                            }
                        } else if (editMode.equals(EditMode.ROTATE) && selectedAxis != null) {
                            if (selectedSolid != null && !selectedAxis.equals(AvailableAxis.NONE)) {
                                translateSelectedSolidToOrigin();
                                if (selectedAxis == AvailableAxis.X_AXIS) {
                                    selectedSolid.setModel(selectedSolid.getModel().mul(new Mat4RotX(Math.toRadians(-dx))));
                                } else if (selectedAxis == AvailableAxis.Y_AXIS) {
                                    selectedSolid.setModel(selectedSolid.getModel().mul(new Mat4RotY(Math.toRadians(-dx))));
                                } else if (selectedAxis == AvailableAxis.Z_AXIS) {
                                    selectedSolid.setModel(selectedSolid.getModel().mul(new Mat4RotZ(Math.toRadians(dx))));
                                }
                                translateSelectedSolidBack(originalCenter); // vrácení solidu zpět na původní pozici
                            }
                        } else if (editMode.equals(EditMode.SCALE)) {
                            if (selectedSolid != null) {
                                double scaleFactor = 1 + (dx * 0.01);
                                translateSelectedSolidToOrigin();
                                if (selectedAxis == AvailableAxis.X_AXIS) {
                                    selectedSolid.setModel(selectedSolid.getModel().mul(new Mat4Scale(scaleFactor, 1, 1)));
                                } else if (selectedAxis == AvailableAxis.Y_AXIS) {
                                    selectedSolid.setModel(selectedSolid.getModel().mul(new Mat4Scale(1, scaleFactor, 1)));
                                } else if (selectedAxis == AvailableAxis.Z_AXIS) {
                                    selectedSolid.setModel(selectedSolid.getModel().mul(new Mat4Scale(1, 1, scaleFactor)));
                                } else {
                                    selectedSolid.setModel(selectedSolid.getModel().mul(new Mat4Scale(scaleFactor, scaleFactor, scaleFactor)));
                                }
                                translateSelectedSolidBack(originalCenter);
                            }
                        }
                        // aktualizace starého bodu pro další pohyb
                        oldPoint = pointUtil.get3DCoordinates(e.getX(), e.getY(), projectionMatrix, camera);
                        oldX = e.getX();
                        oldY = e.getY();
                        sceneRenderer.renderScene();
                    }
                }
            }
        });

        // 3. Přibližování a oddalování kolečkem myši (zoom = změna radiusu)
        panel.addMouseWheelListener(e -> {
            if (perspectiveType == PerspectiveType.ORTHOGRAPHIC) {
                // U ortografické projekce měníme velikost projekčního boxu
                //TODO: nedochází ke změně čehosi u ORTO a blbě se to ořezává
                double scaleFactor = 1 + e.getPreciseWheelRotation() * 0.1;
                orthographicHeight = orthographicHeight * scaleFactor;
                if (orthographicHeight < 0.1) {
                    orthographicHeight = 0.1; // minimální výška projekčního boxu
                }
                this.projectionMatrix = new Mat4OrthoRH(orthographicHeight * raster.getWidth() / raster.getHeight(), orthographicHeight, 0.1, 100.0);
                renderer.setProjectionMatrix(projectionMatrix);
                sceneRenderer.renderScene();
            } else {
                // U perspektivní projekce měníme radius kamery
                double newRadius = camera.getRadius() + e.getPreciseWheelRotation() * 0.5;
                // Ošetření, aby radius neklesl na 0 nebo do záporu
                if (newRadius < 0.5) {
                    newRadius = 0.5;
                }
                camera = camera.withRadius(newRadius);
                renderer.setViewMatrix(camera.getViewMatrix());
                sceneRenderer.renderScene();
            }
        });

        // Key bindings remain active when focus is on a toolbar button.
        bindKey(KeyEvent.VK_W, "camera-forward", () -> updateCamera(camera.forward(0.1)));
        bindKey(KeyEvent.VK_S, "camera-backward", () -> updateCamera(camera.backward(0.1)));
        bindKey(KeyEvent.VK_A, "camera-left", () -> updateCamera(camera.left(0.1)));
        bindKey(KeyEvent.VK_D, "camera-right", () -> updateCamera(camera.right(0.1)));
        bindKey(KeyEvent.VK_SHIFT, InputEvent.SHIFT_DOWN_MASK,
                "camera-up", () -> updateCamera(camera.up(0.1)));
        bindKey(KeyEvent.VK_CONTROL, InputEvent.CTRL_DOWN_MASK,
                "camera-down", () -> updateCamera(camera.down(0.1)));
        bindKey(KeyEvent.VK_Q, "camera-azimuth-left",
                () -> updateCamera(camera.addAzimuth(Math.toRadians(5))));
        bindKey(KeyEvent.VK_E, "camera-azimuth-right",
                () -> updateCamera(camera.addAzimuth(Math.toRadians(-5))));
        bindKey(KeyEvent.VK_G, "edit-translate", () -> setEditMode(EditMode.TRANSLATE));
        bindKey(KeyEvent.VK_R, "edit-rotate", () -> setEditMode(EditMode.ROTATE));
        bindKey(KeyEvent.VK_T, "edit-scale", () -> setEditMode(EditMode.SCALE));
        bindKey(KeyEvent.VK_X, "axis-x", () -> setAxis(AvailableAxis.X_AXIS));
        bindKey(KeyEvent.VK_Y, "axis-y", () -> setAxis(AvailableAxis.Y_AXIS));
        bindKey(KeyEvent.VK_Z, "axis-z", () -> setAxis(AvailableAxis.Z_AXIS));
        bindKey(KeyEvent.VK_ESCAPE, "clear-selection", () -> {
            if (selectedSolid != null) {
                selectedSolid.setColor(0xFFFFFF);
                selectedSolid = null;
            }
            scene.delLargeAxis();
            setEditMode(EditMode.NONE);
            setAxis(AvailableAxis.NONE);
            sceneRenderer.renderScene();
        });
    }

    // Metoda pro bindování klávesy s akcí
    private void bindKey(int keyCode, String actionName, Runnable action) {
        bindKey(keyCode, 0, actionName, action);
    }
    // Metoda pro bindování klávesy s akcí s modifikátorem (např. Shift, Ctrl)
    private void bindKey(int keyCode, int modifiers, String actionName, Runnable action) {
        JComponent shortcutHost = panel.getRootPane();
        shortcutHost.getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW)
                .put(KeyStroke.getKeyStroke(keyCode, modifiers), actionName);
        shortcutHost.getActionMap().put(actionName, new AbstractAction() {
            @Override
            public void actionPerformed(java.awt.event.ActionEvent e) {
                action.run();
            }
        });
    }

    private void updateCamera(Camera updatedCamera) {
        camera = updatedCamera;
        renderer.setViewMatrix(camera.getViewMatrix());
        sceneRenderer.renderScene();
    }

    public void setPerspectiveType(PerspectiveType type) {
        if (type == PerspectiveType.PERSPECTIVE) {
            perspectiveType = PerspectiveType.PERSPECTIVE;
            this.projectionMatrix = new Mat4PerspRH(Math.toRadians(90), raster.getHeight() / (double) raster.getWidth(), 0.1, 100.0);
        } else if (type == PerspectiveType.ORTHOGRAPHIC) {
            perspectiveType = PerspectiveType.ORTHOGRAPHIC;
            this.projectionMatrix = new Mat4OrthoRH(
                    orthographicHeight * raster.getWidth() / raster.getHeight(),
                    orthographicHeight,
                    0.1,
                    100.0);
        }
        renderer.setProjectionMatrix(projectionMatrix);
        sceneRenderer.renderScene();
    }

    public void setEditMode(EditMode mode) {
        this.editMode = mode;
        if (mouseEvent != null) {
            oldPoint = pointUtil.get3DCoordinates(mouseEvent.getX(), mouseEvent.getY(), projectionMatrix, camera);
            oldX = mouseEvent.getX();
            oldY = mouseEvent.getY();
        }
        if (mode == EditMode.TRANSLATE) {
            toolBar.getbTranslate().setSelected(true);
        } else if (mode == EditMode.ROTATE) {
            toolBar.getbRotate().setSelected(true);
        } else if (mode == EditMode.SCALE) {
            toolBar.getbScale().setSelected(true);
        } else if (mode == EditMode.NONE) {
            toolBar.clearSelectionModes();
        }
    }

    public void setAxis(AvailableAxis axis) {
        this.selectedAxis = axis;
        if (axis == AvailableAxis.X_AXIS) {
            toolBar.getbAxisX().setSelected(true);
            scene.addLargeAxis(new solid.LargeAxisX(selectedSolid.getCenter()));
        } else if (axis == AvailableAxis.Y_AXIS) {
            toolBar.getbAxisY().setSelected(true);
            scene.addLargeAxis(new solid.LargeAxisY(selectedSolid.getCenter()));
        } else if (axis == AvailableAxis.Z_AXIS) {
            toolBar.getbAxisZ().setSelected(true);
            scene.addLargeAxis(new solid.LargeAxisZ(selectedSolid.getCenter()));
        } else if (axis == AvailableAxis.NONE) {
            toolBar.clearSelectionAxis();
            scene.delLargeAxis();
        }
        sceneRenderer.renderScene();
    }

    public void clear() {
        sceneRenderer.clearScene();
    }

    public void setToolBar(ToolBar toolBar) {
        this.toolBar = toolBar;
    }

    private void translateSelectedSolidToOrigin() {
        if (selectedSolid != null) {
            Point3D center = selectedSolid.getCenter();
            selectedSolid.setModel(selectedSolid.getModel().mul(new Mat4Transl(-center.getX(), -center.getY(), -center.getZ())));
        }
    }
    private void translateSelectedSolidBack(Point3D originalCenter) {
        if (selectedSolid != null) {
            selectedSolid.setModel(selectedSolid.getModel().mul(new Mat4Transl(originalCenter.getX(), originalCenter.getY(), originalCenter.getZ())));
        }
    }

    private void rotateSelectedSolidToDefaultOrientation() {
        if (selectedSolid != null) {
            selectedSolid.setModel(new Mat4Identity());
        }
    }

    private void rotateSelectedSolidBack(Mat4 originalModel) {
        if (selectedSolid != null) {
            selectedSolid.setModel(originalModel);
        }
    }

    public void addSolid(Solid solid) {
        scene.addSolid(solid);
        sceneRenderer.renderScene();
    }

    public void addAxis() {
        scene.addAxis();
        sceneRenderer.renderScene();
    }

    public void addXYPlane() {
        scene.addNonSelectableSolid(new XYPlane(0.5, 10));
        sceneRenderer.renderScene();
    }
}
