package com.ggmk.practice.kalenikov.view;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.ContextMenu;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.app.AppCompatDelegate;
import androidx.appcompat.widget.PopupMenu;
import androidx.appcompat.widget.Toolbar;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.ggmk.practice.kalenikov.R;
import com.ggmk.practice.kalenikov.data.AppDatabase;
import com.ggmk.practice.kalenikov.data.DataService;
import com.ggmk.practice.kalenikov.model.Task;
import com.ggmk.practice.kalenikov.utils.DataProcessor;
import com.ggmk.practice.kalenikov.utils.FileStorageHelper;
import com.ggmk.practice.kalenikov.utils.SettingsManager;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import android.widget.Button;
import java.util.ArrayList;
import java.util.List;

/**
 * Главный экран приложения. Отображает список задач и обеспечивает управление ими.
 */
public class MainActivity extends AppCompatActivity implements TaskAdapter.OnTaskClickListener {

    private RecyclerView recyclerTasks;
    private FloatingActionButton fabAddTask;
    private Button btnStartService, btnStopService, btnExportFile, btnImportFile;
    private EditText etSearch;
    private TextView tvEmpty;
    private TaskAdapter adapter;
    private boolean isLinearLayout = true;
    private List<Task> originalTaskList = new ArrayList<>();
    private Task selectedTask;
    private MenuItem syncMenuItem;

