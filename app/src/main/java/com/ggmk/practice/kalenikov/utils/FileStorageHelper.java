package com.ggmk.practice.kalenikov.utils;

import android.content.Context;
import com.ggmk.practice.kalenikov.model.Task;
import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.util.ArrayList;
import java.util.List;

public class FileStorageHelper {

    private static final String DELIMITER = ";";

    public static boolean saveTasksToFile(Context context, String fileName, List<Task> tasks) {
        try (FileOutputStream fos = context.openFileOutput(fileName, Context.MODE_PRIVATE);
             BufferedWriter writer = new BufferedWriter(new OutputStreamWriter(fos))) {
            
            for (Task task : tasks) {
                String line = task.getId() + DELIMITER +
                        task.getTitle() + DELIMITER +
                        task.getDescription() + DELIMITER +
                        task.getPriority() + DELIMITER +
                        task.getDeadline() + DELIMITER +
                        task.getCategoryId() + DELIMITER +
                        task.isCompleted();
                writer.write(line);
                writer.newLine();
            }
            return true;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    public static List<Task> readTasksFromFile(Context context, String fileName) {
        List<Task> tasks = new ArrayList<>();
        try (FileInputStream fis = context.openFileInput(fileName);
             BufferedReader reader = new BufferedReader(new InputStreamReader(fis))) {
            
            String line;
            while ((line = reader.readLine()) != null) {
                String[] parts = line.split(DELIMITER);
                if (parts.length >= 7) {
                    Task task = new Task();
                    task.setId(Integer.parseInt(parts[0]));
                    task.setTitle(parts[1]);
                    task.setDescription(parts[2]);
                    task.setPriority(Integer.parseInt(parts[3]));
                    task.setDeadline(Long.parseLong(parts[4]));
                    task.setCategoryId(Integer.parseInt(parts[5]));
                    task.setCompleted(Boolean.parseBoolean(parts[6]));
                    tasks.add(task);
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return tasks;
    }
}
