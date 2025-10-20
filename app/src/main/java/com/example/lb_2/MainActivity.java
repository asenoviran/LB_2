package com.example.lb_2;

import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.widget.*;
import androidx.appcompat.app.AppCompatActivity;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;

public class MainActivity extends AppCompatActivity {

    private ListView listView;
    private EditText etSearch;
    private Button btnAdd, btnSortTitle, btnSortStatus;
    private DBHelper dbHelper;
    private ArrayList<Task> tasks;
    private ArrayList<Task> filteredTasks;
    private ArrayAdapter<String> adapter;
    private ArrayList<String> titles;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        // Инициализация интерфейса, установка обработчиков событий и загрузка задач
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        listView = findViewById(R.id.listViewTasks);
        etSearch = findViewById(R.id.etSearch);
        btnAdd = findViewById(R.id.btnAddTask);
        btnSortTitle = findViewById(R.id.btnSortTitle);
        btnSortStatus = findViewById(R.id.btnSortStatus);
        dbHelper = new DBHelper(this);

        loadTasks();

        // Фильтрация задач при вводе текста в поиск
        etSearch.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override public void afterTextChanged(Editable s) {}
            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                filterTasks(s.toString());
            }
        });

        // Кнопка "Добавить задачу" — открытие AddTaskActivity
        btnAdd.setOnClickListener(v ->
                startActivity(new Intent(MainActivity.this, AddTaskActivity.class))
        );

        // Сортировка по названию
        btnSortTitle.setOnClickListener(v -> {
            Collections.sort(filteredTasks, Comparator.comparing(Task::getTitle, String.CASE_INSENSITIVE_ORDER));
            updateList();
        });

        // Сортировка по статусу (выполнено/не выполнено)
        btnSortStatus.setOnClickListener(v -> {
            Collections.sort(filteredTasks, Comparator.comparing(Task::isDone));
            updateList();
        });

        // Клик по задаче — редактирование
        listView.setOnItemClickListener((parent, view, position, id) -> {
            Task task = filteredTasks.get(position);
            if (task != null) {
                Intent intent = new Intent(MainActivity.this, AddTaskActivity.class);
                intent.putExtra("task_id", task.getId());
                startActivity(intent);
            }
        });

        // Долгий клик по задаче — смена статуса выполнено/не выполнено
        listView.setOnItemLongClickListener((parent, view, position, id) -> {
            Task task = filteredTasks.get(position);
            if (task != null) {
                boolean newStatus = !task.isDone();
                dbHelper.updateTaskStatus(task.getId(), newStatus);
                loadTasks();
            }
            return true;
        });
    }

    // Загружает все задачи из базы и копирует их в filteredTasks
    private void loadTasks() {
        tasks = dbHelper.getAllTasks();
        filteredTasks = new ArrayList<>(tasks);
        updateList();
    }

    // Обновляет отображение списка задач в ListView с префиксом статуса
    private void updateList() {
        titles = new ArrayList<>();
        for (Task t : filteredTasks) {
            String prefix = t.isDone() ? "✅ " : "⬜ ";
            titles.add(prefix + t.getTitle());
        }
        adapter = new ArrayAdapter<>(this, android.R.layout.simple_list_item_1, titles);
        listView.setAdapter(adapter);
    }

    // Фильтрует список задач по введенному тексту в поле поиска
    private void filterTasks(String query) {
        filteredTasks.clear();
        for (Task t : tasks) {
            if (t.getTitle().toLowerCase().contains(query.toLowerCase())) {
                filteredTasks.add(t);
            }
        }
        updateList();
    }

    // Обновляет список задач при возвращении на экран MainActivity
    @Override
    protected void onResume() {
        super.onResume();
        loadTasks();
    }
}