    // Приемник для обновления статуса синхронизации в реальном времени
    private final BroadcastReceiver syncReceiver = new BroadcastReceiver() {
        @Override
        public void onReceive(Context context, Intent intent) {
            String status = intent.getStringExtra(DataService.STATUS_EXTRA);
            updateSyncIcon(status);
        }
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        // Установка темы на основе настроек пользователя до отрисовки интерфейса
        if (SettingsManager.getInstance(this).isNightMode()) {
            AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_YES);
        } else {
            AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_NO);
        }

        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        setupToolbar();
        initViews();
        setupRecyclerView();
        setupListeners();
        observeDatabase();
        
        registerForContextMenu(recyclerTasks);
        
        // Регистрация приемника для статуса синхронизации
        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.TIRAMISU) {
            registerReceiver(syncReceiver, new IntentFilter(DataService.SYNC_STATUS_ACTION), Context.RECEIVER_EXPORTED);
        } else {
            registerReceiver(syncReceiver, new IntentFilter(DataService.SYNC_STATUS_ACTION));
        }
    }

    private void setupToolbar() {
        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
    }

    private void initViews() {
        recyclerTasks = findViewById(R.id.recycler_tasks);
        fabAddTask = findViewById(R.id.fab_add_task);
        tvEmpty = findViewById(R.id.tv_empty);
        btnStartService = findViewById(R.id.btn_start_service);
        btnStopService = findViewById(R.id.btn_stop_service);
        btnExportFile = findViewById(R.id.btn_export_file);
        btnImportFile = findViewById(R.id.btn_import_file);
        etSearch = findViewById(R.id.et_search);
    }

    private void setupRecyclerView() {
        adapter = new TaskAdapter(this);
        recyclerTasks.setLayoutManager(new LinearLayoutManager(this));
        recyclerTasks.setAdapter(adapter);
        adapter.setOnTaskLongClickListener(task -> {
            selectedTask = task;
            return false;
        });
    }

    /**
     * Подписка на изменения в базе данных Room.
     */
    private void observeDatabase() {
        AppDatabase.getInstance(this).taskDao().getAllTasks().observe(this, tasks -> {
            originalTaskList = tasks;
            adapter.updateData(tasks);
            updateEmptyState(tasks.isEmpty());
        });
    }

    private void setupListeners() {
        // Переход на экран добавления задачи
        fabAddTask.setOnClickListener(v -> startActivity(new Intent(this, TaskDetailActivity.class)));

        // Управление фоновой службой синхронизации
        btnStartService.setOnClickListener(v -> {
            startService(new Intent(this, DataService.class));
            Toast.makeText(this, R.string.msg_sync_started, Toast.LENGTH_SHORT).show();
        });
        
        btnStopService.setOnClickListener(v -> {
            stopService(new Intent(this, DataService.class));
            Toast.makeText(this, R.string.msg_sync_stopped, Toast.LENGTH_SHORT).show();
        });

        btnExportFile.setOnClickListener(v -> exportTasks());
        btnImportFile.setOnClickListener(v -> importTasks());

        // Поиск по названию задачи в реальном времени
        etSearch.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                adapter.updateData(DataProcessor.filterByName(originalTaskList, s.toString()));
            }
            @Override
            public void afterTextChanged(Editable s) {}
        });
    }

    /**
     * Экспорт текущего списка задач во внутреннее хранилище.
     */
    private void exportTasks() {
        new Thread(() -> {
            boolean success = FileStorageHelper.saveTasksToFile(this, "tasks_backup.txt", originalTaskList);
            runOnUiThread(() -> Toast.makeText(this, success ? R.string.msg_export_success : R.string.msg_export_error, Toast.LENGTH_SHORT).show());
        }).start();
    }

    /**
     * Импорт списка задач из текстового файла.
     */
    private void importTasks() {
        new Thread(() -> {
            List<Task> imported = FileStorageHelper.readTasksFromFile(this, "tasks_backup.txt");
            if (!imported.isEmpty()) {
                for (Task t : imported) AppDatabase.getInstance(this).taskDao().insert(t);
                runOnUiThread(() -> Toast.makeText(this, R.string.msg_import_success, Toast.LENGTH_SHORT).show());
            } else {
                runOnUiThread(() -> Toast.makeText(this, R.string.msg_import_error, Toast.LENGTH_SHORT).show());
            }
        }).start();
    }

    /**
     * Обновление иконки статуса синхронизации в Toolbar.
     */
    private void updateSyncIcon(String status) {
        if (syncMenuItem == null) return;
        switch (status) {
            case "processing":
                syncMenuItem.setIcon(android.R.drawable.stat_notify_sync_noanim);
                syncMenuItem.setTitle(R.string.sync_status_process);
                break;
            case "synced":
                syncMenuItem.setIcon(android.R.drawable.stat_sys_download_done);
                syncMenuItem.setTitle(R.string.sync_status_synced);
                break;
            case "error":
                syncMenuItem.setIcon(android.R.drawable.stat_notify_error);
                syncMenuItem.setTitle(R.string.sync_status_error);
                break;
        }
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.menu_main, menu);
        syncMenuItem = menu.findItem(R.id.action_sync_indicator);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        int id = item.getItemId();
        if (id == R.id.action_toggle_layout) {
            isLinearLayout = !isLinearLayout;
            recyclerTasks.setLayoutManager(isLinearLayout ? new LinearLayoutManager(this) : new GridLayoutManager(this, 2));
            return true;
        } else if (id == R.id.action_sort) {
            showSortPopup(findViewById(R.id.action_sort));
            return true;
        } else if (id == R.id.action_profile) {
            startActivity(new Intent(this, ProfileActivity.class));
            return true;
        } else if (id == R.id.action_about) {
            showAboutDialog();
            return true;
        } else if (id == R.id.action_settings) {
            startActivity(new Intent(this, SettingsActivity.class));
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    /**
     * Отображение диалога с информацией о приложении и версии.
     */
    private void showAboutDialog() {
        String info = getString(R.string.app_name) + "\n" +
                getString(R.string.app_version, "1.0.0") + "\n" +
                getString(R.string.app_author) + "\n\n" +
                getString(R.string.app_description);
        
        new AlertDialog.Builder(this)
                .setTitle(R.string.menu_about)
                .setMessage(info)
                .setPositiveButton(android.R.string.ok, null)
                .show();
    }

    /**
     * Отображение всплывающего меню сортировки.
     */
    private void showSortPopup(View view) {
        PopupMenu popup = new PopupMenu(this, view);
        popup.getMenuInflater().inflate(R.menu.menu_popup_sort, popup.getMenu());
        popup.setOnMenuItemClickListener(menuItem -> {
            int id = menuItem.getItemId();
            List<Task> sorted = new ArrayList<>(originalTaskList);
            if (id == R.id.sort_date) sorted = DataProcessor.sortByDeadline(originalTaskList);
            else if (id == R.id.sort_priority) sorted = DataProcessor.sortByPriority(originalTaskList);
            else if (id == R.id.sort_status) sorted = DataProcessor.groupByStatus(originalTaskList);
            adapter.updateData(sorted);
            return true;
        });
        popup.show();
    }

    @Override
    public void onCreateContextMenu(ContextMenu menu, View v, ContextMenu.ContextMenuInfo menuInfo) {
        super.onCreateContextMenu(menu, v, menuInfo);
        getMenuInflater().inflate(R.menu.menu_context, menu);
    }

    @Override
    public boolean onContextItemSelected(@NonNull MenuItem item) {
        if (selectedTask == null) return super.onContextItemSelected(item);
        if (item.getItemId() == R.id.ctx_edit) {
            Intent intent = new Intent(this, TaskDetailActivity.class);
            intent.putExtra("TASK_ID", selectedTask.getId());
            startActivity(intent);
            return true;
        } else if (item.getItemId() == R.id.ctx_delete) {
            new Thread(() -> AppDatabase.getInstance(this).taskDao().delete(selectedTask)).start();
            Toast.makeText(this, R.string.msg_task_deleted, Toast.LENGTH_SHORT).show();
            return true;
        }
        return super.onContextItemSelected(item);
    }

    @Override
    public void onTaskClick(Task task) {
        Intent intent = new Intent(this, TaskDetailActivity.class);
        intent.putExtra("TASK_ID", task.getId());
        startActivity(intent);
    }

    /**
     * Переключение видимости списка или сообщения о пустоте.
     */
    private void updateEmptyState(boolean isEmpty) {
        tvEmpty.setVisibility(isEmpty ? View.VISIBLE : View.GONE);
        recyclerTasks.setVisibility(isEmpty ? View.GONE : View.VISIBLE);
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        unregisterReceiver(syncReceiver);
    }
}
