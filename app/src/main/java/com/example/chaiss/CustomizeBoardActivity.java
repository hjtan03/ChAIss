// allows user to preview and select a chessboard theme (classic, blue, or green) and saves their choice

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

    // called when the customize board screen is created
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

        // Load saved theme and check correct radio button + preview
        SharedPreferences prefs = getSharedPreferences("AppSettings", Context.MODE_PRIVATE);
        String savedTheme = prefs.getString("boardTheme", "classic");

        switch (savedTheme) {
            case "blue":
                radioThemeBlue.setChecked(true);
                imageViewPreview.setImageResource(R.drawable.preview_blue);
                break;
            case "green":
                radioThemeGreen.setChecked(true);
                imageViewPreview.setImageResource(R.drawable.preview_green);
                break;
            case "classic":
            default:
                radioThemeClassic.setChecked(true);
                imageViewPreview.setImageResource(R.drawable.preview_classic);
                break;
        }

        // Update preview when selection changes
        radioGroupThemes.setOnCheckedChangeListener((group, checkedId) -> {
            if (checkedId == R.id.radioThemeClassic) {
                imageViewPreview.setImageResource(R.drawable.preview_classic);
            } else if (checkedId == R.id.radioThemeBlue) {
                imageViewPreview.setImageResource(R.drawable.preview_blue);
            } else if (checkedId == R.id.radioThemeGreen) {
                imageViewPreview.setImageResource(R.drawable.preview_green);
            }
        });

        // Save button logic
        btnSaveTheme.setOnClickListener(view -> {
            int checkedId = radioGroupThemes.getCheckedRadioButtonId();
            String chosenTheme;
            if (checkedId == R.id.radioThemeBlue) {
                chosenTheme = "blue";
            } else if (checkedId == R.id.radioThemeGreen) {
                chosenTheme = "green";
            } else {
                chosenTheme = "classic";
            }

            SharedPreferences.Editor editor = prefs.edit();
            editor.putString("boardTheme", chosenTheme);
            editor.apply();

            Toast.makeText(CustomizeBoardActivity.this, "Theme saved!", Toast.LENGTH_SHORT).show();
            finish();
        });
    }
}
