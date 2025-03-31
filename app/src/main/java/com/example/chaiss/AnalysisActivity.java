package com.example.chaiss;

import android.app.AlertDialog;
import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.drawable.PictureDrawable;
import android.os.Bundle;
import android.util.Log;
import android.view.MotionEvent;
import android.view.View;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.caverock.androidsvg.PreserveAspectRatio;
import com.caverock.androidsvg.SVG;
import com.caverock.androidsvg.SVGParseException;
import com.chaquo.python.PyObject;
import com.chaquo.python.Python;
import com.chaquo.python.android.AndroidPlatform;

public class AnalysisActivity extends AppCompatActivity {

    private Python py;
    private PyObject chessLogic1;
    private String currentFEN;
    private ImageView chessBoardImage;
    private TextView analysisText, pawnText, developmentText, kingSafetyText;
    private String selectedSquare = null;
    private boolean isDragging = false;
    private boolean isLocked = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_analysis);

        Button lockButton = findViewById(R.id.lock_button);
        lockButton.setOnClickListener(v -> {
            isLocked = !isLocked;
            lockButton.setText(isLocked ? "Unlock" : "Lock");
            Toast.makeText(this, isLocked ? "Board Locked" : "Board Unlocked", Toast.LENGTH_SHORT).show();
        });

        if (!Python.isStarted()) {
            Python.start(new AndroidPlatform(this));
        }
        py = Python.getInstance();
        chessLogic1 = py.getModule("chess_logic1");

        chessBoardImage = findViewById(R.id.chess_board);
        analysisText = findViewById(R.id.analysis_text);
        pawnText = findViewById(R.id.pawn_structure_text);
        developmentText = findViewById(R.id.piece_development_text);
        kingSafetyText = findViewById(R.id.king_safety_text);
        Button analyzeButton = findViewById(R.id.analyze_button);

        currentFEN = chessLogic1.callAttr("create_board").toString();
        updateBoard();

        chessBoardImage.setOnTouchListener((v, event) -> {
            handleTouch(event);
            return true;
        });

        analyzeButton.setOnClickListener(v -> analyzePosition());

        ImageView backArrow = findViewById(R.id.back_arrow);
        backArrow.setOnClickListener(v -> finish());

        ImageButton infoButton = findViewById(R.id.info_button);
        infoButton.setOnClickListener(view -> showInstructionsDialog());

        Button resetButton = findViewById(R.id.reset_button);
        resetButton.setOnClickListener(v -> {
            currentFEN = chessLogic1.callAttr("create_board").toString();
            updateBoard();
            Toast.makeText(this, "Board Reset", Toast.LENGTH_SHORT).show();
        });

        // ✅ Settings button functionality
        ImageButton settingsButton = findViewById(R.id.imageButton2);
        settingsButton.setOnClickListener(v -> {
            Intent intent = new Intent(AnalysisActivity.this, SettingsActivity.class);
            startActivity(intent);
        });
    }

    private void showInstructionsDialog() {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Instructions");
        builder.setMessage("Set up the board how you want, and we will quickly evaluate the position given the score of both sides. Simply drag and drop any piece to any square. If you want to take a piece, just drag a piece on top of another to capture it. A positive number indicates a winning position, while a negative score indicates a losing position.");
        builder.setPositiveButton("OK", (dialog, which) -> dialog.dismiss());
        builder.show();
    }

    private void handleTouch(MotionEvent event) {
        if (isLocked) {
            Toast.makeText(this, "Board is locked", Toast.LENGTH_SHORT).show();
            return;
        }

        float x = event.getX();
        float y = event.getY();
        String square = getSquareFromTouch(x, y);

        switch (event.getAction()) {
            case MotionEvent.ACTION_DOWN:
                selectedSquare = square;
                isDragging = true;
                break;

            case MotionEvent.ACTION_UP:
                if (isDragging && selectedSquare != null && square != null && !selectedSquare.equals(square)) {
                    Log.d("ChessApp", "Moving piece: " + selectedSquare + " -> " + square);
                    try {
                        PyObject result = chessLogic1.callAttr("move_piece_anywhere", currentFEN, selectedSquare, square);
                        currentFEN = result.toString();
                        updateBoard();
                    } catch (Exception e) {
                        Toast.makeText(this, "Move error: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                    }
                }
                selectedSquare = null;
                isDragging = false;
                break;
        }
    }

    private String getSquareFromTouch(float x, float y) {
        int boardSize = chessBoardImage.getWidth();
        int squareSize = boardSize / 8;
        int col = (int) (x / squareSize);
        int row = 7 - (int) (y / squareSize);

        if (col < 0 || col > 7 || row < 0 || row > 7) {
            return null;
        }
        char file = (char) ('a' + col);
        int rank = row + 1;
        return "" + file + rank;
    }

    private void updateBoard() {
        new Thread(() -> {
            try {
                SharedPreferences prefs = getSharedPreferences("AppSettings", MODE_PRIVATE);
                String currentTheme = prefs.getString("boardTheme", "classic");
                ChessEngine engine = new ChessEngine();
                String boardSvg = engine.renderAnalysisBoardWithTheme(currentFEN, currentTheme);
                runOnUiThread(() -> {
                    try {
                        SVG svg = SVG.getFromString(boardSvg);
                        svg.setDocumentWidth("100%");
                        svg.setDocumentHeight("100%");
                        svg.setDocumentPreserveAspectRatio(PreserveAspectRatio.LETTERBOX);
                        chessBoardImage.setLayerType(View.LAYER_TYPE_SOFTWARE, null);
                        chessBoardImage.setImageDrawable(new PictureDrawable(svg.renderToPicture()));
                    } catch (SVGParseException e) {
                        Toast.makeText(this, "Rendering error: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                        e.printStackTrace();
                    }
                });
            } catch (Exception e) {
                runOnUiThread(() -> Toast.makeText(this, "Rendering error: " + e.getMessage(), Toast.LENGTH_LONG).show());
                e.printStackTrace();
            }
        }).start();
    }

    private void analyzePosition() {
        try {
            String eval = chessLogic1.callAttr("evaluate_position", currentFEN).toString();
            String pawnEval = chessLogic1.callAttr("evaluate_pawn_structure", currentFEN).toString();
            String developmentEval = chessLogic1.callAttr("evaluate_piece_development", currentFEN).toString();
            String kingSafetyEval = chessLogic1.callAttr("evaluate_king_safety", currentFEN).toString();

            analysisText.setText("Evaluation: " + eval);
            pawnText.setText("Pawn Structure Score: " + pawnEval);
            developmentText.setText("Piece Development Score: " + developmentEval);
            kingSafetyText.setText("King Safety Score: " + kingSafetyEval);

        } catch (Exception e) {
            Toast.makeText(this, "Analysis error: " + e.getMessage(), Toast.LENGTH_SHORT).show();
        }
    }
}
