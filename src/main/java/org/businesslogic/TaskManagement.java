package org.businesslogic;
import org.datamodel.ComplexTask;
import org.datamodel.Employee;
import org.datamodel.SimpleTask;
import org.datamodel.Task;
import org.dataacces.DataPersistence;
import javax.swing.*;
import java.awt.*;
import java.io.Serializable;
import java.util.HashMap;
import java.util.List;
import java.util.ArrayList;
import java.util.Map;

public class TaskManagement implements Serializable {
    private static final long serialVersionUID = 1L;
    private HashMap<Employee, List<Task>> mapt;
    private List<Task> unassignedTasks;
    public TaskManagement() {
        TaskManagement loadedData = DataPersistence.loadData();
        if (loadedData != null) {
            this.mapt = loadedData.getEmployeeTasks();
            this.unassignedTasks = loadedData.getUnassignedTasks();
        } else {
            this.mapt = new HashMap<>();
            this.unassignedTasks = new ArrayList<>();
        }
    }
    public HashMap<Employee, List<Task>> getEmployeeTasks() {
        return mapt;
    }
    public List<Task> getUnassignedTasks() {
        return unassignedTasks;
    }
    public boolean assignTaskToEmployee(int idEmployee, int taskId) {
        Task taskToAssign = null;
        for (Task t : unassignedTasks) {
            if (t.getIdTask() == taskId) {
                taskToAssign = t;
                break;
            }
        }
        if (taskToAssign == null) {
            System.out.println("Error: Task ID not found or already assigned!");
            return false;
        }
        Employee assignedEmployee = null;
        for (Employee e : mapt.keySet()) {
            if (e.getIdEmployee() == idEmployee) {
                assignedEmployee = e;
                break;
            }
        }
        if (assignedEmployee == null) {
            System.out.println("Error: Employee ID not found!");
            return false;
        }
        mapt.get(assignedEmployee).add(taskToAssign);
        unassignedTasks.remove(taskToAssign);
        DataPersistence.saveData(this);
        return true;
    }
    public void addUnassignedTask(Task task) {
        for (Task t : getAllTasks()) {
            if (t.getIdTask() == task.getIdTask()) {
                System.out.println("Error: Task ID already exists!");
                return;
            }
        }
        task.statusTask = "Uncompleted";
        unassignedTasks.add(task);
        DataPersistence.saveData(this);
    }
    public int calculateWorkDuration(int idEmployee) {
        int d = 0;
        for (Employee e : mapt.keySet()) {
            if (e.getIdEmployee() == idEmployee) {
                List<Task> tasks = mapt.getOrDefault(e, new ArrayList<>());
                for (Task t : tasks) {
                    if ("Completed".equals(t.getStatusTask())) {
                        d += t.estimateDuration();
                    }
                }
                return d;
            }
        }
        return d;
    }
    public void addEmployee(Employee e) {
        if (!mapt.containsKey(e)) {
            mapt.put(e, new ArrayList<>());
            DataPersistence.saveData(this);
        }
    }
    public void modifyTaskStatus(int idEmployee, int idTask) {
        Employee selectedEmployee = null;
        for (Employee e : mapt.keySet()) {
            if (e.getIdEmployee() == idEmployee) {
                selectedEmployee = e;
                break;
            }
        }
        if (selectedEmployee == null) {
            JOptionPane.showMessageDialog(null, "Error: Employee ID not found!");
            return;
        }
        List<Task> tasks = mapt.get(selectedEmployee);
        if (tasks == null || tasks.isEmpty()) {
            JOptionPane.showMessageDialog(null, "This employee has no tasks assigned.");
            return;
        }
        Task selectedTask = null;
        for (Task t : tasks) {
            if (t.getIdTask() == idTask) {
                selectedTask = t;
                break;
            }
        }
        if (selectedTask == null) {
            JOptionPane.showMessageDialog(null, "Error: Task ID not found for this employee!");
            return;
        }
        if (selectedTask instanceof SimpleTask) {
            selectedTask.statusTask = selectedTask.getStatusTask().equals("Completed") ? "Uncompleted" : "Completed";
            JOptionPane.showMessageDialog(null, "Task status updated successfully!");
            DataPersistence.saveData(this);
            return;
        }
        if (selectedTask instanceof ComplexTask) {
            ComplexTask complexTask = (ComplexTask) selectedTask;
            List<Task> subTasks = complexTask.getSubTask();
            if (subTasks.isEmpty()) {
                JOptionPane.showMessageDialog(null, "This ComplexTask has no subtasks!");
                return;
            }
            JPanel panel = new JPanel();
            panel.setLayout(new GridLayout(subTasks.size(), 1));
            List<JCheckBox> checkBoxes = new ArrayList<>();
            for (Task subTask : subTasks) {
                JCheckBox checkBox = new JCheckBox(
                        "SubTask: " + subTask.getStatusTask(),
                        subTask.getStatusTask().equals("Completed")
                );
                checkBoxes.add(checkBox);
                panel.add(checkBox);
            }
            int result = JOptionPane.showConfirmDialog(
                    null, panel, "Select SubTasks to Modify", JOptionPane.OK_CANCEL_OPTION
            );
            if (result != JOptionPane.OK_OPTION) return;
            for (int i = 0; i < subTasks.size(); i++) {
                Task subTask = subTasks.get(i);
                JCheckBox checkBox = checkBoxes.get(i);
                if (checkBox.isSelected()) {
                    subTask.statusTask = "Completed";
                } else {
                    subTask.statusTask = "Uncompleted";
                }
            }
            boolean allCompleted = true;
            for (Task subTask : subTasks) {
                if (!subTask.getStatusTask().equals("Completed")) {
                    allCompleted = false;
                    break;
                }
            }
            if (allCompleted) {
                selectedTask.statusTask = "Completed";
            } else {
                selectedTask.statusTask = "Uncompleted";
            }
            JOptionPane.showMessageDialog(null, "SubTask statuses updated successfully!");
            DataPersistence.saveData(this);
        }
    }
    public boolean deleteTask(int idEmployee, int idTask) {
        for (Employee e : mapt.keySet()) {
            if (e.getIdEmployee() == idEmployee) {
                List<Task> tasks = mapt.get(e);
                if (tasks != null) {
                    for (Task t : tasks) {
                        if (t.getIdTask() == idTask) {
                            tasks.remove(t);
                            DataPersistence.saveData(this);
                            return true;
                        }
                    }
                }
            }
        }
        return false;
    }
    public boolean deleteUnassignedTask(int taskId) {
        for (Task t : unassignedTasks) {
            if (t.getIdTask() == taskId) {
                unassignedTasks.remove(t);
                DataPersistence.saveData(this);
                return true;
            }
        }
        return false;
    }
    public List<Task> getAllTasks() {
        List<Task> allTasks = new ArrayList<>(unassignedTasks);
        for (List<Task> tasks : mapt.values()) {
            allTasks.addAll(tasks);
        }
        return allTasks;
    }
    public String viewAllTasks() {
        String output = "All Tasks:\n";
        if (!unassignedTasks.isEmpty()) {
            output += "Unassigned Tasks:\n";
            for (Task t : unassignedTasks) {
                output += "  - Task ID: " + t.getIdTask() +
                        ", Type: " + (t instanceof ComplexTask ? "ComplexTask" : "SimpleTask") +
                        ", Status: " + t.getStatusTask();
                if (t instanceof SimpleTask) {
                    SimpleTask simpleTask = (SimpleTask) t;
                    output += ", Start Hour: " + simpleTask.getStartHour() +
                            ", End Hour: " + simpleTask.getEndHour();
                }
                output += "\n";
            }
        } else {
            output += "(No unassigned tasks found)\n";
        }
        output += "Assigned Tasks:\n";
        boolean hasAssignedTasks = false;
        for (Map.Entry<Employee, List<Task>> entry : mapt.entrySet()) {
            List<Task> tasks = entry.getValue();
            if (!tasks.isEmpty()) {
                hasAssignedTasks = true;
                for (Task t : tasks) {
                    output += "  - Task ID: " + t.getIdTask() +
                            ", Assigned to: " + entry.getKey().getName() +
                            ", Type: " + (t instanceof ComplexTask ? "ComplexTask" : "SimpleTask") +
                            ", Status: " + t.getStatusTask();
                    if (t instanceof SimpleTask) {
                        SimpleTask simpleTask = (SimpleTask) t;
                        output += ", Start Hour: " + simpleTask.getStartHour() +
                                ", End Hour: " + simpleTask.getEndHour();
                    }
                    output += "\n";
                }
            }
        }
        if (!hasAssignedTasks) {
            output += "(No assigned tasks found)\n";
        }
        return output;
    }
    public String viewEmployeesAndTasks() {
        String output = "Employees & Assigned Tasks:\n";
        for (Map.Entry<Employee, List<Task>> entry : mapt.entrySet()) {
            Employee e = entry.getKey();
            List<Task> tasks = entry.getValue();
            output += " Employee: " + e.getName() + " (ID: " + e.getIdEmployee() + ")\n";
            if (tasks.isEmpty()) {
                output += "  (No tasks assigned)\n";
            } else {
                for (Task t : tasks) {
                    output += "  - Task ID: " + t.getIdTask() +
                            ", Type: " + (t instanceof ComplexTask ? "ComplexTask" : "SimpleTask") +
                            ", Status: " + t.getStatusTask() + "\n";
                }
            }
        }
        return output;
    }
    public void deleteEmployee(int idEmployee) {
        Employee employeeToRemove = null;
        for (Employee e : mapt.keySet()) {
            if (e.getIdEmployee() == idEmployee) {
                employeeToRemove = e;
                break;
            }
        }
        if (employeeToRemove == null) {
            JOptionPane.showMessageDialog(null, "Error: Employee ID not found!");
            return;
        }
        List<Task> tasks = mapt.get(employeeToRemove);
        if (tasks != null) {
            List<Task> tasksToReassign = new ArrayList<>();
            for (Task t : tasks) {
                if (t.getStatusTask().equals("Completed")) {
                    continue;
                } else {
                    tasksToReassign.add(t);
                }
            }
            unassignedTasks.addAll(tasksToReassign);
        }
        mapt.remove(employeeToRemove);
        DataPersistence.saveData(this);
        JOptionPane.showMessageDialog(null, "Employee deleted successfully!");
    }
}
