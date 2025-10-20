package com.example.lb_2;

import androidx.appcompat.app.AppCompatActivity;
import android.os.Bundle;
import android.widget.*;
import android.content.Intent;

public class AddTaskActivity extends AppCompatActivity {

    private EditText etTitle, etDescription;
    private Button btnSaveTask, btnListTasks;
    private DBHelper dbHelper;
    private int taskId = -1; // хранит ID редактируемой задачи, -1 = новая задача

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        // Инициализация интерфейса, проверка, редактируем ли задачу, установка обработчиков
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_task);

        etTitle = findViewById(R.id.etTitle);
        etDescription = findViewById(R.id.etDescription);
        btnSaveTask = findViewById(R.id.btnSaveTask);
        btnListTasks = findViewById(R.id.btnListTasks);

        dbHelper = new DBHelper(this);

        // Проверка, передан ли ID задачи для редактирования
        Intent intent = getIntent();
        taskId = intent.getIntExtra("task_id", -1);

        if (taskId != -1) {
            // Режим редактирования — загружаем данные задачи
            Task existingTask = dbHelper.getTaskById(taskId);
            if (existingTask != null) {
                etTitle.setText(existingTask.getTitle());
                etDescription.setText(existingTask.getDescription());
                btnSaveTask.setText("Сохранить изменения");
            } else {
                // Если задача не найдена, показываем сообщение и закрываем Activity
                Toast.makeText(this, "Задача не найдена", Toast.LENGTH_SHORT).show();
                finish();
            }
        }

        // Кнопка "Сохранить" — добавление новой или обновление существующей задачи
        btnSaveTask.setOnClickListener(v -> {
            String title = etTitle.getText().toString().trim();
            String description = etDescription.getText().toString().trim();

            if (title.isEmpty()) {
                Toast.makeText(this, "Введите заголовок", Toast.LENGTH_SHORT).show();
                return;
            }

            if (taskId == -1) {
                // Добавляем новую задачу
                dbHelper.addTask(title, description);
                Toast.makeText(this, "Задача добавлена", Toast.LENGTH_SHORT).show();
            } else {
                // Обновляем существующую задачу
                Task updatedTask = new Task(taskId, title, description, false);
                dbHelper.updateTask(updatedTask);
                Toast.makeText(this, "Изменения сохранены", Toast.LENGTH_SHORT).show();
            }

            // Возврат к списку задач
            startActivity(new Intent(AddTaskActivity.this, MainActivity.class));
            finish();
        });

        // Кнопка "Список задач" — возвращение на главный экран без изменений
        btnListTasks.setOnClickListener(v -> {
            startActivity(new Intent(AddTaskActivity.this, MainActivity.class));
            finish();
        });
    }
}


