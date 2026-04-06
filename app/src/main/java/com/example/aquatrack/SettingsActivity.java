package com.example.aquatrack;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;

public class SettingsActivity extends AppCompatActivity {

    EditText etName, etGoal;
    Button btnSave;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_settings);

        etName = findViewById(R.id.etName);
        etGoal = findViewById(R.id.etGoal);
        btnSave = findViewById(R.id.btnSave);

        // טעינת נתונים קיימים אם יש
        SharedPreferences sp = getSharedPreferences("AquaPrefs", MODE_PRIVATE);
        etName.setText(sp.getString("userName", ""));
        int currentGoal = sp.getInt("dailyGoal", 0);
        if (currentGoal > 0) {
            etGoal.setText(String.valueOf(currentGoal));
        }

        btnSave.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String name = etName.getText().toString();
                String goalStr = etGoal.getText().toString();

                if (name.isEmpty() || goalStr.isEmpty()) {
                    Toast.makeText(SettingsActivity.this, "נא למלא את כל השדות", Toast.LENGTH_SHORT).show();
                    return;
                }

                int goal = Integer.parseInt(goalStr);

                // שמירת הנתונים ב-SharedPreferences (דרישה 4)
                SharedPreferences.Editor editor = sp.edit();
                editor.putString("userName", name);
                editor.putInt("dailyGoal", goal);
                editor.apply();

                // Explicit Intent עם העברת נתונים (דרישה 3)
                Intent intent = new Intent(SettingsActivity.this, MainActivity.class);
                intent.putExtra("USER_NAME", name);
                intent.putExtra("USER_GOAL", goal);
                startActivity(intent);
                finish(); // סוגר את מסך ההגדרות
            }
        });
    }
}