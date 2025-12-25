package com.example.laba3;

import android.annotation.SuppressLint;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.os.Build;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;

import java.util.ArrayList;
import java.util.List;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

public class MainActivity extends AppCompatActivity {


    private RecyclerView recycler;
    private MemberListLink link;
    private List<MemberList> member;
    private Button aButtonstart;
    private Button aButtonstop;
    private Button Buttonadd;
    private Button Buttonexit;

    private BroadcastReceiver timerTickReceiver;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.main_activity);

        member = new ArrayList<>();

        aButtonstart = findViewById(R.id.abuttonstart);
        aButtonstop = findViewById(R.id.abuttonstop);
        Buttonadd = findViewById(R.id.buttonadd);
        Buttonexit = findViewById(R.id.buttonexit);
        recycler = findViewById(R.id.RecyclerView);

        link = new MemberListLink(member);
        recycler.setAdapter(link);
        recycler.setLayoutManager(new LinearLayoutManager(this));

        Buttonadd.setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity.this, SecondActivity.class);
            startActivityForResult(intent, 1);
        });

        aButtonstart.setOnClickListener(v -> {
            if (member.isEmpty()) {
                return;
            }

            for (MemberList m : member) {
                m.setRunning(true);
            }

            startGlobalTimer();
            link.notifyDataSetChanged();
        });

        aButtonstop.setOnClickListener(v -> {

            for (MemberList m : member) {
                m.setRunning(false);
            }

            Intent serviceIntent = new Intent(this, TimerService.class);
            serviceIntent.putExtra("action", "STOP");
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                startForegroundService(serviceIntent);
            } else {
                startService(serviceIntent);
            }

            link.notifyDataSetChanged();
        });

        Buttonexit.setOnClickListener(v -> {
            finish();
        });

        timerTickReceiver = new BroadcastReceiver() {
            @Override
            public void onReceive(Context context, Intent intent) {

                long[] times = intent.getLongArrayExtra("times");
                if (times == null) {
                    return;
                }

                if (times.length != member.size()) {
                    return;
                }

                for (int i = 0; i < member.size(); i++) {
                    MemberList m = member.get(i);
                    long oldTime = m.getRemainingTime();
                    m.setRemainingTime(times[i]);
                    if (times[i] <= 0) {
                        m.setRunning(false);
                    }
                }

                link.notifyDataSetChanged();
            }
        };
    }

    private void startGlobalTimer() {

        boolean[] states = new boolean[member.size()];
        long[] times = new long[member.size()];

        for (int i = 0; i < member.size(); i++) {
            MemberList m = member.get(i);
            states[i] = m.isRunning();
            times[i] = m.getRemainingTime();
        }

        Intent serviceIntent = new Intent(this, TimerService.class);
        serviceIntent.putExtra("action", "START");
        serviceIntent.putExtra("states", states);
        serviceIntent.putExtra("times", times);

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            startForegroundService(serviceIntent);
        } else {
            startService(serviceIntent);
        }

    }

    private void updateSingleTimerInService(int position) {
        if (position >= member.size()) return;

        MemberList m = member.get(position);
        Intent serviceIntent = new Intent(this, TimerService.class);
        serviceIntent.putExtra("action", "UPDATE");
        serviceIntent.putExtra("id", position);
        serviceIntent.putExtra("isRunning", m.isRunning());
        serviceIntent.putExtra("time", m.getRemainingTime());


            startService(serviceIntent);



    }

    @SuppressLint("UnspecifiedRegisterReceiverFlag")
    @Override
    protected void onResume() {
        super.onResume();

        IntentFilter filter = new IntentFilter("TIMER_TICK");

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            registerReceiver(timerTickReceiver, filter, Context.RECEIVER_NOT_EXPORTED);

        } else {
            registerReceiver(timerTickReceiver, filter);

        }
    }

    @Override
    protected void onPause() {
        super.onPause();


        if (timerTickReceiver != null) {
            try {
                unregisterReceiver(timerTickReceiver);
            } catch (IllegalArgumentException e) {
            }
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        stopService(new Intent(this, TimerService.class));
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent result) {
        super.onActivityResult(requestCode, resultCode, result);

        if (requestCode == 1 && resultCode == RESULT_OK) {
            String name = result.getStringExtra("New_member");
            if (name != null && !name.trim().isEmpty()) {
                member.add(new MemberList(name));
                link.notifyItemInserted(member.size() - 1);
            }
        }
    }

    class MemberViewHolder extends RecyclerView.ViewHolder {
        public Button perstart;
        public Button perstop;
        public Button perpause;
        public TextView namee;
        public TextView time;

        public MemberViewHolder(@NonNull View itemView) {
            super(itemView);
            perstart = itemView.findViewById(R.id.personstart);
            perpause = itemView.findViewById(R.id.personpause);
            perstop = itemView.findViewById(R.id.personstop);
            namee = itemView.findViewById(R.id.nameperson);
            time = itemView.findViewById(R.id.timer);
        }
    }

    class MemberListLink extends RecyclerView.Adapter<MemberViewHolder> {
        private List<MemberList> memberList;

        public MemberListLink(List<MemberList> member) {
            this.memberList = member;
        }

        @NonNull
        @Override
        public MemberViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
            View view = LayoutInflater.from(parent.getContext())
                    .inflate(R.layout.member_list, parent, false);
            return new MemberViewHolder(view);
        }

        @Override
        public void onBindViewHolder(@NonNull MemberViewHolder holder, int position) {
            MemberList currentStudent = memberList.get(position);
            holder.namee.setText(currentStudent.getName());

            long timeMs = currentStudent.getRemainingTime();
            int totalSec = (int) (timeMs / 1000);
            int minutes = totalSec / 60;
            int seconds = totalSec % 60;
            holder.time.setText(String.format("%02d:%02d", minutes, seconds));


            holder.perstart.setOnClickListener(v -> {
                currentStudent.setRunning(true);

                startGlobalTimer();

                updateSingleTimerInService(holder.getAdapterPosition());
                notifyItemChanged(holder.getAdapterPosition());
            });

            holder.perpause.setOnClickListener(v -> {
                currentStudent.setRunning(false);
                updateSingleTimerInService(position);
                notifyItemChanged(position);
            });

            holder.perstop.setOnClickListener(v -> {
                currentStudent.reset();
                updateSingleTimerInService(position);
                notifyItemChanged(position);
            });
        }

        @Override
        public int getItemCount() {
            return memberList.size();
        }
    }
}
