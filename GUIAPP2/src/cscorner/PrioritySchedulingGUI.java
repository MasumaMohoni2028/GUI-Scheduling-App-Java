package cscorner;

import javax.swing.table.DefaultTableModel;
import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.util.ArrayList;
import java.util.Comparator;

public class PrioritySchedulingGUI extends JFrame {

    private JTextField txtProcessID, txtArrivalTime, txtBurstTime, txtPriority;
    private JButton btnAddProcess, btnSimulate, btnClear;
    private JTextField txtAverageWaitingTime, txtAverageTurnaroundTime;
    private JTable resultTable;
    private DefaultTableModel tableModel;

    private ArrayList<PriorityProcess> processList = new ArrayList<>();

    public PrioritySchedulingGUI() {
        getContentPane().setBackground(new Color(255, 204, 153));

        JLabel lblProcessID = new JLabel("Process ID:");
        JLabel lblArrivalTime = new JLabel("Arrival Time:");
        JLabel lblBurstTime = new JLabel("Burst Time:");
        JLabel lblPriority = new JLabel("Priority:");

        txtProcessID = new JTextField(10);
        txtArrivalTime = new JTextField(10);
        txtBurstTime = new JTextField(10);
        txtPriority = new JTextField(10);

        btnAddProcess = new JButton("Add Process");
        btnAddProcess.setForeground(new Color(0, 0, 0));
        btnSimulate = new JButton("Simulate");
        btnSimulate.setForeground(new Color(0, 0, 0));
        btnClear = new JButton("Clear");
        btnClear.setForeground(new Color(0, 0, 0));

        btnAddProcess.setBackground(new Color(255, 0, 0));
        btnSimulate.setBackground(new Color(255, 0, 0));
        btnClear.setBackground(new Color(255, 0, 0));

        String[] columnNames = {"Process", "Arrival Time", "Burst Time", "Priority", "Complete Time", "Turnaround Time", "Waiting Time"};
        tableModel = new DefaultTableModel(columnNames, 0);
        resultTable = new JTable(tableModel);
        JScrollPane tableScrollPane = new JScrollPane(resultTable);

        JLabel lblAverageWaitingTime = new JLabel("Average Waiting Time:");
        txtAverageWaitingTime = new JTextField(10);
        txtAverageWaitingTime.setBackground(new Color(0, 255, 255));
        txtAverageWaitingTime.setEditable(false);

        JLabel lblAverageTurnaroundTime = new JLabel("Average Turnaround Time:");
        txtAverageTurnaroundTime = new JTextField(10);
        txtAverageTurnaroundTime.setBackground(new Color(0, 255, 255));
        txtAverageTurnaroundTime.setEditable(false);

        JPanel inputPanel = new JPanel(new GridLayout(4, 2, 10, 10));
        inputPanel.add(lblProcessID);
        inputPanel.add(txtProcessID);
        inputPanel.add(lblArrivalTime);
        inputPanel.add(txtArrivalTime);
        inputPanel.add(lblBurstTime);
        inputPanel.add(txtBurstTime);
        inputPanel.add(lblPriority);
        inputPanel.add(txtPriority);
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

        btnAddProcess.addActionListener(new AddProcessListener());
        btnSimulate.addActionListener(new SimulateListener());
        btnClear.addActionListener(e -> clearFields());

        setTitle("Priority Scheduling Simulation");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        pack();
        setLocationRelativeTo(null);
        setVisible(true);
    }

    private void clearFields() {
        txtProcessID.setText("");
        txtArrivalTime.setText("");
        txtBurstTime.setText("");
        txtPriority.setText("");
        txtAverageWaitingTime.setText("");
        txtAverageTurnaroundTime.setText("");
        tableModel.setRowCount(0);
        processList.clear();
    }

    private class AddProcessListener implements ActionListener {
        public void actionPerformed(ActionEvent e) {
            try {
                String processId = txtProcessID.getText().trim();
                int arrivalTime = Integer.parseInt(txtArrivalTime.getText().trim());
                int burstTime = Integer.parseInt(txtBurstTime.getText().trim());
                int priority = Integer.parseInt(txtPriority.getText().trim());

                processList.add(new PriorityProcess(processId, arrivalTime, burstTime, priority));
                JOptionPane.showMessageDialog(null, "Process " + processId + " added.");

                txtProcessID.setText("");
                txtArrivalTime.setText("");
                txtBurstTime.setText("");
                txtPriority.setText("");

            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(null, "Please enter valid numbers for Arrival Time, Burst Time, and Priority.");
            }
        }
    }

    private class SimulateListener implements ActionListener {
        public void actionPerformed(ActionEvent e) {
            if (processList.isEmpty()) {
                JOptionPane.showMessageDialog(null, "Please add at least one process.");
                return;
            }

            int currentTime = 0;
            int totalWaitingTime = 0;
            int totalTurnaroundTime = 0;
            tableModel.setRowCount(0);

            ArrayList<PriorityProcess> remainingProcesses = new ArrayList<>(processList);

            while (!remainingProcesses.isEmpty()) {
                PriorityProcess currentProcess = null;

                for (PriorityProcess process : remainingProcesses) {
                    if (process.arrivalTime <= currentTime) {
                        if (currentProcess == null || process.priority < currentProcess.priority) {
                            currentProcess = process;
                        }
                    }
                }

                if (currentProcess == null) {
                    currentTime++;
                    continue;
                }

                remainingProcesses.remove(currentProcess);
                int completeTime = currentTime + currentProcess.burstTime;
                int turnaroundTime = completeTime - currentProcess.arrivalTime;
                int waitingTime = turnaroundTime - currentProcess.burstTime;

                totalWaitingTime += waitingTime;
                totalTurnaroundTime += turnaroundTime;

                tableModel.addRow(new Object[]{
                        currentProcess.processId, currentProcess.arrivalTime, currentProcess.burstTime,
                        currentProcess.priority, completeTime, turnaroundTime, waitingTime
                });

                currentTime = completeTime;
            }

            int numProcesses = processList.size();
            double avgWaitingTime = (double) totalWaitingTime / numProcesses;
            double avgTurnaroundTime = (double) totalTurnaroundTime / numProcesses;

            txtAverageWaitingTime.setText(String.format("%.2f", avgWaitingTime));
            txtAverageTurnaroundTime.setText(String.format("%.2f", avgTurnaroundTime));
        }
    }

    class PriorityProcess {
        String processId;
        int arrivalTime;
        int burstTime;
        int priority;

        public PriorityProcess(String processId, int arrivalTime, int burstTime, int priority) {
            this.processId = processId;
            this.arrivalTime = arrivalTime;
            this.burstTime = burstTime;
            this.priority = priority;
        }
    }

    public static void main(String[] args) {
        new PrioritySchedulingGUI();
    }
}