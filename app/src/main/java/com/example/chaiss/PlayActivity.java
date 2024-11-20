package com.example.chaiss;

import android.graphics.drawable.PictureDrawable;
import android.os.Bundle;
import android.view.MotionEvent;
import android.view.View;
import android.widget.ImageView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;

import com.caverock.androidsvg.SVG;

public class PlayActivity extends AppCompatActivity {

    private ChessEngine chessEngine;
    private String currentFEN;
    private ImageView chessBoardImage;

    private String selectedSquare = null; // Track the square being touched

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_play);

        chessEngine = new ChessEngine();
        chessBoardImage = findViewById(R.id.chess_board);

        // Initialize board state
        currentFEN = chessEngine.createBoard();
        updateBoard();

        // Set touch listener on the chessboard
        chessBoardImage.setOnTouchListener(new View.OnTouchListener() {
            @Override
            public boolean onTouch(View v, MotionEvent event) {
                if (event.getAction() == MotionEvent.ACTION_DOWN) {
                    handleTouch(event.getX(), event.getY());
                    return true;
                }
                return false;
            }
        });

        // Back arrow functionality
        ImageView backArrow = findViewById(R.id.back_arrow);
        backArrow.setOnClickListener(v -> finish());
    }

    private void handleTouch(float x, float y) {
        // Map touch coordinates to a chess square
        String square = getSquareFromTouch(x, y);

        if (selectedSquare == null) {
            // First touch: select the piece
            selectedSquare = square;
            Toast.makeText(this, "Selected: " + selectedSquare, Toast.LENGTH_SHORT).show();
        } else {
            // Second touch: move the piece
            String move = selectedSquare + square; // e.g., "e2e4"
            try {
                currentFEN = chessEngine.makeMove(currentFEN, move); // Update the board state
                updateBoard(); // Redraw the board
                selectedSquare = null; // Reset selection
            } catch (Exception e) {
                Toast.makeText(this, "Invalid move", Toast.LENGTH_SHORT).show();
                selectedSquare = null; // Reset selection
            }
        }
    }

    private String getSquareFromTouch(float x, float y) {
        // Calculate board square based on touch coordinates
        int boardSize = chessBoardImage.getWidth(); // Assuming square layout
        int squareSize = boardSize / 8;

        int col = (int) (x / squareSize);
        int row = 7 - (int) (y / squareSize); // Flip Y-axis for chess notation

        char file = (char) ('a' + col);
        int rank = row + 1;

        return "" + file + rank; // Chess notation, e.g., "e2"
    }

    private void updateBoard() {
        try {
            // Fetch the SVG representation of the chessboard from the Python code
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
