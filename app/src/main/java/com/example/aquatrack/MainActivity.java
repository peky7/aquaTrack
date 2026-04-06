package com.example.aquatrack;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.Button;
import android.widget.GridLayout;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

public class MainActivity extends AppCompatActivity {

    TextView tvGreeting, tvProgress;
    Button btnDrink, btnShare;
    GridLayout dynamicDropsLayout;

    SharedPreferences sp;
    String userName;
    int dailyGoal;
    int currentGlasses;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        tvGreeting = findViewById(R.id.tvGreeting);
        tvProgress = findViewById(R.id.tvProgress);
        btnDrink = findViewById(R.id.btnDrink);
        btnShare = findViewById(R.id.btnShare);
        dynamicDropsLayout = findViewById(R.id.dynamicDropsLayout);

        sp = getSharedPreferences("AquaPrefs", MODE_PRIVATE);

        // קבלת נתונים מ-Intent (אם הגענו ממסך ההגדרות) - דרישה 3
        Intent intent = getIntent();
        if (intent.hasExtra("USER_NAME")) {
            userName = intent.getStringExtra("USER_NAME");
            dailyGoal = intent.getIntExtra("USER_GOAL", 8);
        } else {
            // אם לא הגענו דרך Intent, נטען מה-SharedPreferences
            userName = sp.getString("userName", "אורח");
            dailyGoal = sp.getInt("dailyGoal", 8);
        }

        // טעינת הכוסות שכבר שתינו היום - דרישה 4
        currentGlasses = sp.getInt("currentGlasses", 0);

        updateUI();
        restoreDynamicDrops(); // שחזור התמונות הדינמיות

        btnDrink.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                currentGlasses++;
                saveProgress();
                updateUI();
                addWaterDropDynamic(); // דרישה 8: יצירה דינמית

                if (currentGlasses == dailyGoal) {
                    showGoalReachedDialog(); // דרישה 5: דיאלוג
                }
            }
        });

        btnShare.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                // דרישה 7: Implicit Intent
                Intent sendIntent = new Intent();
                sendIntent.setAction(Intent.ACTION_SEND);
                sendIntent.putExtra(Intent.EXTRA_TEXT, "היי! כבר שתיתי היום " + currentGlasses + " כוסות מים באפליקציית AquaTrack! מה איתך?");
                sendIntent.setType("text/plain");
                startActivity(Intent.createChooser(sendIntent, "שתף דרך:"));
            }
        });
    }

    private void updateUI() {
        tvGreeting.setText("היי " + userName + ", היעד שלך להיום הוא " + dailyGoal + "!");
        tvProgress.setText(currentGlasses + " / " + dailyGoal + " כוסות");
    }

    private void saveProgress() {
        SharedPreferences.Editor editor = sp.edit();
        editor.putInt("currentGlasses", currentGlasses);
        editor.apply();
    }

    // יצירה דינמית של רכיב ImageView
    private void addWaterDropDynamic() {
        ImageView dropInfo = new ImageView(this);
        // נשתמש באייקון מובנה של אנדרואיד כדי שיהיה לך קל, אפשר להחליף לתמונה אישית שלך ב-drawable
        dropInfo.setImageResource(android.R.drawable.ic_menu_info_details);

        GridLayout.LayoutParams params = new GridLayout.LayoutParams();
        params.width = 100;
        params.height = 100;
        params.setMargins(10, 10, 10, 10);
        dropInfo.setLayoutParams(params);

        dynamicDropsLayout.addView(dropInfo);
    }

    private void restoreDynamicDrops() {
        dynamicDropsLayout.removeAllViews();
        for (int i = 0; i < currentGlasses; i++) {
            addWaterDropDynamic();
        }
    }

    private void showGoalReachedDialog() {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("מזל טוב!");
        builder.setMessage("כל הכבוד " + userName + "! הגעת ליעד היומי שלך!");
        builder.setPositiveButton("תודה!", new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface dialog, int which) {
                dialog.dismiss();
            }
        });
        builder.show();
    }

    // דרישה 6: שימוש בתפריט Options Menu
    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.main_menu, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        int id = item.getItemId();

        if (id == R.id.action_settings) {
            startActivity(new Intent(this, SettingsActivity.class));
            return true;
        } else if (id == R.id.action_reset) {
            // דיאלוג נוסף לאישור איפוס
            new AlertDialog.Builder(this)
                    .setTitle("איפוס מונה")
                    .setMessage("האם אתה בטוח שברצונך לאפס את מונה המים של היום?")
                    .setPositiveButton("כן", new DialogInterface.OnClickListener() {
                        @Override
                        public void onClick(DialogInterface dialog, int which) {
                            currentGlasses = 0;
                            saveProgress();
                            updateUI();
                            restoreDynamicDrops();
                        }
                    })
                    .setNegativeButton("ביטול", null)
                    .show();
            return true;
        } else if (id == R.id.action_about) {
            Toast.makeText(this, "פותח ע\"י איתן אקסלר", Toast.LENGTH_LONG).show();
            return true;
        }

        return super.onOptionsItemSelected(item);
    }
}