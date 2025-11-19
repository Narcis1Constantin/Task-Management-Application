package org.GUI;

import org.businesslogic.TaskManagement;
import org.businesslogic.Utility;
import org.datamodel.Employee;
import org.datamodel.SimpleTask;
import org.datamodel.ComplexTask;
import org.datamodel.Task;

import javax.swing.*;
import java.awt.*;
import java.util.List;
import java.util.Map;

public class TaskManagementGUI {
    private TaskManagement taskManagement;
    private JFrame frame;
    private JTextArea displayArea;

    public TaskManagementGUI() {
        // Creăm fereastra de start
        JDialog startDialog = new JDialog();
        startDialog.setTitle("Welcome to Task Management");
        startDialog.setSize(300, 150);
        startDialog.setLayout(new BorderLayout());
        startDialog.setLocationRelativeTo(null);
        startDialog.setDefaultCloseOperation(JDialog.DISPOSE_ON_CLOSE);

        JLabel welcomeLabel = new JLabel("Welcome to Task Management", SwingConstants.CENTER);
        JPanel buttonPanel = new JPanel(new FlowLayout());

        JButton startButton = new JButton("Start");
        JButton exitButton = new JButton("Exit");

        startButton.addActionListener(e -> {
            startDialog.dispose(); // Închide fereastra de start
            initializeMainGUI();   // Inițializează GUI-ul principal
        });

        exitButton.addActionListener(e -> System.exit(0)); // Închide aplicația

        buttonPanel.add(startButton);
        buttonPanel.add(exitButton);

        startDialog.add(welcomeLabel, BorderLayout.CENTER);
        startDialog.add(buttonPanel, BorderLayout.SOUTH);

        startDialog.setModal(true);
        startDialog.setVisible(true);
    }

    private void initializeMainGUI() {
        taskManagement = new TaskManagement();

        frame = new JFrame("Task Management System");
        frame.setSize(800, 600);
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setLayout(new BorderLayout());

        displayArea = new JTextArea();
        displayArea.setEditable(false);
        displayArea.setFont(new Font("Arial", Font.PLAIN, 14));
        JScrollPane scrollPane = new JScrollPane(displayArea);
        frame.add(scrollPane, BorderLayout.CENTER);

        JPanel buttonPanel = new JPanel();
        buttonPanel.setLayout(new GridLayout(4, 3, 5, 5));

        JButton addEmployeeButton = new JButton("Add Employee");
        JButton addTaskButton = new JButton("Add Task");
        JButton deleteTaskButton = new JButton("Delete Task");
        JButton viewTasksButton = new JButton("View Employees & Tasks");
        JButton modifyTaskStatusButton = new JButton("Modify Task Status");
        JButton filterEmployeesButton = new JButton("Filter Employees (>40h)");
        JButton viewStatisticsButton = new JButton("View Task Statistics");
        JButton exitButton = new JButton("Exit");
        JButton viewAllTasksButton = new JButton("View All Tasks");
        JButton assignTaskButton = new JButton("Assign Task");
        JButton deleteEmployeeButton = new JButton("Delete Employee");

        deleteEmployeeButton.addActionListener(e -> {
            String empIdStr = JOptionPane.showInputDialog("Enter Employee ID to delete:");
            if (empIdStr == null || empIdStr.trim().isEmpty()) {
                JOptionPane.showMessageDialog(frame, "Error: Employee ID is required!");
                return;
            }
            int empId = Integer.parseInt(empIdStr);
            taskManagement.deleteEmployee(empId);
        });

        buttonPanel.add(deleteEmployeeButton);
        addEmployeeButton.addActionListener(e -> addEmployee());
        addTaskButton.addActionListener(e -> addTask());
        deleteTaskButton.addActionListener(e -> deleteTask());
        viewTasksButton.addActionListener(e -> viewEmployeesAndTasks());
        modifyTaskStatusButton.addActionListener(e -> modifyTaskStatus());
        filterEmployeesButton.addActionListener(e -> filterEmployeesByWorkDuration());
        viewStatisticsButton.addActionListener(e -> viewTaskStatistics());
        viewAllTasksButton.addActionListener(e -> viewAllTasks());
        assignTaskButton.addActionListener(e -> assignTask());
        exitButton.addActionListener(e -> System.exit(0));

        buttonPanel.add(addEmployeeButton);
        buttonPanel.add(addTaskButton);
        buttonPanel.add(deleteTaskButton);
        buttonPanel.add(viewTasksButton);
        buttonPanel.add(modifyTaskStatusButton);
        buttonPanel.add(filterEmployeesButton);
        buttonPanel.add(viewStatisticsButton);
        buttonPanel.add(viewAllTasksButton);
        buttonPanel.add(assignTaskButton);

        JPanel bottomPanel = new JPanel(new BorderLayout());
        bottomPanel.add(buttonPanel, BorderLayout.CENTER);
        bottomPanel.add(exitButton, BorderLayout.SOUTH);

        frame.add(bottomPanel, BorderLayout.SOUTH);
        frame.setVisible(true);
    }


    private void addEmployee() {
        String name = JOptionPane.showInputDialog("Enter Employee Name:");
        if (name != null && !name.trim().isEmpty()) {
            Employee emp = new Employee(taskManagement.getEmployeeTasks().size() + 1, name);
            taskManagement.addEmployee(emp);
            displayArea.setText("Employee " + emp.getIdEmployee() + " added: " + name);
        }
    }

