package com.example.chaiss;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import androidx.appcompat.app.AppCompatActivity;

public class MainMenu extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_mainmenu);

        Button analysisButton = findViewById(R.id.button6);
        analysisButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                // Start the AnalysisActivity when the button is clicked
                Intent intent = new Intent(MainMenu.this, AnalysisActivity.class);
                startActivity(intent);
            }
        });

        Button playButton = findViewById(R.id.button2);
        playButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                // Start the SelectDifficultyActivity when the button is clicked
                Intent intent = new Intent(MainMenu.this, SelectDifficultyActivity.class);
                startActivity(intent);
            }
        });
        // Setup the Settings button to navigate to SettingsActivity
        Button settingsButton = findViewById(R.id.button7);
        settingsButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(MainMenu.this, SettingsActivity.class);
                startActivity(intent);
            }
        });
    }
}
