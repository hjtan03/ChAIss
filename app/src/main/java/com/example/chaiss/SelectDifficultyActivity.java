package com.example.chaiss;
import androidx.appcompat.app.AppCompatActivity;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.ImageButton;
public class SelectDifficultyActivity extends AppCompatActivity{
    private Button btnEasy, btnMedium, btnHard;
    private ImageButton btnBack;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_select_difficulty);
        btnEasy = findViewById(R.id.btn_easy);
        btnMedium = findViewById(R.id.btn_medium);
        btnHard = findViewById(R.id.btn_hard);
        btnBack = findViewById(R.id.imageButtonBack);

        btnEasy.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                openChessBoard("easy");
            }
        });

        btnMedium.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                openChessBoard("medium");
            }
        });

        btnHard.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) { openChessBoard("hard"); }
        });

        btnBack.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) { finish(); }
        });
    }
    private void openChessBoard(String difficulty) {
        Intent intent = new Intent(SelectDifficultyActivity.this, PlayActivity.class);
        intent.putExtra("DIFFICULTY_LEVEL", difficulty);
        startActivity(intent);
    }
}