    private void addTask() {
        String taskIdStr = JOptionPane.showInputDialog("Enter Task ID:");
        if (taskIdStr == null || taskIdStr.trim().isEmpty()) return;

        int taskId;
        try {
            taskId = Integer.parseInt(taskIdStr);
            if (taskId <= 0) {
                JOptionPane.showMessageDialog(frame, "Error: Task ID must be positive!");
                return;
            }
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(frame, "Error: Task ID must be a number!");
            return;
        }

        for (Task t : taskManagement.getAllTasks()) {
            if (t.getIdTask() == taskId) {
                JOptionPane.showMessageDialog(frame, "Error: Task ID already exists!");
                return;
            }
        }

        String taskType = JOptionPane.showInputDialog("Enter Task Type (simple/complex):");
        Task task = null;

        if ("simple".equalsIgnoreCase(taskType)) {
            int startHour, endHour;
            try {
                startHour = Integer.parseInt(JOptionPane.showInputDialog("Enter Start Hour:"));
                endHour = Integer.parseInt(JOptionPane.showInputDialog("Enter End Hour:"));

                if (startHour < 0 || endHour < 0 || startHour >= endHour) {
                    JOptionPane.showMessageDialog(frame, "Error: Invalid hours! Start must be < End and positive.");
                    return;
                }
            } catch (NumberFormatException e) {
                JOptionPane.showMessageDialog(frame, "Error: Hours must be numbers!");
                return;
            }

            task = new SimpleTask(taskId, "Uncompleted", startHour, endHour);
        } else if ("complex".equalsIgnoreCase(taskType)) {
            ComplexTask complexTask = new ComplexTask(taskId, "Uncompleted");

            while (true) {
                String subTaskName = JOptionPane.showInputDialog("Enter Subtask Name (or 'done' to finish):");
                if (subTaskName == null || subTaskName.equalsIgnoreCase("done")) break;

                int startHour, endHour;
                try {
                    startHour = Integer.parseInt(JOptionPane.showInputDialog("Enter Start Hour for Subtask:"));
                    endHour = Integer.parseInt(JOptionPane.showInputDialog("Enter End Hour for Subtask:"));

                    if (startHour < 0 || endHour < 0 || startHour >= endHour) {
                        JOptionPane.showMessageDialog(frame, "Error: Invalid hours for subtask!");
                        continue;
                    }
                } catch (NumberFormatException e) {
                    JOptionPane.showMessageDialog(frame, "Error: Hours must be numbers!");
                    continue;
                }

                complexTask.addTask(new SimpleTask(taskId, "Uncompleted", startHour, endHour));
            }
            task = complexTask;
        }

        taskManagement.addUnassignedTask(task);
        JOptionPane.showMessageDialog(frame, "Task added successfully! Assign it later.");
    }

    private void deleteTask() {
        String taskIdStr = JOptionPane.showInputDialog("Enter Task ID:");
        if (taskIdStr == null || taskIdStr.trim().isEmpty()) return;

        int taskId = Integer.parseInt(taskIdStr);
        String empIdStr = JOptionPane.showInputDialog("Enter Employee ID (or 'N' if not assigned):");

        boolean success;
        if (empIdStr == null || empIdStr.trim().equalsIgnoreCase("N")) {
            success = taskManagement.deleteUnassignedTask(taskId);
        } else {
            int empId = Integer.parseInt(empIdStr);
            success = taskManagement.deleteTask(empId, taskId);
        }

        if (success) {
            JOptionPane.showMessageDialog(frame, "Task deleted successfully!");
        } else {
            JOptionPane.showMessageDialog(frame, "Error: Task not found!");
        }
    }


    private void modifyTaskStatus() {
        String empIdStr = JOptionPane.showInputDialog("Enter Employee ID:");
        String taskIdStr = JOptionPane.showInputDialog("Enter Task ID:");

        if (empIdStr != null && taskIdStr != null) {
            int empId = Integer.parseInt(empIdStr);
            int taskId = Integer.parseInt(taskIdStr);
            taskManagement.modifyTaskStatus(empId, taskId);
            displayArea.setText("Task status updated!");
        }
    }

    private void viewTaskStatistics() {
        displayArea.setText(Utility.calculateTaskCounts(taskManagement).toString());
    }

    private void filterEmployeesByWorkDuration() {
        displayArea.setText(Utility.filterbyWorkDuration(taskManagement));
    }

    private void viewAllTasks() {
        String result = taskManagement.viewAllTasks();
        displayArea.setText(result);
    }


    private void viewEmployeesAndTasks() {
        String result = taskManagement.viewEmployeesAndTasks();
        displayArea.setText(result);
    }

    private void assignTask() {
        String taskIdStr = JOptionPane.showInputDialog("Enter Task ID:");
        String empIdStr = JOptionPane.showInputDialog("Enter Employee ID:");

        boolean success = taskManagement.assignTaskToEmployee(Integer.parseInt(empIdStr), Integer.parseInt(taskIdStr));

        JOptionPane.showMessageDialog(frame, success ? "Task assigned successfully!" : "Error: Employee ID or Task ID not found!");
    }

}
