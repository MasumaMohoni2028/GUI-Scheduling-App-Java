package cscorner;
import javax.swing.table.DefaultTableModel;
import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.util.*;

public class RRSchedulingGUI extends JFrame {

    private JTextField txtProcessID, txtArrivalTime, txtBurstTime, txtTimeQuantum;
    private JButton btnAddProcess, btnSimulate, btnClear;
    private JTextField txtAverageWaitingTime, txtAverageTurnaroundTime;
    private JTable resultTable;
    private DefaultTableModel tableModel;

    private ArrayList<Process> processList = new ArrayList<>();
    private Queue<Process> readyQueue = new LinkedList<>();

    public RRSchedulingGUI() {
        getContentPane().setBackground(new Color(255, 204, 153));

        // Labels for process details
        JLabel lblProcessID = new JLabel("Process ID:");
        JLabel lblArrivalTime = new JLabel("Arrival Time:");
        JLabel lblBurstTime = new JLabel("Burst Time:");
        JLabel lblTimeQuantum = new JLabel("Time Quantum:");

        // Text fields for process details
        txtProcessID = new JTextField(10);
        txtArrivalTime = new JTextField(10);
        txtBurstTime = new JTextField(10);
        txtTimeQuantum = new JTextField(10);

        // Buttons
        btnAddProcess = new JButton("Add Process");
        btnSimulate = new JButton("Simulate");
        btnClear = new JButton("Clear");

        // Table to show results
        String[] columnNames = {"Process", "Arrival Time", "Burst Time", "Completion Time", "Turnaround Time", "Waiting Time"};
        tableModel = new DefaultTableModel(columnNames, 0);
        resultTable = new JTable(tableModel);
        JScrollPane tableScrollPane = new JScrollPane(resultTable);

        // Labels and text fields for averages
        JLabel lblAverageWaitingTime = new JLabel("Average Waiting Time:");
        txtAverageWaitingTime = new JTextField(10);
        txtAverageWaitingTime.setEditable(false);

        JLabel lblAverageTurnaroundTime = new JLabel("Average Turnaround Time:");
        txtAverageTurnaroundTime = new JTextField(10);
        txtAverageTurnaroundTime.setEditable(false);

        // Panels for layout
        JPanel inputPanel = new JPanel(new GridLayout(4, 2, 10, 10));
        inputPanel.add(lblProcessID);
        inputPanel.add(txtProcessID);
        inputPanel.add(lblArrivalTime);
        inputPanel.add(txtArrivalTime);
        inputPanel.add(lblBurstTime);
        inputPanel.add(txtBurstTime);
        inputPanel.add(lblTimeQuantum);
        inputPanel.add(txtTimeQuantum);
        inputPanel.setBackground(new Color(255, 204, 153));

        JPanel buttonPanel = new JPanel();
        buttonPanel.add(btnAddProcess);
        buttonPanel.add(btnSimulate);
        buttonPanel.add(btnClear);
        buttonPanel.setBackground(new Color(255, 204, 153));

        JPanel avgTimePanel = new JPanel(new GridLayout(2, 2, 10, 10));
        avgTimePanel.add(lblAverageWaitingTime);
        avgTimePanel.add(txtAverageWaitingTime);
        avgTimePanel.add(lblAverageTurnaroundTime);
        avgTimePanel.add(txtAverageTurnaroundTime);
        avgTimePanel.setBackground(new Color(255, 204, 153));

        getContentPane().setLayout(new BorderLayout());
        getContentPane().add(inputPanel, BorderLayout.NORTH);
        getContentPane().add(avgTimePanel, BorderLayout.WEST);
        getContentPane().add(tableScrollPane, BorderLayout.CENTER);
        getContentPane().add(buttonPanel, BorderLayout.SOUTH);

        // Action Listeners
        btnAddProcess.addActionListener(new AddProcessListener());
        btnSimulate.addActionListener(new SimulateListener());
        btnClear.addActionListener(e -> clearFields());

        setTitle("Round Robin Scheduling Simulation");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        pack();
        setLocationRelativeTo(null);
        setVisible(true);
    }

