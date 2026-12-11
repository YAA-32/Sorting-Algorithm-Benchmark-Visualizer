import javax.swing.*;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;
import java.nio.file.Files;
import java.nio.file.Path;

public class Visualizer extends JFrame {
    int[] left, right;
    int step;
    List<int[]> leftSteps = new ArrayList<>();
    List<int[]> rightSteps = new ArrayList<>();
    JComboBox<String> pattern = new JComboBox<>(Benchmark.PATTERNS);
    JSpinner size = new JSpinner(new SpinnerNumberModel(40, 2, 100, 1));
    JButton bench = new JButton("Benchmark");
    JPanel bars = new JPanel() {
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            draw(g, left, 0, getWidth()/2, getHeight(), "Insertion Sort");
            draw(g, right, getWidth()/2, getWidth()/2, getHeight(), "Merge Sort");
        }
    };
    Timer timer = new Timer(100, e -> nextStep());

    Visualizer() {
        super("Sorting Algorithm Benchmark Visualizer");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(1000, 650);
        JPanel controls = new JPanel();
        JButton generate = new JButton("Generate");
        JButton animate = new JButton("Animate both");
        controls.add(pattern);
        controls.add(size);
        controls.add(generate);
        controls.add(animate);
        controls.add(bench);
        add(controls, BorderLayout.NORTH);
        add(bars);
        generate.addActionListener(e -> generate());
        animate.addActionListener(e -> animate());
        bench.addActionListener(e -> benchmark());
        generate();
    }

    void generate() {
        timer.stop();
        left = Sorting.input((Integer) size.getValue(), (String) pattern.getSelectedItem(), 2026);
        right = left.clone();
        bars.repaint();
    }

    void animate() {
        generate();
        leftSteps.clear();
        rightSteps.clear();
        Sorting.insertion(left.clone(), array -> leftSteps.add(array));
        Sorting.mergeSort(right.clone(), array -> rightSteps.add(array));
        step = 0;
        timer.start();
    }

    void nextStep() {
        if (step >= leftSteps.size() && step >= rightSteps.size()) {
            timer.stop();
            return;
        }
        if (step < leftSteps.size()) left = leftSteps.get(step);
        if (step < rightSteps.size()) right = rightSteps.get(step);
        step++;
        bars.repaint();
    }

    void draw(Graphics g, int[] array, int x, int width, int height, String title) {
        g.setColor(Color.BLACK);
        g.drawString(title, x + 15, 20);
        if (array == null) return;
        int max = 1;
        for (int value : array) max = Math.max(max, value);
        int barWidth = Math.max(1, (width - 20) / array.length);
        g.setColor(new Color(35, 110, 155));
        for (int i = 0; i < array.length; i++) {
            int barHeight = (int)((height - 45) * (double) array[i] / max);
            g.fillRect(x + 10 + i * barWidth, height - 10 - barHeight,
                       Math.max(1, barWidth - 1), barHeight);
        }
    }

    void benchmark() {
        bench.setEnabled(false);
        // Keep the interface responsive while measuring.
        SwingWorker<String, Void> worker = new SwingWorker<String, Void>() {
            protected String doInBackground() {
                return Benchmark.measure();
            }
            protected void done() {
                try {
                    showResults(get());
                } catch (Exception ex) {
                    JOptionPane.showMessageDialog(Visualizer.this, ex.toString());
                } finally {
                    bench.setEnabled(true);
                }
            }
        };
        worker.execute();
    }

    void showResults(String csv) throws Exception {
        Files.writeString(Path.of("benchmark.csv"), csv);
        JTextArea text = new JTextArea(csv, 22, 85);
        text.setEditable(false);
        JOptionPane.showMessageDialog(this, new JScrollPane(text),
                "Results (microseconds); CSV saved", JOptionPane.INFORMATION_MESSAGE);
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new Visualizer().setVisible(true));
    }
}
