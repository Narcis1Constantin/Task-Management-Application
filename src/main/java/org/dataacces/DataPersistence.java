package org.dataacces;

import org.businesslogic.TaskManagement;
import java.io.*;

public class DataPersistence {
    private static final String FILE_NAME = "TaskManagement.txt";

    public static void saveData(TaskManagement data) {
        try (ObjectOutputStream out = new ObjectOutputStream(new FileOutputStream(FILE_NAME))) {
            out.writeObject(data);
            System.out.println("Data saved successfully.");
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public static TaskManagement loadData() {
        File file = new File(FILE_NAME);
        if (!file.exists()) {
            System.out.println("No existing data found. Creating a new TaskManagement instance.");
            return null;
        }

        try (ObjectInputStream in = new ObjectInputStream(new FileInputStream(FILE_NAME))) {
            return (TaskManagement) in.readObject();
        } catch (IOException | ClassNotFoundException e) {
            e.printStackTrace();
            return null;
        }
    }
}
