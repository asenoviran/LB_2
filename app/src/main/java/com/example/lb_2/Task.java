package com.example.lb_2;

public class Task {
    private int id;
    private String title;
    private String description;
    private boolean isDone;
    private boolean completed;

    // Конструктор: создаёт объект задачи с переданными параметрами
    public Task(int id, String title, String description, boolean isDone) {
        this.id = id;
        this.title = title;
        this.description = description;
        this.isDone = isDone;
    }

    public int getId() { return id; }
    public String getTitle() { return title; }
    public String getDescription() { return description; }
    public boolean isDone() { return isDone; }

    public boolean isCompleted() {
        return completed; // возвращаем текущее состояние
    }

    public void setCompleted(boolean completed) {
        this.completed = completed; // сохраняем новое состояние
    }
}

