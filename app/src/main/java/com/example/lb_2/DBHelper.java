package com.example.lb_2;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;
import java.util.ArrayList;

public class DBHelper extends SQLiteOpenHelper {

    private static final String DB_NAME = "tasks.db";
    private static final int DB_VERSION = 1;

    public DBHelper(Context context) {
        super(context, DB_NAME, null, DB_VERSION);
    }

    // Создание таблицы при первом запуске приложения
    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL("CREATE TABLE tasks (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "title TEXT, " +
                "description TEXT, " +
                "done INTEGER)");
    }

    // Обновление базы данных при изменении версии
    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS tasks");
        onCreate(db);
    }

    // Добавление новой задачи в базу данных
    public void addTask(String title, String description) {
        SQLiteDatabase db = getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put("title", title);
        values.put("description", description);
        values.put("done", 0); // по умолчанию задача не выполнена
        db.insert("tasks", null, values);
        db.close();
    }

    // Получение списка всех задач из базы данных
    public ArrayList<Task> getAllTasks() {
        ArrayList<Task> list = new ArrayList<>();
        SQLiteDatabase db = getReadableDatabase();
        Cursor c = db.rawQuery("SELECT * FROM tasks", null);
        if (c.moveToFirst()) {
            do {
                list.add(new Task(
                        c.getInt(0),       // id
                        c.getString(1),    // title
                        c.getString(2),    // description
                        c.getInt(3) == 1   // done
                ));
            } while (c.moveToNext());
        }
        c.close();
        db.close();
        return list;
    }

    // Получение конкретной задачи по её ID
    public Task getTaskById(int id) {
        SQLiteDatabase db = getReadableDatabase();
        Cursor c = db.rawQuery("SELECT * FROM tasks WHERE id=?", new String[]{String.valueOf(id)});
        Task task = null;
        if (c.moveToFirst()) {
            task = new Task(
                    c.getInt(0),
                    c.getString(1),
                    c.getString(2),
                    c.getInt(3) == 1
            );
        }
        c.close();
        db.close();
        return task;
    }

    // Обновление данных существующей задачи (заголовок, описание, статус)
    public void updateTask(Task task) {
        SQLiteDatabase db = getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put("title", task.getTitle());
        values.put("description", task.getDescription());
        values.put("done", task.isDone() ? 1 : 0);
        db.update("tasks", values, "id=?", new String[]{String.valueOf(task.getId())});
        db.close();
    }

    // Метод для изменения только статуса задачи
    public void updateTaskStatus(int id, boolean done) {
        SQLiteDatabase db = getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put("done", done ? 1 : 0);
        db.update("tasks", values, "id=?", new String[]{String.valueOf(id)});
        db.close();
    }

    // Удаление задачи по ID
    public void deleteTask(int id) {
        SQLiteDatabase db = getWritableDatabase();
        db.delete("tasks", "id=?", new String[]{String.valueOf(id)});
        db.close();
    }
}

