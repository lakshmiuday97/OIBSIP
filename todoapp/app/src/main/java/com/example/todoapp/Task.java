package com.example.todoapp;

public class Task {
    private int id;
    private String taskName;
    private String notes;
    private int isCompleted; // 0 for false, 1 for true (SQLite doesn't have Boolean)

    // Constructor: Used to create a new Task object
    public Task(int id, String taskName, String notes, int isCompleted) {
        this.id = id;
        this.taskName = taskName;
        this.notes = notes;
        this.isCompleted = isCompleted;
    }

    // Getters: Used to "get" the information from a task
    public int getId() { return id; }
    public String getTaskName() { return taskName; }
    public String getNotes() { return notes; }
    public int getIsCompleted() { return isCompleted; }

    // Setters: Used to "change" the information (e.g., mark as completed)
    public void setIsCompleted(int isCompleted) { this.isCompleted = isCompleted; }
}