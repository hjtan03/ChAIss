// handles the screen where users choose the game difficulty (easy, medium, hard) and access settings

package com.example.chaiss;

import androidx.appcompat.app.AppCompatActivity;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.ImageButton;
import android.content.SharedPreferences;
import android.widget.ImageView;


public class SelectDifficultyActivity extends AppCompatActivity {
    private Button btnEasy, btnMedium, btnHard;
    private ImageButton btnBack, btnSettings;
    private ImageView boardPreviewImage;

    // called when the activity is first created
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_select_difficulty);

        btnEasy = findViewById(R.id.btn_easy);
        btnMedium = findViewById(R.id.btn_medium);
        btnHard = findViewById(R.id.btn_hard);
        btnBack = findViewById(R.id.imageButtonBack);
        btnSettings = findViewById(R.id.imageButton); // settings button
        boardPreviewImage = findViewById(R.id.boardPreviewImage);

        btnEasy.setOnClickListener(view -> openActivity(PlayActivity.class));
        btnMedium.setOnClickListener(view -> openActivity(MediumActivity.class));
        btnHard.setOnClickListener(view -> openActivity(HardActivity.class));

        btnBack.setOnClickListener(view -> finish());

        btnSettings.setOnClickListener(view -> {
            Intent intent = new Intent(SelectDifficultyActivity.this, SettingsActivity.class);
            startActivity(intent);
        });
        updateBoardPreview();
    }

    // called when the activity comes back to the foreground
    @Override
    protected void onResume() {
        super.onResume();
        updateBoardPreview();
    }

    // opens the selected difficulty activity
    private void openActivity(Class<?> activityClass) {
        Intent intent = new Intent(SelectDifficultyActivity.this, activityClass);
        startActivity(intent);
    }

    // updates the board preview image based on selected theme
    private void updateBoardPreview() {
        SharedPreferences prefs = getSharedPreferences("AppSettings", MODE_PRIVATE);
        String currentTheme = prefs.getString("boardTheme", "classic");
        if ("blue".equals(currentTheme)) {
            boardPreviewImage.setImageResource(R.drawable.preview_blue);
        } else if ("green".equals(currentTheme)) {
            boardPreviewImage.setImageResource(R.drawable.preview_green);
        } else {
            boardPreviewImage.setImageResource(R.drawable.preview_classic);
        }
    }
}
