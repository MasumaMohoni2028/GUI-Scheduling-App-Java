package cscorner;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.*;
import java.util.*;

public class SJFPreemptiveGUI extends JFrame {
    private JTextField txtProcessID, txtArrivalTime, txtBurstTime;
    private JButton btnAddProcess, btnSimulate, btnClear;
    private JTextField txtAverageWaitingTime, txtAverageTurnaroundTime;
    private JTable resultTable;
    private DefaultTableModel tableModel;
    private ArrayList<Process> processList = new ArrayList<>();

    public SJFPreemptiveGUI() {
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

        setTitle("SJF Preemptive Scheduling Simulation");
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

            int n = processList.size();
            processList.sort(Comparator.comparingInt(p -> p.arrivalTime));
            PriorityQueue<Process> readyQueue = new PriorityQueue<>(Comparator.comparingInt(p -> p.remainingTime));

            int currentTime = 0, completed = 0, totalWaitingTime = 0, totalTurnaroundTime = 0;
            tableModel.setRowCount(0);
            
            while (completed < n) {
                for (Process p : processList) {
                    if (p.arrivalTime <= currentTime && p.remainingTime > 0 && !readyQueue.contains(p)) {
                        readyQueue.add(p);
                    }
                }
                
                if (readyQueue.isEmpty()) {
                    currentTime++;
                    continue;
                }
                
                Process currentProcess = readyQueue.poll();
                currentProcess.remainingTime--;
                currentTime++;
                
                if (currentProcess.remainingTime == 0) {
                    completed++;
                    int completionTime = currentTime;
                    int turnaroundTime = completionTime - currentProcess.arrivalTime;
                    int waitingTime = turnaroundTime - currentProcess.burstTime;
                    
                    totalWaitingTime += waitingTime;
                    totalTurnaroundTime += turnaroundTime;
                    
                    tableModel.addRow(new Object[]{
                            currentProcess.processId, currentProcess.arrivalTime, currentProcess.burstTime,
                            completionTime, turnaroundTime, waitingTime
                    });
                }
            }
            
            txtAverageWaitingTime.setText(String.format("%.2f", (double) totalWaitingTime / n));
            txtAverageTurnaroundTime.setText(String.format("%.2f", (double) totalTurnaroundTime / n));
        }
    }

    class Process {
        String processId;
        int arrivalTime, burstTime, remainingTime;
        public Process(String processId, int arrivalTime, int burstTime) {
            this.processId = processId;
            this.arrivalTime = arrivalTime;
            this.burstTime = burstTime;
            this.remainingTime = burstTime;
        }
    }

    public static void main(String[] args) {
        new SJFPreemptiveGUI();
    }
}
