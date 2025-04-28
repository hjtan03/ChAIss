// Handles user settings like sound on/off toggle and board customization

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

        // receive the FEN from AnalysisActivity (if coming from there)
        fen = getIntent().getStringExtra("fen");

        // load shared preferences to check if sound is enabled
        preferences = getSharedPreferences("AppSettings", Context.MODE_PRIVATE);
        isSoundOn = preferences.getBoolean("soundEnabled", true);

        // initialize buttons
        soundButton = findViewById(R.id.button3);
        customizeBoardButton = findViewById(R.id.button4);

        // set the correct sound button text initially
        updateSoundButtonText();

        // toggle sound setting when sound button is clicked
        soundButton.setOnClickListener(v -> {
            isSoundOn = !isSoundOn; // flip the sound state
            SharedPreferences.Editor editor = preferences.edit();
            editor.putBoolean("soundEnabled", isSoundOn);
            editor.apply();
            updateSoundButtonText();
        });

        // open CustomizeBoardActivity when customize button is clicked
        customizeBoardButton.setOnClickListener(view -> {
            Intent intent = new Intent(SettingsActivity.this, CustomizeBoardActivity.class);
            startActivity(intent);
        });

        // back button (top left arrow) clicked
        ImageButton backButton = findViewById(R.id.imageButton3);
        backButton.setOnClickListener(v -> {
            Intent result = new Intent();
            result.putExtra("fen", fen); // pass back the FEN if needed
            setResult(RESULT_OK, result);
            finish(); // close the settings screen
        });
    }

    // called when user presses Android back button
    @Override
    public void onBackPressed() {
        Intent result = new Intent();
        result.putExtra("fen", fen); // pass back the FEN
        setResult(RESULT_OK, result);
        super.onBackPressed(); // handle normal back behavior
    }

    // updates the sound button text based on whether sound is on or off
    private void updateSoundButtonText() {
        soundButton.setText(isSoundOn ? "Sound: ON" : "Sound: OFF");
    }
}
