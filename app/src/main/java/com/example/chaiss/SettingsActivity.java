package com.example.chaiss;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.ImageButton;

import androidx.appcompat.app.AppCompatActivity;

public class SettingsActivity extends AppCompatActivity {

    private Button soundButton;
    private Button customizeBoardButton;
    private SharedPreferences preferences;
    private boolean isSoundOn;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_settings);

        preferences = getSharedPreferences("AppSettings", Context.MODE_PRIVATE);
        isSoundOn = preferences.getBoolean("soundEnabled", true); // Default to true

        soundButton = findViewById(R.id.button3);
        customizeBoardButton = findViewById(R.id.button4);
        updateSoundButtonText(); // Set initial text based on preference

        // Toggle sound setting on button click
        soundButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                isSoundOn = !isSoundOn;

                // Save the new setting
                SharedPreferences.Editor editor = preferences.edit();
                editor.putBoolean("soundEnabled", isSoundOn);
                editor.apply();

                updateSoundButtonText();
            }
        });

        // Navigate to customize board
        customizeBoardButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Intent intent = new Intent(SettingsActivity.this, CustomizeBoardActivity.class);
                startActivity(intent);
            }
        });

        // Back button to main menu
        ImageButton backButton = findViewById(R.id.imageButton3);
        backButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(SettingsActivity.this, MainMenu.class);
                startActivity(intent);
                finish();
            }
        });
    }

    // Update button text based on sound state
    private void updateSoundButtonText() {
        if (isSoundOn) {
            soundButton.setText("Sound: ON");
        } else {
            soundButton.setText("Sound: OFF");
        }
    }
}
