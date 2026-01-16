package r5u3;
import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.concurrent.CountDownLatch;

public class AthleticRaceInterface extends JFrame {
    private JTextField nameField;
    private JButton registrar, iniciar, reiniciar, terminar;
    private JTextArea corredorRegistrados, resultadosCarrera;
    private Runner[] runners;
    private int runnerCount = 0;

    public AthleticRaceInterface() {
        setTitle("Carrera atlética");
        setSize(400, 600);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();

        // Panel para registrar corredor
        JPanel registerPanel = new JPanel();
        registerPanel.setBorder(BorderFactory.createTitledBorder("Registrar corredor"));
        registerPanel.setLayout(new BorderLayout());

        nameField = new JTextField();
        registrar = new JButton("Registrar");
        registerPanel.add(nameField, BorderLayout.CENTER);
        registerPanel.add(registrar, BorderLayout.EAST);

        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.gridwidth = 2;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        add(registerPanel, gbc);

        // Panel de corredores registrados
        JPanel registeredPanel = new JPanel();
        registeredPanel.setBorder(BorderFactory.createTitledBorder("Corredores registrados"));
        registeredPanel.setLayout(new BorderLayout());

        corredorRegistrados = new JTextArea(10, 30);
        corredorRegistrados.setEditable(false);
        registeredPanel.add(new JScrollPane(corredorRegistrados), BorderLayout.CENTER);

        gbc.gridx = 0;
        gbc.gridy = 1;
        gbc.gridwidth = 2;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        add(registeredPanel, gbc);

        // Panel de resultados
        JPanel resultsPanel = new JPanel();
        resultsPanel.setBorder(BorderFactory.createTitledBorder("Resultados"));
        resultsPanel.setLayout(new BorderLayout());

        resultadosCarrera = new JTextArea(10, 30);
        resultadosCarrera.setEditable(false);
        resultsPanel.add(new JScrollPane(resultadosCarrera), BorderLayout.CENTER);

        gbc.gridx = 0;
        gbc.gridy = 2;
        gbc.gridwidth = 2;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        add(resultsPanel, gbc);

        // Panel de botones
        JPanel buttonsPanel = new JPanel();
        buttonsPanel.setLayout(new GridLayout(3, 1, 5, 5));

        iniciar = new JButton("Iniciar carrera");
        reiniciar = new JButton("Reiniciar carrera");
        terminar = new JButton("Terminar programa");
        buttonsPanel.add(iniciar);
        buttonsPanel.add(reiniciar);
        buttonsPanel.add(terminar);

        gbc.gridx = 1;
        gbc.gridy = 3;
        gbc.gridwidth = 1;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        add(buttonsPanel, gbc);

        runners = new Runner[5];

        // Listeners
        registrar.addActionListener(new BotonRegistrarListener());
        iniciar.addActionListener(new BotonIniciarListener());
        reiniciar.addActionListener(new BotonReiniciarListener());
        terminar.addActionListener(e -> System.exit(0));
    }

    private class BotonRegistrarListener implements ActionListener {
        @Override
        public void actionPerformed(ActionEvent e) {
            if (runnerCount < 5) {
                String name = nameField.getText().trim();
                if (!name.isEmpty()) {
                    runners[runnerCount] = new Runner(name);
                    corredorRegistrados.append((runnerCount + 1) + " - " + name + "\n");
                    runnerCount++;
                    nameField.setText("");
                } else {
                    JOptionPane.showMessageDialog(null, "El nombre no puede estar vacío.", "Error", JOptionPane.ERROR_MESSAGE);
                }
            } else {
                JOptionPane.showMessageDialog(null, "Máximo de 5 corredores alcanzado.", "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private class BotonIniciarListener implements ActionListener {
        @Override
        public void actionPerformed(ActionEvent e) {
            if (runnerCount == 5) {
               resultadosCarrera.setText("Carrera Iniciada\n");
                 CountDownLatch latch = new CountDownLatch(5); // Crear un CountDownLatch con 5 cuentas

                ThreadRunner.getPosicion().set(1);  // Reset position counter
                Thread[] threads = new Thread[5];
                for (int i = 0; i < 5; i++) {
                    threads[i] = new Thread(new ThreadRunner(runners[i], resultadosCarrera, latch));
                    threads[i].start();
                    if (i == 4) {
                        resultadosCarrera.setText("Carrera Iniciada\n");
                    }
                } 
                iniciar.setEnabled(false); // Desactivar el botón de inicio
                new Thread(() -> {
                    try {
                        latch.await(); // Esperar a que el CountDownLatch llegue a cero
                        JOptionPane.showMessageDialog(null, "¡La carrera ha terminado!", "Aviso", JOptionPane.INFORMATION_MESSAGE);
                    } catch (InterruptedException ex) {
                        ex.printStackTrace();
                    }
                }).start();
            } else {
                JOptionPane.showMessageDialog(null, "Debes registrar 5 corredores para iniciar la carrera.", "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private class BotonReiniciarListener implements ActionListener {
        @Override
        public void actionPerformed(ActionEvent e) {
            runnerCount = 0;
            corredorRegistrados.setText("");
            resultadosCarrera.setText("");
            runners = new Runner[5];
            iniciar.setEnabled(true); // Activar el botón de inicio

        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new AthleticRaceInterface().setVisible(true));
    }
}