    private void clearFields() {
        txtProcessID.setText("");
        txtArrivalTime.setText("");
        txtBurstTime.setText("");
        txtTimeQuantum.setText("");
        txtAverageWaitingTime.setText("");
        txtAverageTurnaroundTime.setText("");
        tableModel.setRowCount(0);
        processList.clear();
        readyQueue.clear();
    }

    private class AddProcessListener implements ActionListener {
        public void actionPerformed(ActionEvent e) {
            try {
                String processId = txtProcessID.getText().trim();
                int arrivalTime = Integer.parseInt(txtArrivalTime.getText().trim());
                int burstTime = Integer.parseInt(txtBurstTime.getText().trim());

                processList.add(new Process(processId, arrivalTime, burstTime));
                JOptionPane.showMessageDialog(null, "Process " + processId + " added.");

                txtProcessID.setText("");
                txtArrivalTime.setText("");
                txtBurstTime.setText("");
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(null, "Please enter valid numbers for Arrival Time and Burst Time.");
            }
        }
    }

    private class SimulateListener implements ActionListener {
        public void actionPerformed(ActionEvent e) {
            if (processList.isEmpty()) {
                JOptionPane.showMessageDialog(null, "Please add at least one process.");
                return;
            }

            // Getting time quantum from user input
            int timeQuantum;
            try {
                timeQuantum = Integer.parseInt(txtTimeQuantum.getText().trim());
                if (timeQuantum <= 0) {
                    JOptionPane.showMessageDialog(null, "Time Quantum must be greater than 0.");
                    return;
                }
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(null, "Please enter a valid number for Time Quantum.");
                return;
            }

            processList.sort(Comparator.comparingInt(p -> p.arrivalTime));
            int currentTime = 0;
            int totalWaitingTime = 0;
            int totalTurnaroundTime = 0;
            tableModel.setRowCount(0);

            // Initialize ready queue
            readyQueue.clear();
            readyQueue.addAll(processList);

            // Run the simulation
            while (!readyQueue.isEmpty()) {
                Process process = readyQueue.poll();

                // Check if process arrives after the current time
                if (process.arrivalTime > currentTime) {
                    currentTime = process.arrivalTime;
                }

                // Execute the process for a time quantum
                int timeSpent = Math.min(process.burstTime, timeQuantum);
                process.burstTime -= timeSpent;
                currentTime += timeSpent;

                // If the process is not finished, add it back to the queue
                if (process.burstTime > 0) {
                    readyQueue.add(process);
                } else {
                    // Calculate Completion Time, Turnaround Time, Waiting Time
                    process.completionTime = currentTime;
                    process.turnaroundTime = process.completionTime - process.arrivalTime;
                    process.waitingTime = process.turnaroundTime - (process.burstTime + timeSpent);
                    totalWaitingTime += process.waitingTime;
                    totalTurnaroundTime += process.turnaroundTime;

                    // Update the table with the process details
                    tableModel.addRow(new Object[]{
                            process.processId,
                            process.arrivalTime,
                            process.burstTime + timeSpent, // This is the initial burst time
                            process.completionTime,
                            process.turnaroundTime,
                            process.waitingTime
                    });
                }
            }

            // Display averages
            double avgWaitingTime = (double) totalWaitingTime / processList.size();
            double avgTurnaroundTime = (double) totalTurnaroundTime / processList.size();
            txtAverageWaitingTime.setText(String.format("%.2f", avgWaitingTime));
            txtAverageTurnaroundTime.setText(String.format("%.2f", avgTurnaroundTime));
        }
    }

    class Process {
        String processId;
        int arrivalTime;
        int burstTime;
        int completionTime;
        int turnaroundTime;
        int waitingTime;

        public Process(String processId, int arrivalTime, int burstTime) {
            this.processId = processId;
            this.arrivalTime = arrivalTime;
            this.burstTime = burstTime;
        }
    }

    public static void main(String[] args) {
        new RRSchedulingGUI();
    }
}
