package com.example.laba3;


import android.app.Service;
import android.content.Intent;
import android.os.Handler;
import android.os.HandlerThread;
import android.os.IBinder;


import java.util.ArrayList;
import java.util.List;

public class TimerService extends Service {



    private HandlerThread timerThread;
    private Handler timerHandler;
    private Runnable timerTask;

    private final List<TimerState> timerStates = new ArrayList<>();
    private boolean isTimerRunning = false;

    static class TimerState {
        int id;
        boolean isRunning;
        long remainingTime;

        TimerState(int id, long remainingTime, boolean isRunning) {
            this.id = id;
            this.remainingTime = remainingTime;
            this.isRunning = isRunning;
        }
    }

    @Override
    public void onCreate() {
        super.onCreate();
    }

    @Override
    public int onStartCommand(Intent intent, int flags, int startId) {

        if (intent == null) {
            return START_STICKY;
        }

        String action = intent.getStringExtra("action");
        if (action == null) {
            return START_STICKY;
        }



        switch (action) {
            case "START":
                handleStartAction(intent);
                break;
            case "STOP":
                handleStopAction();
                break;
            case "UPDATE":
                handleUpdateAction(intent);
                break;
            default:
        }

        return START_STICKY;
    }

    private void handleStartAction(Intent intent) {
        boolean[] states = intent.getBooleanArrayExtra("states");
        long[] times = intent.getLongArrayExtra("times");

        if (states == null || times == null || states.length != times.length) {
            return;
        }



        timerStates.clear();
        for (int i = 0; i < states.length; i++) {
            timerStates.add(new TimerState(i, times[i], states[i]));
        }

        startTimer();
    }

    private void handleStopAction() {

        stopTimer();
        isTimerRunning = false;
        stopSelf();
    }

    private void handleUpdateAction(Intent intent) {
        int id = intent.getIntExtra("id", -1);
        boolean isRunning = intent.getBooleanExtra("isRunning", false);
        long time = intent.getLongExtra("time", 0);

        if (id != -1) {
            updateTimerState(id, time, isRunning);
        }


        boolean anyRunning = false;
        for (TimerState state : timerStates) {
            if (state.isRunning && state.remainingTime > 0) {
                anyRunning = true;
                break;
            }
        }
        if (anyRunning && !isTimerRunning) {
            startTimer();
        }
    }

    private void startTimer() {

        if (isTimerRunning) {
            return;
        }

        stopTimer();

        if (timerThread == null) {
            timerThread = new HandlerThread("TimerThread");
            timerThread.start();
            timerHandler = new Handler(timerThread.getLooper());
        }

        if (timerHandler == null) {

            return;
        }

        isTimerRunning = true;

        timerTask = new Runnable() {
            @Override
            public void run() {

                boolean anyRunning = false;

                for (TimerState state : timerStates) {
                    if (state.isRunning && state.remainingTime > 0) {
                        long oldTime = state.remainingTime;
                        state.remainingTime -= 1000;
                        anyRunning = true;


                        if (state.remainingTime <= 0) {
                            state.remainingTime = 0;
                            state.isRunning = false;
                        }
                    }
                }

                sendTimerUpdates();

                if (anyRunning) {
                    timerHandler.postDelayed(this, 1000);
                } else {
                    isTimerRunning = false;
                    stopSelf();
                }
            }
        };

        timerHandler.post(timerTask);

    }

    private void updateTimerState(int id, long time, boolean isRunning) {
        for (TimerState state : timerStates) {
            if (state.id == id) {
                state.remainingTime = time;
                state.isRunning = isRunning;
                break;
            }
        }
    }

    private void sendTimerUpdates() {
        if (timerStates.isEmpty()) {
            return;
        }

        long[] times = new long[timerStates.size()];
        for (int i = 0; i < timerStates.size(); i++) {
            times[i] = timerStates.get(i).remainingTime;
        }

        Intent updateIntent = new Intent("TIMER_TICK");
        updateIntent.putExtra("times", times);
        updateIntent.setPackage(getPackageName());
        sendBroadcast(updateIntent);
    }

    private void stopTimer() {
        if (timerTask != null && timerHandler != null) {
            timerHandler.removeCallbacks(timerTask);
            timerTask = null;
        }
    }

    @Override
    public void onDestroy() {
        super.onDestroy();
        stopTimer();

        if (timerThread != null) {
            timerThread.quitSafely();
            timerThread = null;
        }
    }

    @Override
    public IBinder onBind(Intent intent) {
        return null;
    }
}
