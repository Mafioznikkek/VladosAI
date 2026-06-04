package com.ggmk.practice.kalenikov.view;

import android.app.AlarmManager;
import android.app.DatePickerDialog;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import com.ggmk.practice.kalenikov.R;
import com.ggmk.practice.kalenikov.data.AppDatabase;
import com.ggmk.practice.kalenikov.model.Task;
import com.ggmk.practice.kalenikov.utils.ReminderReceiver;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.Locale;

/**
 * Экран деталей задачи. Позволяет создавать новые задачи и редактировать существующие.
 */
public class TaskDetailActivity extends AppCompatActivity {

    private EditText etTitle, etDescription;
    private Spinner spinnerPriority;
    private Button btnDeadline, btnSave;
    private long selectedDeadline = 0;
    private int taskId = -1;
    private Task currentTask;
    private final SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy", Locale.getDefault());

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_task_detail);

        initViews();
        checkIntent();
        setupListeners();
    }

    private void initViews() {
        Toolbar toolbar = findViewById(R.id.toolbar_detail);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        toolbar.setNavigationOnClickListener(v -> finish());

        etTitle = findViewById(R.id.et_detail_title);
        etDescription = findViewById(R.id.et_detail_description);
        spinnerPriority = findViewById(R.id.spinner_detail_priority);
        btnDeadline = findViewById(R.id.btn_detail_deadline);
        btnSave = findViewById(R.id.btn_detail_save);
    }

    /**
     * Проверка, открыт ли экран для редактирования существующей задачи.
     */
    private void checkIntent() {
        if (getIntent().hasExtra("TASK_ID")) {
            taskId = getIntent().getIntExtra("TASK_ID", -1);
            new Thread(() -> {
                currentTask = AppDatabase.getInstance(this).taskDao().getTaskById(taskId);
                if (currentTask != null) {
                    runOnUiThread(() -> {
                        etTitle.setText(currentTask.getTitle());
                        etDescription.setText(currentTask.getDescription());
                        spinnerPriority.setSelection(currentTask.getPriority() - 1);
                        selectedDeadline = currentTask.getDeadline();
                        if (selectedDeadline > 0) {
                            btnDeadline.setText(sdf.format(new Date(selectedDeadline)));
                        }
                    });
                }
            }).start();
        }
    }

    private void setupListeners() {
        btnDeadline.setOnClickListener(v -> showDatePicker());
        btnSave.setOnClickListener(v -> saveTask());
    }

    /**
     * Отображение диалога выбора даты дедлайна.
     */
    private void showDatePicker() {
        Calendar calendar = Calendar.getInstance();
        if (selectedDeadline > 0) calendar.setTimeInMillis(selectedDeadline);
        
        new DatePickerDialog(this, (view, year, month, dayOfMonth) -> {
            calendar.set(year, month, dayOfMonth);
            selectedDeadline = calendar.getTimeInMillis();
            btnDeadline.setText(sdf.format(calendar.getTime()));
        }, calendar.get(Calendar.YEAR), calendar.get(Calendar.MONTH), calendar.get(Calendar.DAY_OF_MONTH)).show();
    }

    /**
     * Валидация и сохранение данных задачи в базу данных Room.
     */
    private void saveTask() {
        String title = etTitle.getText().toString().trim();
        String desc = etDescription.getText().toString().trim();
        int priority = spinnerPriority.getSelectedItemPosition() + 1;

        if (title.isEmpty()) {
            Toast.makeText(this, R.string.hint_task_title, Toast.LENGTH_SHORT).show();
            return;
        }

        new Thread(() -> {
            if (currentTask == null) {
                // Создание новой задачи
                currentTask = new Task(0, title, desc, priority, selectedDeadline, 1, false);
                AppDatabase.getInstance(this).taskDao().insert(currentTask);
            } else {
                // Обновление существующей
                currentTask.setTitle(title);
                currentTask.setDescription(desc);
                currentTask.setPriority(priority);
                currentTask.setDeadline(selectedDeadline);
                AppDatabase.getInstance(this).taskDao().update(currentTask);
            }
            
            // Планирование уведомления, если дата в будущем
            if (selectedDeadline > System.currentTimeMillis()) {
                scheduleNotification(title, selectedDeadline);
            }

            runOnUiThread(() -> {
                Toast.makeText(this, R.string.msg_task_added, Toast.LENGTH_SHORT).show();
                finish();
            });
        }).start();
    }

    /**
     * Настройка AlarmManager для напоминания о задаче.
     */
    private void scheduleNotification(String title, long time) {
        Intent intent = new Intent(this, ReminderReceiver.class);
        intent.putExtra("title", title);
        PendingIntent pendingIntent = PendingIntent.getBroadcast(this, (int)time, intent, PendingIntent.FLAG_IMMUTABLE);
        AlarmManager alarmManager = (AlarmManager) getSystemService(Context.ALARM_SERVICE);
        if (alarmManager != null) {
            // Напоминание за 15 минут до срока
            alarmManager.set(AlarmManager.RTC_WAKEUP, time - 900000, pendingIntent);
        }
    }
}
