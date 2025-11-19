package org.businesslogic;

import org.datamodel.Employee;
import org.datamodel.Task;
import java.util.*;

public class Utility {

    public static String filterbyWorkDuration(TaskManagement taskManagement) {
        Map<Employee, Integer> workDurations = new HashMap<>();
        StringBuilder output = new StringBuilder();

        for (Employee e : taskManagement.getEmployeeTasks().keySet()) {
            int duration = taskManagement.calculateWorkDuration(e.getIdEmployee());
            if (duration > 40) {
                workDurations.put(e, duration);
            }
        }

        if (workDurations.isEmpty()) {
            return "No employees worked more than 40 hours.";
        }

        workDurations.entrySet().stream()
                .sorted(Map.Entry.comparingByValue())
                .forEach(entry -> output.append(entry.getKey().getName())
                        .append(" - ")
                        .append(entry.getValue())
                        .append(" hours\n"));

        return output.toString();
    }


    public static Map<String, Map<String, Integer>> calculateTaskCounts(TaskManagement taskManagement) {
        Map<String, Map<String, Integer>> employeeTaskCounts = new HashMap<>();

        for (Employee e : taskManagement.getEmployeeTasks().keySet()) {
            List<Task> tasks = taskManagement.getEmployeeTasks().getOrDefault(e, new ArrayList<>());
            int completedCount = 0;
            int uncompletedCount = 0;

            for (Task t : tasks) {
                if ("Completed".equals(t.getStatusTask())) {
                    completedCount++;
                } else {
                    uncompletedCount++;
                }
            }
            Map<String, Integer> taskCountMap = new HashMap<>();
            taskCountMap.put("Completed", completedCount);
            taskCountMap.put("Uncompleted", uncompletedCount);

            employeeTaskCounts.put(e.getName(), taskCountMap);
        }

        return employeeTaskCounts;
    }
}
