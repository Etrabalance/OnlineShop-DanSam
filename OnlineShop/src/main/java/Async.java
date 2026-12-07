import java.awt.Component;
import java.awt.Container;
import java.awt.Cursor;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Callable;
import java.util.function.Consumer;
import javax.swing.AbstractButton;
import javax.swing.JFrame;
import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;

public final class Async {
    private Async() { }

    // Thread выполняет SQL, invokeLater обновляет Swing в потоке интерфейса.
    public static <T> void run(JFrame window, Callable<T> task, Consumer<T> onSuccess) {
        List<AbstractButton> enabled = new ArrayList<>();
        collectButtons(window.getContentPane(), enabled);
        for (AbstractButton button : enabled) button.setEnabled(false);
        window.setCursor(Cursor.getPredefinedCursor(Cursor.WAIT_CURSOR));
        Thread thread = new Thread(() -> {
            T result = null;
            Exception failure = null;
            try { result = task.call(); }
            catch (Exception e) { failure = e; }
            T value = result;
            Exception error = failure;
            SwingUtilities.invokeLater(() -> {
                for (AbstractButton button : enabled) button.setEnabled(true);
                window.setCursor(Cursor.getDefaultCursor());
                if (!window.isDisplayable()) return;
                if (error == null) {
                    try { onSuccess.accept(value); }
                    catch (RuntimeException e) { showError(window, e); }
                } else showError(window, error);
            });
        }, "shop-background");
        // Не daemon: закрытие окна не обрывает уже начатое сохранение.
        thread.start();
    }

    private static void collectButtons(Container parent, List<AbstractButton> buttons) {
        for (Component component : parent.getComponents()) {
            if (component instanceof AbstractButton button && button.isEnabled()) buttons.add(button);
            if (component instanceof Container child) collectButtons(child, buttons);
        }
    }

    public static void showError(Component parent, Exception error) {
        error.printStackTrace();
        String message = error instanceof CustomException ? error.getMessage() : "Ошибка: " + error.getMessage();
        JOptionPane.showMessageDialog(parent, message, "Ошибка", JOptionPane.ERROR_MESSAGE);
    }
}
