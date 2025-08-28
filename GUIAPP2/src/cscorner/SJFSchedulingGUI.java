package cscorner;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.*;
import java.util.*;

public class SJFSchedulingGUI extends JFrame {
    private JTextField txtProcessID, txtArrivalTime, txtBurstTime;
    private JButton btnAddProcess, btnSimulate, btnClear;
    private JTextField txtAverageWaitingTime, txtAverageTurnaroundTime;
    private JTable resultTable;
    private DefaultTableModel tableModel;
    private ArrayList<Process> processList = new ArrayList<>();

    public SJFSchedulingGUI() {
        getContentPane().setBackground(new Color(255, 204, 153));

        // Labels for process details
        JLabel lblProcessID = new JLabel("Process ID:");
        JLabel lblArrivalTime = new JLabel("Arrival Time:");
        JLabel lblBurstTime = new JLabel("Burst Time:");

        // Text fields for process details
        txtProcessID = new JTextField(10);
        txtArrivalTime = new JTextField(10);
        txtBurstTime = new JTextField(10);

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
        JPanel inputPanel = new JPanel(new GridLayout(3, 2, 10, 10));
        inputPanel.add(lblProcessID);
        inputPanel.add(txtProcessID);
        inputPanel.add(lblArrivalTime);
        inputPanel.add(txtArrivalTime);
        inputPanel.add(lblBurstTime);
        inputPanel.add(txtBurstTime);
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

        // Add panels to frame
        getContentPane().setLayout(new BorderLayout());
        getContentPane().add(inputPanel, BorderLayout.NORTH);
        getContentPane().add(avgTimePanel, BorderLayout.WEST);
        getContentPane().add(tableScrollPane, BorderLayout.CENTER);
        getContentPane().add(buttonPanel, BorderLayout.SOUTH);

        // Add action listeners
        btnAddProcess.addActionListener(new AddProcessListener());
        btnSimulate.addActionListener(new SimulateListener());
        btnClear.addActionListener(e -> clearFields());

        setTitle("SJF Scheduling Simulation");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        pack();
        setLocationRelativeTo(null);
        setVisible(true);
    }

    private void clearFields() {
        txtProcessID.setText("");
        txtArrivalTime.setText("");
        txtBurstTime.setText("");
        txtAverageWaitingTime.setText("");
        txtAverageTurnaroundTime.setText("");
        tableModel.setRowCount(0);
        processList.clear();
    }

    // Listener for adding a process to the list.
    private class AddProcessListener implements ActionListener {
        public void actionPerformed(ActionEvent e) {
            try {
                String processId = txtProcessID.getText().trim();
                int arrivalTime = Integer.parseInt(txtArrivalTime.getText().trim());
                int burstTime = Integer.parseInt(txtBurstTime.getText().trim());

                if (processId.isEmpty()) {
                    JOptionPane.showMessageDialog(null, "Process ID cannot be empty.");
                    return;
                }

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

    // Listener for simulating non-preemptive SJF.
    private class SimulateListener implements ActionListener {
        public void actionPerformed(ActionEvent e) {
            if (processList.isEmpty()) {
                JOptionPane.showMessageDialog(null, "Please add at least one process.");
                return;
            }

            // Sort processes by arrival time.
            processList.sort(Comparator.comparingInt(p -> p.arrivalTime));
            // We'll use a PriorityQueue to select the process with the smallest burst time among available ones.
            PriorityQueue<Process> readyQueue = new PriorityQueue<>(Comparator.comparingInt(p -> p.burstTime));

            int currentTime = 0, completed = 0, totalWaitingTime = 0, totalTurnaroundTime = 0;
            int n = processList.size();
            tableModel.setRowCount(0);

            // Run the simulation until all processes are completed.
            while (completed < n) {
                // Add all processes that have arrived and are not completed.
                for (Process p : processList) {
                    if (p.arrivalTime <= currentTime && !p.isCompleted && !readyQueue.contains(p)) {
                        readyQueue.add(p);
                    }
                }

                if (readyQueue.isEmpty()) {
                    // No process is ready; jump currentTime to the next process arrival.
                    currentTime = processList.stream()
                                             .filter(p -> !p.isCompleted)
                                             .min(Comparator.comparingInt(p -> p.arrivalTime))
                                             .get().arrivalTime;
                    continue;
                }

                // Select the process with the smallest burst time.
                Process currentProcess = readyQueue.poll();
                // In non-preemptive SJF, run the process to completion.
                currentTime += currentProcess.burstTime;
                currentProcess.completionTime = currentTime;
                currentProcess.turnaroundTime = currentTime - currentProcess.arrivalTime;
                currentProcess.waitingTime = currentProcess.turnaroundTime - currentProcess.burstTime;
                currentProcess.isCompleted = true;
                completed++;

                totalWaitingTime += currentProcess.waitingTime;
                totalTurnaroundTime += currentProcess.turnaroundTime;

                // Update the table with this process's results.
                tableModel.addRow(new Object[]{
                    currentProcess.processId,
                    currentProcess.arrivalTime,
                    currentProcess.burstTime,
                    currentProcess.completionTime,
                    currentProcess.turnaroundTime,
                    currentProcess.waitingTime
                });
            }

            txtAverageWaitingTime.setText(String.format("%.2f", (double) totalWaitingTime / n));
            txtAverageTurnaroundTime.setText(String.format("%.2f", (double) totalTurnaroundTime / n));
        }
    }

    // Process class definition.
    class Process {
        String processId;
        int arrivalTime, burstTime, completionTime, turnaroundTime, waitingTime;
        boolean isCompleted;

        public Process(String processId, int arrivalTime, int burstTime) {
            this.processId = processId;
            this.arrivalTime = arrivalTime;
            this.burstTime = burstTime;
            this.completionTime = 0;
            this.turnaroundTime = 0;
            this.waitingTime = 0;
            this.isCompleted = false;
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new SJFSchedulingGUI());
    }
}
