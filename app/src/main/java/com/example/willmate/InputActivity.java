package com.example.willmate;

import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

public class InputActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_input);

        EditText input = findViewById(R.id.inputText);
        Button saveBtn = findViewById(R.id.btnSave);

        saveBtn.setOnClickListener(v -> {
            String text = input.getText().toString().trim();

            if (text.isEmpty()) {
                Toast.makeText(this, "Please enter something", Toast.LENGTH_SHORT).show();
                return;
            }

            // SAVE TO FILE
            FileUtils.saveLog(this, text);

            Toast.makeText(this, "Saved", Toast.LENGTH_SHORT).show();
            finish();
        });
    }
}
