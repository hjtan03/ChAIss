package com.example.chaiss;

import androidx.appcompat.app.AppCompatActivity;
import android.content.Context;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.Toast;
import android.widget.ImageButton;

public class CustomizeBoardActivity extends AppCompatActivity {
    private ImageView imageViewPreview;
    private RadioGroup radioGroupThemes;
    private RadioButton radioThemeClassic, radioThemeBlue, radioThemeGreen;
    private Button btnSaveTheme;
    private ImageButton imageButtonBack;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_customize_board);

        // Find views by ID
        imageViewPreview = findViewById(R.id.imageViewPreview);
        radioGroupThemes = findViewById(R.id.radioGroupThemes);
        radioThemeClassic = findViewById(R.id.radioThemeClassic);
        radioThemeBlue = findViewById(R.id.radioThemeBlue);
        radioThemeGreen = findViewById(R.id.radioThemeGreen);
        btnSaveTheme = findViewById(R.id.btnSaveTheme);
        imageButtonBack = findViewById(R.id.imageButtonBack);

        imageButtonBack.setOnClickListener(view -> {
            // Returns to Settings
            finish();
        });
        // Default preview
        imageViewPreview.setImageResource(R.drawable.preview_classic);
        // Listen for changes in the radio group
        radioGroupThemes.setOnCheckedChangeListener((group, checkedId) -> {
            if (checkedId == R.id.radioThemeClassic) {
                imageViewPreview.setImageResource(R.drawable.preview_classic);
            } else if (checkedId == R.id.radioThemeBlue) {
                imageViewPreview.setImageResource(R.drawable.preview_blue);
            } else if (checkedId == R.id.radioThemeGreen) {
                    imageViewPreview.setImageResource(R.drawable.preview_green);
            }
        });

        // Save button click
        btnSaveTheme.setOnClickListener(view -> {
            // Determine which theme is selected
            int checkedId = radioGroupThemes.getCheckedRadioButtonId();
            String chosenTheme;
            if (checkedId == R.id.radioThemeBlue) {
                chosenTheme = "blue";
            } else if (checkedId == R.id.radioThemeGreen) {
                chosenTheme = "green";
            } else {
                chosenTheme = "classic";
            }

            // Save to SharedPreferences
            SharedPreferences prefs = getSharedPreferences("AppSettings", Context.MODE_PRIVATE);
            SharedPreferences.Editor editor = prefs.edit();
            editor.putString("boardTheme", chosenTheme);
            editor.apply();

            Toast.makeText(CustomizeBoardActivity.this, "Theme saved!", Toast.LENGTH_SHORT).show();
            finish();
        });
    }
}
