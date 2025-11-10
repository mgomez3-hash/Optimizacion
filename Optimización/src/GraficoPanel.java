import javax.swing.*;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;

public class GraficoPanel extends JPanel {

    double[] funcionObjetivo;
    List<double[]> restricciones = new ArrayList<>();
    double zOptimo = 0;

    public void setDatos(double[] funcionObjetivo, List<double[]> restricciones, double zOptimo) {
        this.funcionObjetivo = funcionObjetivo;
        this.restricciones = restricciones;
        this.zOptimo = zOptimo;
        repaint();
    }

    public void limpiar() {
        funcionObjetivo = null;
        restricciones.clear();
        zOptimo = 0;
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        if (getWidth() == 0 || getHeight() == 0) return;

        Graphics2D g2 = (Graphics2D) g;
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        int width = getWidth();
        int height = getHeight();
        int margen = 50;

        double xMax = 10, yMax = 10;
        for (double[] r : restricciones) {
            if (r[0] != 0) xMax = Math.max(xMax, r[2] / r[0]);
            if (r[1] != 0) yMax = Math.max(yMax, r[2] / r[1]);
        }
        if (funcionObjetivo != null && zOptimo != 0) {
            xMax = Math.max(xMax, zOptimo / funcionObjetivo[0]);
            yMax = Math.max(yMax, zOptimo / funcionObjetivo[1]);
        }

        // Dibujar ejes
        g2.setColor(Color.BLACK);
        g2.drawLine(margen, height - margen, width - margen, height - margen); // X1
        g2.drawLine(margen, height - margen, margen, margen); // X2

        int numGrad = 10;
        for (int i = 0; i <= numGrad; i++) {
            int x = margen + i * (width - 2 * margen) / numGrad;
            int y = height - margen - i * (height - 2 * margen) / numGrad;

            g2.drawLine(x, height - margen - 5, x, height - margen + 5);
            g2.drawLine(margen - 5, y, margen + 5, y);

            g2.drawString(String.format("%.1f", i * xMax / numGrad), x - 10, height - margen + 20);
            g2.drawString(String.format("%.1f", i * yMax / numGrad), margen - 35, y + 5);
        }

        g2.drawString("X1", width - margen + 10, height - margen + 10);
        g2.drawString("X2", margen - 20, margen - 10);

        // Dibujar restricciones
        g2.setColor(Color.RED);
        for (double[] r : restricciones) {
            double a = r[0], b = r[1], c = r[2];
            int x1 = margen, x2 = width - margen;
            double y1, y2;

            if (b != 0) {
                y1 = (c - a * 0) / b;
                y2 = (c - a * xMax) / b;
                y1 = height - margen - (int) (y1 * (height - 2 * margen) / yMax);
                y2 = height - margen - (int) (y2 * (height - 2 * margen) / yMax);
            } else {
                x1 = margen + (int) (c * (width - 2 * margen) / xMax);
                x2 = x1;
                y1 = height - margen;
                y2 = margen;
            }

            g2.drawLine(x1, (int) y1, x2, (int) y2);
        }

        // Dibujar función objetivo si zOptimo > 0
        if (funcionObjetivo != null && zOptimo > 0) {
            g2.setColor(Color.BLUE);
            double yInt = zOptimo / funcionObjetivo[1];
            double xInt = zOptimo / funcionObjetivo[0];

            if (yInt > yMax) yInt = yMax;
            if (xInt > xMax) xInt = xMax;

            int px1 = margen;
            int py1 = height - margen - (int) (yInt * (height - 2 * margen) / yMax);
            int px2 = margen + (int) (xInt * (width - 2 * margen) / xMax);
            int py2 = height - margen;

            g2.drawLine(px1, py1, px2, py2);
        }
    }

    // ----- Optimización -----
    public List<double[]> obtenerVerticesFactibles() {
        List<double[]> vertices = new ArrayList<>();

        // Intersecciones entre pares de restricciones
        for (int i = 0; i < restricciones.size(); i++) {
            double[] r1 = restricciones.get(i);
            for (int j = i + 1; j < restricciones.size(); j++) {
                double[] r2 = restricciones.get(j);
                double det = r1[0] * r2[1] - r2[0] * r1[1];
                if (Math.abs(det) > 1e-6) { // no paralelas
                    double x = (r1[2] * r2[1] - r2[2] * r1[1]) / det;
                    double y = (r1[0] * r2[2] - r2[0] * r1[2]) / det;

                    boolean factible = true;
                    for (double[] r : restricciones) {
                        if (r[0] * x + r[1] * y - r[2] > 1e-6) {
                            factible = false;
                            break;
                        }
                    }
                    if (factible) vertices.add(new double[]{x, y});
                }
            }
        }

        // Intersecciones con ejes X1=0, X2=0
        for (double[] r : restricciones) {
            if (r[0] != 0) { // x2=0
                double x = r[2] / r[0];
                double y = 0;
                boolean factible = true;
                for (double[] rr : restricciones) {
                    if (rr[0] * x + rr[1] * y - rr[2] > 1e-6) {
                        factible = false;
                        break;
                    }
                }
                if (factible) vertices.add(new double[]{x, y});
            }
            if (r[1] != 0) { // x1=0
                double x = 0;
                double y = r[2] / r[1];
                boolean factible = true;
                for (double[] rr : restricciones) {
                    if (rr[0] * x + rr[1] * y - rr[2] > 1e-6) {
                        factible = false;
                        break;
                    }
                }
                if (factible) vertices.add(new double[]{x, y});
            }
        }

        return vertices;
    }

    public double[] obtenerPuntoOptimo(double fx1, double fx2) {
        List<double[]> vertices = obtenerVerticesFactibles();
        double maxZ = Double.NEGATIVE_INFINITY;
        double[] optimo = null;

        for (double[] v : vertices) {
            double z = fx1 * v[0] + fx2 * v[1];
            if (z > maxZ) {
                maxZ = z;
                optimo = new double[]{v[0], v[1], z};
            }
        }
        return optimo;
    }
}






