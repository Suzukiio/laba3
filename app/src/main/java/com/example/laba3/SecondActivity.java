package com.example.laba3;

import android.app.Activity;
import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;

import androidx.appcompat.app.AppCompatActivity;

public class SecondActivity extends AppCompatActivity {

    private EditText textinput;
    private Button btnadd;
    private Button btndiss;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.second_activity);

        textinput = findViewById(R.id.text_input);
        btnadd = findViewById(R.id.buttonaddmember);
        btndiss = findViewById(R.id.buttondiss);

        btnadd.setOnClickListener(v -> {
            String name = textinput.getText().toString().trim();
            if (!name.isEmpty()) {
                Intent result = new Intent();
                result.putExtra("New_member", name);
                setResult(Activity.RESULT_OK, result);
                finish();
            } else {
                textinput.setError("Введите имя");
            }
        });

        btndiss.setOnClickListener(v -> {
            setResult(Activity.RESULT_CANCELED);
            finish();
        });
    }
}
