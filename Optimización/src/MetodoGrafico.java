import javax.swing.*;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;

public class MetodoGrafico extends JFrame {

    private JPanel restriccionesPanel;
    private List<JPanel> restriccionesList = new ArrayList<>();
    private GraficoPanel graficoPanel = new GraficoPanel();
    private GraficoPanel graficoOptimizado = new GraficoPanel();
    private JTextField fx1Field = new JTextField(5);
    private JTextField fx2Field = new JTextField(5);
    private JTable tablaVertices = new JTable();

    public MetodoGrafico() {
        setTitle("Calculadora Método Gráfico");
        setSize(1100, 700);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout());

        // Panel superior: Función objetivo
        JPanel topPanel = new JPanel();
        topPanel.add(new JLabel("Función Objetivo: Z = "));
        topPanel.add(fx1Field);
        topPanel.add(new JLabel("X1 + "));
        topPanel.add(fx2Field);
        topPanel.add(new JLabel("X2"));
        add(topPanel, BorderLayout.NORTH);

        // Panel de restricciones al lado izquierdo
        JPanel panelRestriccionesContenedor = new JPanel();
        panelRestriccionesContenedor.setLayout(new BoxLayout(panelRestriccionesContenedor, BoxLayout.Y_AXIS));
        panelRestriccionesContenedor.setPreferredSize(new Dimension(250, 600));

        restriccionesPanel = new JPanel();
        restriccionesPanel.setLayout(new BoxLayout(restriccionesPanel, BoxLayout.Y_AXIS));
        panelRestriccionesContenedor.add(restriccionesPanel);

