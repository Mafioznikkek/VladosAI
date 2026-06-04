package com.ggmk.practice.kalenikov.utils;

import com.ggmk.practice.kalenikov.model.Task;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;

public class DataProcessor {

    public static List<Task> filterByName(List<Task> originalList, String query) {
        List<Task> filteredList = new ArrayList<>();
        if (query == null || query.isEmpty()) {
            return new ArrayList<>(originalList);
        }
        
        String lowerCaseQuery = query.toLowerCase();
        for (Task task : originalList) {
            if (task.getTitle().toLowerCase().contains(lowerCaseQuery)) {
                filteredList.add(task);
            }
        }
        return filteredList;
    }

    public static List<Task> sortByPriority(List<Task> originalList) {
        List<Task> sortedList = new ArrayList<>(originalList);
        Collections.sort(sortedList, new Comparator<Task>() {
            @Override
            public int compare(Task t1, Task t2) {
                // High priority (e.g. 1) comes first, or Low priority (e.g. 3) comes first?
                // Usually high priority means lower number in simple systems, 
                // but let's assume higher value is higher priority or just consistent order.
                return Integer.compare(t2.getPriority(), t1.getPriority());
            }
        });
        return sortedList;
    }

    public static List<Task> groupByStatus(List<Task> originalList) {
        List<Task> sortedList = new ArrayList<>(originalList);
        Collections.sort(sortedList, new Comparator<Task>() {
            @Override
            public int compare(Task t1, Task t2) {
                return Boolean.compare(t1.isCompleted(), t2.isCompleted());
            }
        });
        return sortedList;
    }
    
    public static List<Task> sortByDeadline(List<Task> originalList) {
        List<Task> sortedList = new ArrayList<>(originalList);
        Collections.sort(sortedList, new Comparator<Task>() {
            @Override
            public int compare(Task t1, Task t2) {
                return Long.compare(t1.getDeadline(), t2.getDeadline());
            }
        });
        return sortedList;
    }
}
