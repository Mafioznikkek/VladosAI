package com.ggmk.practice.kalenikov.data;

import android.app.Service;
import android.content.Intent;
import android.os.IBinder;
import android.util.Log;
import androidx.annotation.Nullable;

public class DataService extends Service {

    private static final String TAG = "DataService";
    public static final String SYNC_STATUS_ACTION = "com.ggmk.practice.kalenikov.SYNC_STATUS";
    public static final String STATUS_EXTRA = "status";

    @Override
    public void onCreate() {
        super.onCreate();
        Log.d(TAG, "onCreate: Служба создана");
    }

    @Override
    public int onStartCommand(Intent intent, int flags, int startId) {
        Log.d(TAG, "onStartCommand: Служба запущена");
        broadcastStatus("processing");

        new Thread(() -> {
            try {
                for (int i = 1; i <= 5; i++) {
                    Log.d(TAG, "Синхронизация данных: шаг " + i + "/5");
                    Thread.sleep(2000);
                }
                broadcastStatus("synced");
                Log.d(TAG, "Синхронизация успешно завершена");
            } catch (InterruptedException e) {
                broadcastStatus("error");
                Log.d(TAG, "Синхронизация прервана");
            } finally {
                stopSelf();
            }
        }).start();

        return START_STICKY;
    }

    private void broadcastStatus(String status) {
        Intent intent = new Intent(SYNC_STATUS_ACTION);
        intent.putExtra(STATUS_EXTRA, status);
        sendBroadcast(intent);
    }

    @Override
    public void onDestroy() {
        super.onDestroy();
        Log.d(TAG, "onDestroy: Служба остановлена");
    }

    @Nullable
    @Override
    public IBinder onBind(Intent intent) {
        return null;
    }
}