        // Scroll para las restricciones
        JScrollPane scrollRestricciones = new JScrollPane(panelRestriccionesContenedor);
        scrollRestricciones.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);

        // Panel central con gráficos y tabla
        JPanel panelCentral = new JPanel(new GridLayout(2, 2, 5, 5));
        graficoPanel.setBorder(BorderFactory.createTitledBorder("Gráfica Principal"));
        graficoOptimizado.setBorder(BorderFactory.createTitledBorder("Función Optimizada"));

        panelCentral.add(graficoPanel);
        panelCentral.add(graficoOptimizado);

        JScrollPane scrollTabla = new JScrollPane(tablaVertices);
        scrollTabla.setBorder(BorderFactory.createTitledBorder("Vértices y Z"));
        panelCentral.add(scrollTabla);
        panelCentral.add(new JPanel()); // panel vacío

        // Usar JSplitPane para separar restricciones y panel central
        JSplitPane splitPane = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, scrollRestricciones, panelCentral);
        splitPane.setDividerLocation(250);
        splitPane.setResizeWeight(0);
        add(splitPane, BorderLayout.CENTER);

        // Panel inferior con botones
        JPanel bottomPanel = new JPanel();
        JButton graficarBtn = new JButton("Graficar");
        JButton limpiarBtn = new JButton("Limpiar");
        JButton optimizarBtn = new JButton("Optimizar");
        JButton agregarBtn = new JButton("Agregar Restricción");
        JButton quitarBtn = new JButton("Quitar Restricción");
        bottomPanel.add(agregarBtn);
        bottomPanel.add(quitarBtn);
        bottomPanel.add(graficarBtn);
        bottomPanel.add(limpiarBtn);
        bottomPanel.add(optimizarBtn);
        add(bottomPanel, BorderLayout.SOUTH);

        // Acciones
        agregarBtn.addActionListener(e -> agregarRestriccion());
        quitarBtn.addActionListener(e -> quitarRestriccion());
        graficarBtn.addActionListener(e -> graficar());
        limpiarBtn.addActionListener(e -> {
            graficoPanel.limpiar();
            graficoOptimizado.limpiar();
        });
        optimizarBtn.addActionListener(e -> optimizar());
    }

    private void agregarRestriccion() {
        JPanel rPanel = new JPanel();
        rPanel.add(new JLabel("X1:"));
        rPanel.add(new JTextField(3));
        rPanel.add(new JLabel("X2:"));
        rPanel.add(new JTextField(3));
        String[] operadores = {"<=", ">=", "="};
        rPanel.add(new JComboBox<>(operadores));
        rPanel.add(new JLabel("Límite:"));
        rPanel.add(new JTextField(3));

        restriccionesList.add(rPanel);
        restriccionesPanel.add(rPanel);
        restriccionesPanel.revalidate();
        restriccionesPanel.repaint();
    }

    private void quitarRestriccion() {
        if (!restriccionesList.isEmpty()) {
            JPanel last = restriccionesList.remove(restriccionesList.size() - 1);
            restriccionesPanel.remove(last);
            restriccionesPanel.revalidate();
            restriccionesPanel.repaint();
        }
    }

    private void graficar() {
        try {
            double fx1 = Double.parseDouble(fx1Field.getText());
            double fx2 = Double.parseDouble(fx2Field.getText());

            List<double[]> restriccionesValores = new ArrayList<>();
            for (JPanel rPanel : restriccionesList) {
                JTextField tfX1 = (JTextField) rPanel.getComponent(1);
                JTextField tfX2 = (JTextField) rPanel.getComponent(3);
                JTextField tfLimite = (JTextField) rPanel.getComponent(6);

                double rx1 = Double.parseDouble(tfX1.getText());
                double rx2 = Double.parseDouble(tfX2.getText());
                double limite = Double.parseDouble(tfLimite.getText());

                restriccionesValores.add(new double[]{rx1, rx2, limite});
            }

            graficoPanel.setDatos(new double[]{fx1, fx2}, restriccionesValores, 0);

        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Error: ingrese todos los valores numéricos correctamente.");
        }
    }

    private void optimizar() {
        try {
            double fx1 = Double.parseDouble(fx1Field.getText());
            double fx2 = Double.parseDouble(fx2Field.getText());

            // Leer restricciones
            List<double[]> restriccionesValores = new ArrayList<>();
            for (JPanel rPanel : restriccionesList) {
                double a = Double.parseDouble(((JTextField) rPanel.getComponent(1)).getText());
                double b = Double.parseDouble(((JTextField) rPanel.getComponent(3)).getText());
                double c = Double.parseDouble(((JTextField) rPanel.getComponent(6)).getText());
                restriccionesValores.add(new double[]{a, b, c});
            }

            // Configurar el panel para dibujar
            graficoPanel.setDatos(new double[]{fx1, fx2}, restriccionesValores, 0);

            // Obtener vértices de intersección
            List<double[]> vertices = graficoPanel.obtenerVertices();

            // Filtrar vértices factibles y calcular Z
            List<double[]> verticesFactibles = new ArrayList<>();
            for (double[] v : vertices) {
                double x1 = v[0];
                double x2 = v[1];
                boolean cumple = true;
                for (double[] r : restriccionesValores) {
                    if (r[0] * x1 + r[1] * x2 - r[2] > 1e-6) {
                        cumple = false;
                        break;
                    }
                }
                if (cumple) {
                    double z = fx1 * x1 + fx2 * x2;
                    verticesFactibles.add(new double[]{x1, x2, z});
                }
            }

            // Llenar tabla
            String[] columnas = {"X1", "X2", "Z"};
            String[][] datos = new String[verticesFactibles.size()][3];
            for (int i = 0; i < verticesFactibles.size(); i++) {
                datos[i][0] = String.format("%.2f", verticesFactibles.get(i)[0]);
                datos[i][1] = String.format("%.2f", verticesFactibles.get(i)[1]);
                datos[i][2] = String.format("%.2f", verticesFactibles.get(i)[2]);
            }
            tablaVertices.setModel(new javax.swing.table.DefaultTableModel(datos, columnas));

            // Encontrar punto óptimo
            double maxZ = Double.NEGATIVE_INFINITY;
            double[] puntoOptimo = null;
            for (double[] v : verticesFactibles) {
                if (v[2] > maxZ) {
                    maxZ = v[2];
                    puntoOptimo = v;
                }
            }

            if (puntoOptimo != null) {
                graficoOptimizado.setDatos(new double[]{fx1, fx2}, restriccionesValores, puntoOptimo[2]);
                JOptionPane.showMessageDialog(this,
                        "Punto óptimo:\nX1 = " + puntoOptimo[0] +
                                "\nX2 = " + puntoOptimo[1] +
                                "\nZ = " + puntoOptimo[2]);
            }

        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Error: ingrese todos los valores numéricos correctamente.");
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new MetodoGrafico().setVisible(true));
    }
}
























