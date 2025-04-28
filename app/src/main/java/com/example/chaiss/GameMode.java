package com.example.chaiss;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.ImageButton;

import androidx.appcompat.app.AppCompatActivity;

/**
 * Handles the Game Mode selection screen where users can choose
 * between different modes or navigate back to the main menu or settings.
 */
public class GameMode extends AppCompatActivity {

    // called when the GameMode activity is created
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_gamemode);

        // 2D Mode Button
        Button button2D = findViewById(R.id.button_2d);
        button2D.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                // start SelectDifficultyActivity when 2D Mode is selected
                Intent intent = new Intent(GameMode.this, SelectDifficultyActivity.class);
                startActivity(intent);
            }
        });

        // Home Button
        Button buttonHome = findViewById(R.id.button_home);
        buttonHome.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                // go back to MainMenu when Home button is clicked
                Intent intent = new Intent(GameMode.this, MainMenu.class);
                startActivity(intent);
            }
        });

        // Back Button (top left arrow)
        ImageButton backArrow = findViewById(R.id.imageButtonBack);
        backArrow.setOnClickListener(v -> {
            // trigger Android's back action
            getOnBackPressedDispatcher().onBackPressed();
        });

        // Settings Button (gear icon)
        ImageButton settingsButton = findViewById(R.id.imageButton);
        settingsButton.setOnClickListener(v -> {
            // open SettingsActivity when Settings button is clicked
            Intent intent = new Intent(GameMode.this, SettingsActivity.class);
            startActivity(intent);
        });
    }
}