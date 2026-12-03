import controller.Controller3D;
import view.Window;

public class Main {
    public static void main(String[] args) {
        Window window = new Window(1100, 700);
        Controller3D controller3D = new Controller3D(window.getPanel());
        window.getToolBar().setController3D(controller3D);
        controller3D.setToolBar(window.getToolBar());
    }
}