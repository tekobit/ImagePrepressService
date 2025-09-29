package com.zufarov.ImagePrepressService.repositories;

import com.zufarov.ImagePrepressService.models.TaskInfo;
import org.springframework.stereotype.Repository;

import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

@Repository
public class TaskRepository  {
    private final ConcurrentHashMap<String, TaskInfo> tasks = new ConcurrentHashMap<>();
    public TaskInfo findById(String taskId) {
        return tasks.get(taskId);
    }
    public void saveByTaskInfo(TaskInfo taskInfo) {
        tasks.put(taskInfo.getTaskId(), taskInfo);
    }
    public void deleteById(String taskId) {
        tasks.remove(taskId);
    }
    public Set<String> getAllIds() {
        return tasks.keySet();
    }
}
