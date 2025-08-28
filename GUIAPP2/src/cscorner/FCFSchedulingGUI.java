package cscorner;

import javax.swing.table.DefaultTableModel;
import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.util.ArrayList;
import java.util.Comparator;

public class FCFSchedulingGUI extends JFrame {

    private JTextField txtProcessID, txtArrivalTime, txtBurstTime;
    private JButton btnAddProcess, btnSimulate, btnClear;
    private JTextField txtAverageWaitingTime, txtAverageTurnaroundTime;
    private JTable resultTable;
    private DefaultTableModel tableModel;

    private ArrayList<Process> processList = new ArrayList<>();

    public FCFSchedulingGUI() {
        getContentPane().setBackground(new Color(255, 204, 153));

        JLabel lblProcessID = new JLabel("Process ID:");
        JLabel lblArrivalTime = new JLabel("Arrival Time:");
        JLabel lblBurstTime = new JLabel("Burst Time:");

        txtProcessID = new JTextField(10);
        txtArrivalTime = new JTextField(10);
        txtBurstTime = new JTextField(10);

        btnAddProcess = new JButton("Add Process");
        btnSimulate = new JButton("Simulate");
        btnClear = new JButton("Clear");

        String[] columnNames = {"Process", "Arrival Time", "Burst Time", "Completion Time", "Turnaround Time", "Waiting Time"};
        tableModel = new DefaultTableModel(columnNames, 0);
        resultTable = new JTable(tableModel);
        JScrollPane tableScrollPane = new JScrollPane(resultTable);

        JLabel lblAverageWaitingTime = new JLabel("Average Waiting Time:");
        txtAverageWaitingTime = new JTextField(10);
        txtAverageWaitingTime.setEditable(false);

        JLabel lblAverageTurnaroundTime = new JLabel("Average Turnaround Time:");
        txtAverageTurnaroundTime = new JTextField(10);
        txtAverageTurnaroundTime.setEditable(false);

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

        getContentPane().setLayout(new BorderLayout());
        getContentPane().add(inputPanel, BorderLayout.NORTH);
        getContentPane().add(avgTimePanel, BorderLayout.WEST);
        getContentPane().add(tableScrollPane, BorderLayout.CENTER);
        getContentPane().add(buttonPanel, BorderLayout.SOUTH);

        btnAddProcess.addActionListener(new AddProcessListener());
        btnSimulate.addActionListener(new SimulateListener());
        btnClear.addActionListener(e -> clearFields());

        setTitle("FCFS Scheduling Simulation");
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

            processList.sort(Comparator.comparingInt(p -> p.arrivalTime));

            int currentTime = 0;
            int totalWaitingTime = 0;
            int totalTurnaroundTime = 0;
            tableModel.setRowCount(0);

            for (Process process : processList) {
                if (currentTime < process.arrivalTime) {
                    currentTime = process.arrivalTime;
                }
                int completionTime = currentTime + process.burstTime;
                int turnaroundTime = completionTime - process.arrivalTime;
                int waitingTime = turnaroundTime - process.burstTime;

                totalWaitingTime += waitingTime;
                totalTurnaroundTime += turnaroundTime;

                tableModel.addRow(new Object[]{
                        process.processId, process.arrivalTime, process.burstTime,
                        completionTime, turnaroundTime, waitingTime
                });

                currentTime = completionTime;
            }

            int numProcesses = processList.size();
            double avgWaitingTime = (double) totalWaitingTime / numProcesses;
            double avgTurnaroundTime = (double) totalTurnaroundTime / numProcesses;

            txtAverageWaitingTime.setText(String.format("%.2f", avgWaitingTime));
            txtAverageTurnaroundTime.setText(String.format("%.2f", avgTurnaroundTime));
        }
    }

    class Process {
        String processId;
        int arrivalTime;
        int burstTime;

        public Process(String processId, int arrivalTime, int burstTime) {
            this.processId = processId;
            this.arrivalTime = arrivalTime;
            this.burstTime = burstTime;
        }
    }

    public static void main(String[] args) {
        new FCFSchedulingGUI();
    }
}