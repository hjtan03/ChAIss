// handles user settings like sound on/off toggle and board customization

package com.example.chaiss;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.Button;
import android.widget.ImageButton;
import androidx.appcompat.app.AppCompatActivity;

public class SettingsActivity extends AppCompatActivity {

    private Button soundButton;
    private Button customizeBoardButton;
    private SharedPreferences preferences;
    private boolean isSoundOn;
    private String fen;

    // called when the settings activity is created
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_settings);

        // Receive the FEN from AnalysisActivity
        fen = getIntent().getStringExtra("fen");

        preferences = getSharedPreferences("AppSettings", Context.MODE_PRIVATE);
        isSoundOn = preferences.getBoolean("soundEnabled", true);

        soundButton = findViewById(R.id.button3);
        customizeBoardButton = findViewById(R.id.button4);
        updateSoundButtonText();

        soundButton.setOnClickListener(v -> {
            isSoundOn = !isSoundOn;
            SharedPreferences.Editor editor = preferences.edit();
            editor.putBoolean("soundEnabled", isSoundOn);
            editor.apply();
            updateSoundButtonText();
        });

        customizeBoardButton.setOnClickListener(view -> {
            Intent intent = new Intent(SettingsActivity.this, CustomizeBoardActivity.class);
            startActivity(intent);
        });

        ImageButton backButton = findViewById(R.id.imageButton3);
        backButton.setOnClickListener(v -> {
            Intent result = new Intent();
            result.putExtra("fen", fen);
            setResult(RESULT_OK, result);
            finish();
        });
    }

    // called when user presses Android back button
    @Override
    public void onBackPressed() {
        Intent result = new Intent();
        result.putExtra("fen", fen);
        setResult(RESULT_OK, result);
        super.onBackPressed();
    }

    // updates the sound button text based on current sound setting
    private void updateSoundButtonText() {
        soundButton.setText(isSoundOn ? "Sound: ON" : "Sound: OFF");
    }
}
