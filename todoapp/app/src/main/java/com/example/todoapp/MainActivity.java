package com.example.todoapp;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import java.util.ArrayList;
import java.util.List;

public class MainActivity extends AppCompatActivity implements TaskAdapter.OnTaskClickListener {

    private RecyclerView rvTasks;
    private TextView tvEmptyState;
    private FloatingActionButton fabAddTask;
    private Button btnLogout;
    
    private DatabaseHelper dbHelper;
    private TaskAdapter adapter;
    private List<Task> taskList;
    private int userId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        // 1. Get Logged-in User ID from SharedPreferences
        SharedPreferences sharedPref = getSharedPreferences("UserSession", Context.MODE_PRIVATE);
        userId = sharedPref.getInt("userId", -1);

        // Security: If no user is logged in, send them back to Login screen
        if (userId == -1) {
            startActivity(new Intent(MainActivity.this, LoginActivity.class));
            finish();
            return;
        }

        // 2. Initialize UI components and Database
        dbHelper = new DatabaseHelper(this);
        rvTasks = findViewById(R.id.rvTasks);
        tvEmptyState = findViewById(R.id.tvEmptyState);
        fabAddTask = findViewById(R.id.fabAddTask);
        btnLogout = findViewById(R.id.btnLogout);

        // 3. Setup RecyclerView
        taskList = new ArrayList<>();
        rvTasks.setLayoutManager(new LinearLayoutManager(this));
        loadTasks(); // Load data from DB

        // 4. Handle Add Task Button Click
        fabAddTask.setOnClickListener(v -> showAddTaskDialog());

        // 5. Handle Logout Button Click
        btnLogout.setOnClickListener(v -> {
            // Clear the session
            SharedPreferences.Editor editor = sharedPref.edit();
            editor.clear();
            editor.apply();

            Toast.makeText(MainActivity.this, "Logged out", Toast.LENGTH_SHORT).show();
            startActivity(new Intent(MainActivity.this, LoginActivity.class));
            finish();
        });
    }

    // Method to load/refresh tasks from the database
    private void loadTasks() {
        taskList = dbHelper.getAllTasks(userId);
        
        // Show empty message if there are no tasks
        if (taskList.isEmpty()) {
            tvEmptyState.setVisibility(View.VISIBLE);
            rvTasks.setVisibility(View.GONE);
        } else {
            tvEmptyState.setVisibility(View.GONE);
            rvTasks.setVisibility(View.VISIBLE);
        }

        // Set or update the adapter
        adapter = new TaskAdapter(taskList, this);
        rvTasks.setAdapter(adapter);
    }

    // Method to show the pop-up dialog for adding a task
    private void showAddTaskDialog() {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        LayoutInflater inflater = getLayoutInflater();
        View dialogView = inflater.inflate(R.layout.dialog_add_task, null);
        builder.setView(dialogView);

        EditText etName = dialogView.findViewById(R.id.etDialogTaskName);
        EditText etNotes = dialogView.findViewById(R.id.etDialogNotes);
        Button btnCancel = dialogView.findViewById(R.id.btnDialogCancel);
        Button btnAdd = dialogView.findViewById(R.id.btnDialogAdd);

        AlertDialog dialog = builder.create();

        btnAdd.setOnClickListener(v -> {
            String name = etName.getText().toString().trim();
            String notes = etNotes.getText().toString().trim();

            if (name.isEmpty()) {
                Toast.makeText(MainActivity.this, "Task name is required", Toast.LENGTH_SHORT).show();
            } else {
                dbHelper.addTask(userId, name, notes);
                loadTasks(); // Refresh list
                dialog.dismiss();
            }
        });

        btnCancel.setOnClickListener(v -> dialog.dismiss());

        dialog.show();
    }

    // Handlers for clicks inside the RecyclerView (from TaskAdapter)
    @Override
    public void onTaskCheckChanged(Task task, boolean isChecked) {
        dbHelper.updateTaskStatus(task.getId(), isChecked ? 1 : 0);
        // We don't need to refresh the whole list here because the adapter handles the UI
    }

    @Override
    public void onDeleteClick(Task task) {
        dbHelper.deleteTask(task.getId());
        loadTasks(); // Refresh list
        Toast.makeText(this, "Task deleted", Toast.LENGTH_SHORT).show();
    }
}