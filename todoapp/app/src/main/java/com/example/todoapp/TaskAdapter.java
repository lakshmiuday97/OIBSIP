package com.example.todoapp;

import android.graphics.Paint;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.CheckBox;
import android.widget.ImageButton;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import java.util.List;

public class TaskAdapter extends RecyclerView.Adapter<TaskAdapter.TaskViewHolder> {

    private List<Task> taskList;
    private OnTaskClickListener listener;

    // Interface to handle clicks in MainActivity
    public interface OnTaskClickListener {
        void onTaskCheckChanged(Task task, boolean isChecked);
        void onDeleteClick(Task task);
    }

    public TaskAdapter(List<Task> taskList, OnTaskClickListener listener) {
        this.taskList = taskList;
        this.listener = listener;
    }

    @NonNull
    @Override
    public TaskViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_task, parent, false);
        return new TaskViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull TaskViewHolder holder, int position) {
        Task task = taskList.get(position);
        holder.cbTask.setText(task.getTaskName());
        holder.tvNotes.setText(task.getNotes());
        
        // Set CheckBox state
        holder.cbTask.setChecked(task.getIsCompleted() == 1);

        // Apply strikethrough if completed
        updateStrikethrough(holder.cbTask, task.getIsCompleted() == 1);

        // Handle CheckBox clicks
        holder.cbTask.setOnClickListener(v -> {
            boolean isChecked = holder.cbTask.isChecked();
            updateStrikethrough(holder.cbTask, isChecked);
            listener.onTaskCheckChanged(task, isChecked);
        });

        // Handle Delete clicks
        holder.btnDelete.setOnClickListener(v -> {
            listener.onDeleteClick(task);
        });
    }

    private void updateStrikethrough(CheckBox cb, boolean isChecked) {
        if (isChecked) {
            cb.setPaintFlags(cb.getPaintFlags() | Paint.STRIKE_THRU_TEXT_FLAG);
        } else {
            cb.setPaintFlags(cb.getPaintFlags() & (~Paint.STRIKE_THRU_TEXT_FLAG));
        }
    }

    @Override
    public int getItemCount() {
        return taskList.size();
    }

    public static class TaskViewHolder extends RecyclerView.ViewHolder {
        CheckBox cbTask;
        TextView tvNotes;
        ImageButton btnDelete;

        public TaskViewHolder(@NonNull View itemView) {
            super(itemView);
            cbTask = itemView.findViewById(R.id.cbTask);
            tvNotes = itemView.findViewById(R.id.tvNotes);
            btnDelete = itemView.findViewById(R.id.btnDelete);
        }
    }
}