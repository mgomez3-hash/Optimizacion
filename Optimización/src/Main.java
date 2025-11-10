import javax.swing.SwingUtilities;

public class Main {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            MetodoGrafico app = new MetodoGrafico();
            app.setVisible(true);
        });
    }
}


