import javax.swing.SwingUtilities;
import javax.swing.Timer;

public class Main {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            SplashScreen splash = new SplashScreen();
            Timer timer = new Timer(2500, e -> {
                splash.close();
                new TodoListApp().setVisible(true);
            });
            timer.setRepeats(false);
            timer.start();
        });
    }
}
