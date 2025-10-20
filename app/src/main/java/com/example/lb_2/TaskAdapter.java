package com.example.lb_2;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.*;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;

public class TaskAdapter extends BaseAdapter {

    private Context context;
    private ArrayList<Task> tasks;
    private ArrayList<Task> filteredTasks; // Для поиска
    private DBHelper dbHelper;

    public TaskAdapter(Context context, ArrayList<Task> tasks, DBHelper dbHelper) {
        this.context = context;
        this.tasks = tasks;
        this.filteredTasks = new ArrayList<>(tasks); // копия для фильтрации
        this.dbHelper = dbHelper;
    }

    // Возвращает количество элементов для ListView
    @Override
    public int getCount() {
        return filteredTasks.size();
    }

    // Возвращает элемент Task по позиции
    @Override
    public Object getItem(int position) {
        return filteredTasks.get(position);
    }

    // Возвращает ID задачи
    @Override
    public long getItemId(int position) {
        return filteredTasks.get(position).getId();
    }

    // Создает или обновляет View для каждой задачи в ListView
    @Override
    public View getView(int position, View convertView, ViewGroup parent) {
        ViewHolder holder;

        if (convertView == null) {
            convertView = LayoutInflater.from(context).inflate(R.layout.item_task, parent, false);
            holder = new ViewHolder();
            holder.tvTitle = convertView.findViewById(R.id.tvTitle);
            holder.cbCompleted = convertView.findViewById(R.id.cbCompleted);
            convertView.setTag(holder);
        } else {
            holder = (ViewHolder) convertView.getTag();
        }

        Task task = filteredTasks.get(position);
        holder.tvTitle.setText(task.getTitle());
        holder.cbCompleted.setChecked(task.isCompleted());

        // Обработчик изменения статуса задачи через CheckBox
        holder.cbCompleted.setOnCheckedChangeListener((buttonView, isChecked) -> {
            task.setCompleted(isChecked);
            dbHelper.updateTaskStatus(task.getId(), isChecked);
        });

        // Обработчик долгого нажатия для удаления задачи
        convertView.setOnLongClickListener(v -> {
            dbHelper.deleteTask(task.getId());
            filteredTasks.remove(position);
            tasks.remove(task);
            notifyDataSetChanged();
            Toast.makeText(context, "Задача удалена", Toast.LENGTH_SHORT).show();
            return true;
        });

        return convertView;
    }

    // Класс ViewHolder для оптимизации ListView
    static class ViewHolder {
        TextView tvTitle;
        CheckBox cbCompleted;
    }

    // Метод фильтрации задач по введенному тексту
    public void filter(String text) {
        text = text.toLowerCase();
        filteredTasks.clear();
        if (text.isEmpty()) {
            filteredTasks.addAll(tasks);
        } else {
            for (Task task : tasks) {
                if (task.getTitle().toLowerCase().contains(text)) {
                    filteredTasks.add(task);
                }
            }
        }
        notifyDataSetChanged();
    }

    // Сортировка задач по заголовку
    public void sortByTitle() {
        Collections.sort(filteredTasks, Comparator.comparing(Task::getTitle));
        notifyDataSetChanged();
    }

    // Сортировка задач по статусу выполнения
    public void sortByStatus() {
        Collections.sort(filteredTasks, (t1, t2) -> Boolean.compare(t1.isCompleted(), t2.isCompleted()));
        notifyDataSetChanged();
    }
}

