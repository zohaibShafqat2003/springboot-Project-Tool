package com.example.backend.service;

import com.example.backend.dto.request.CreateTaskRequest;
import com.example.backend.dto.request.TaskFilterRequest;
import com.example.backend.dto.request.UpdateTaskRequest;
import com.example.backend.dto.response.PagedResponse;
import com.example.backend.dto.response.TaskDto;

public interface TaskService {
    TaskDto createTask(CreateTaskRequest request);
    TaskDto updateTask(Long id, UpdateTaskRequest request);
    void deleteTask(Long id);
    TaskDto getTaskById(Long id);
    PagedResponse<TaskDto> listTasks(TaskFilterRequest filter);
    TaskDto updateTaskStatus(Long id, String status);
}