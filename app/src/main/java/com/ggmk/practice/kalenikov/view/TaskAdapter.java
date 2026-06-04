package com.ggmk.practice.kalenikov.view;

import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.CheckBox;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;
import com.ggmk.practice.kalenikov.R;
import com.ggmk.practice.kalenikov.model.Task;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class TaskAdapter extends RecyclerView.Adapter<TaskAdapter.TaskViewHolder> {

    private List<Task> taskList = new ArrayList<>();
    private final OnTaskClickListener listener;
    private OnTaskLongClickListener longClickListener;

    public interface OnTaskClickListener {
        void onTaskClick(Task task);
    }

    public interface OnTaskLongClickListener {
        boolean onTaskLongClick(Task task);
    }

    public TaskAdapter(OnTaskClickListener listener) {
        this.listener = listener;
    }

    public void setOnTaskLongClickListener(OnTaskLongClickListener longClickListener) {
        this.longClickListener = longClickListener;
    }

    public void updateData(List<Task> newTasks) {
        this.taskList = new ArrayList<>(newTasks);
        notifyDataSetChanged();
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
        holder.bind(task, listener, longClickListener);
    }

    @Override
    public int getItemCount() {
        return taskList.size();
    }

    static class TaskViewHolder extends RecyclerView.ViewHolder {
        private final CheckBox cbCompleted;
        private final TextView tvTitle;
        private final TextView tvDescription;
        private final TextView tvDeadline;
        private final TextView tvCategory;
        private final View vPriority;
        private final SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy", Locale.getDefault());

        public TaskViewHolder(@NonNull View itemView) {
            super(itemView);
            cbCompleted = itemView.findViewById(R.id.cb_completed);
            tvTitle = itemView.findViewById(R.id.tv_task_title);
            tvDescription = itemView.findViewById(R.id.tv_task_description);
            tvDeadline = itemView.findViewById(R.id.tv_deadline);
            tvCategory = itemView.findViewById(R.id.tv_category);
            vPriority = itemView.findViewById(R.id.v_priority_indicator);
        }

        public void bind(final Task task, final OnTaskClickListener listener, final OnTaskLongClickListener longClickListener) {
            tvTitle.setText(task.getTitle());
            tvDescription.setText(task.getDescription());
            
            if (task.getDeadline() > 0) {
                tvDeadline.setText(sdf.format(new Date(task.getDeadline())));
                if (task.getDeadline() < System.currentTimeMillis() && !task.isCompleted()) {
                    tvDeadline.setTextColor(Color.RED);
                    tvDeadline.setText(tvDeadline.getText() + " (" + itemView.getContext().getString(R.string.overdue_label) + ")");
                } else {
                    tvDeadline.setTextColor(Color.GRAY);
                }
            } else {
                tvDeadline.setText("");
            }

            cbCompleted.setChecked(task.isCompleted());
            
            // Priority color logic
            int color;
            switch (task.getPriority()) {
                case 3: color = R.color.priority_high; break;
                case 2: color = R.color.priority_medium; break;
                default: color = R.color.priority_low; break;
            }
            vPriority.setBackgroundColor(ContextCompat.getColor(itemView.getContext(), color));

            itemView.setOnClickListener(v -> {
                if (listener != null) listener.onTaskClick(task);
            });

            itemView.setOnLongClickListener(v -> {
                if (longClickListener != null) return longClickListener.onTaskLongClick(task);
                return false;
            });
        }
    }
}
