package com.example.chaiss;

import android.graphics.drawable.PictureDrawable;
import android.os.Bundle;
import android.view.View;
import android.widget.ImageView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;

import com.caverock.androidsvg.SVG;

public class PlayActivity extends AppCompatActivity {

    private ChessEngine chessEngine;
    private String currentFEN;
    private ImageView chessBoardImage;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_play); // Ensure this matches your XML layout file name

        // Initialize the chess engine and ImageView
        chessEngine = new ChessEngine();
        chessBoardImage = findViewById(R.id.chess_board);

        // Initialize board state
        currentFEN = chessEngine.createBoard();
        updateBoard();

        // Back arrow functionality
        ImageView backArrow = findViewById(R.id.back_arrow);
        backArrow.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                finish(); // Close the activity and return to the previous screen
            }
        });
    }

    private void updateBoard() {
        try {
            // Fetch the SVG representation of the chessboard from the Python script
            String boardSvg = chessEngine.renderBoard(currentFEN);

            // Use AndroidSVG to render the SVG
            SVG svg = SVG.getFromString(boardSvg);
            PictureDrawable drawable = new PictureDrawable(svg.renderToPicture());

            // Display the drawable in the ImageView
            chessBoardImage.setLayerType(View.LAYER_TYPE_SOFTWARE, null); // Required for SVG rendering
            chessBoardImage.setImageDrawable(drawable);
        } catch (Exception e) {
            Toast.makeText(this, "Error rendering board: " + e.getMessage(), Toast.LENGTH_SHORT).show();
        }
    }
}
