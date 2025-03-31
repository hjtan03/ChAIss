package com.example.chaiss;

import android.app.AlertDialog;
import android.content.Intent;
import android.widget.ImageButton;
import android.graphics.drawable.PictureDrawable;
import android.os.Bundle;
import android.util.Log;
import android.view.MotionEvent;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import android.widget.EditText;
import okhttp3.Call;
import okhttp3.Callback;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.Response;
import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.MalformedURLException;
import java.net.URL;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.io.IOException;
import java.net.URL;

import com.caverock.androidsvg.SVG;
import com.caverock.androidsvg.PreserveAspectRatio;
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

        Button addPieceButton = findViewById(R.id.add_piece_button);
        addPieceButton.setOnClickListener(v -> showPieceSelectionDialog());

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

        // ✅ Settings Button Functionality
        ImageButton settingsButton = findViewById(R.id.imageButton2);
        settingsButton.setOnClickListener(v -> {
            Intent intent = new Intent(AnalysisActivity.this, SettingsActivity.class);
            startActivity(intent);
        });
    }

    private void showPieceSelectionDialog() {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Select a Piece to Place");

        String[] pieces = {"Queen", "Rook", "Bishop", "Knight", "Pawn", "King"};
        builder.setItems(pieces, (dialog, which) -> {
            String selectedPiece = "";
            switch (which) {
                case 0: selectedPiece = "Q"; break;
                case 1: selectedPiece = "R"; break;
                case 2: selectedPiece = "B"; break;
                case 3: selectedPiece = "N"; break;
                case 4: selectedPiece = "P"; break;
                case 5: selectedPiece = "K"; break;
            }
            showSquareSelectionDialog(selectedPiece);
        });

        builder.setNegativeButton("Cancel", (dialog, which) -> dialog.dismiss());
        builder.show();
    }

    private void showSquareSelectionDialog(String piece) {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Enter Square (e.g., e4)");

        final EditText input = new EditText(this);
        input.setHint("e.g., e4");
        builder.setView(input);

        builder.setPositiveButton("OK", (dialog, which) -> {
            String square = input.getText().toString().trim();
            if (square.matches("^[a-h][1-8]$")) {
                showColorSelectionDialog(piece, square);
            } else {
                Toast.makeText(this, "Invalid square", Toast.LENGTH_SHORT).show();
            }
        });

        builder.setNegativeButton("Cancel", (dialog, which) -> dialog.dismiss());
        builder.show();
    }

    private void showColorSelectionDialog(String piece, String square) {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Select Piece Color");

        String[] colors = {"White", "Black"};
        builder.setItems(colors, (dialog, which) -> {
            String color = (which == 0) ? piece.toUpperCase() : piece.toLowerCase();
            addPieceToBoard(square, color);
        });

        builder.setNegativeButton("Cancel", (dialog, which) -> dialog.dismiss());
        builder.show();
    }

    private void addPieceToBoard(String square, String piece) {
        try {
            PyObject result = chessLogic1.callAttr("add_piece", currentFEN, square, piece);
            String newFEN = result.toString();

            if (!newFEN.equals(currentFEN)) {
                currentFEN = newFEN;
                updateBoard();
                Toast.makeText(this, "Added " + piece + " to " + square, Toast.LENGTH_SHORT).show();
            } else {
                Toast.makeText(this, "Cannot add another " + (piece.equals("K") ? "White" : "Black") + " King!", Toast.LENGTH_SHORT).show();
            }
        } catch (Exception e) {
            Toast.makeText(this, "Error adding piece: " + e.getMessage(), Toast.LENGTH_SHORT).show();
        }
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
                PyObject svgData = chessLogic1.callAttr("render_chess_board", currentFEN);
                String boardSvg = svgData.toString();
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
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Select Turn");
        builder.setItems(new String[]{"White to Move", "Black to Move"}, (dialog, which) -> {
            String[] fenParts = currentFEN.split(" ");
            if (fenParts.length > 1) {
                fenParts[1] = (which == 0) ? "w" : "b";
                currentFEN = String.join(" ", fenParts);
            }

            try {
                String eval = chessLogic1.callAttr("evaluate_position", currentFEN).toString();
                String pawnEval = chessLogic1.callAttr("evaluate_pawn_structure", currentFEN).toString();
                String developmentEval = chessLogic1.callAttr("evaluate_piece_development", currentFEN).toString();
                String kingSafetyEval = chessLogic1.callAttr("evaluate_king_safety", currentFEN).toString();

                analysisText.setText("Evaluation: " + eval);
                pawnText.setText("Pawn Structure Score: " + pawnEval);
                developmentText.setText("Piece Development Score: " + developmentEval);
                kingSafetyText.setText("King Safety Score: " + kingSafetyEval);

                getBestMoveFromAPI(currentFEN);

            } catch (Exception e) {
                Toast.makeText(this, "Analysis error: " + e.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
        builder.show();
    }

    private void getBestMoveFromAPI(String fen) {
        new Thread(() -> {
            try {
                String urlString = "https://lichess.org/api/cloud-eval?fen=" + fen.replace(" ", "%20");
                URL url = new URL(urlString);
                HttpURLConnection connection = (HttpURLConnection) url.openConnection();
                connection.setRequestMethod("GET");

                int responseCode = connection.getResponseCode();
                if (responseCode != HttpURLConnection.HTTP_OK) {
                    runOnUiThread(() ->
                            Toast.makeText(this, "Error: Lichess API returned " + responseCode, Toast.LENGTH_LONG).show()
                    );
                    return;
                }

                BufferedReader reader = new BufferedReader(new InputStreamReader(connection.getInputStream()));
                StringBuilder response = new StringBuilder();
                String line;
                while ((line = reader.readLine()) != null) {
                    response.append(line);
                }
                reader.close();

                JSONObject jsonResponse = new JSONObject(response.toString());
                if (!jsonResponse.has("pvs")) {
                    runOnUiThread(() ->
                            Toast.makeText(this, "No best move data available", Toast.LENGTH_LONG).show()
                    );
                    return;
                }

                JSONArray pvs = jsonResponse.getJSONArray("pvs");
                if (pvs.length() > 0) {
                    JSONObject bestMoveObj = pvs.getJSONObject(0);
                    String bestMove = bestMoveObj.getString("moves").split(" ")[0];

                    runOnUiThread(() -> {
                        Toast.makeText(this, "Best move: " + bestMove, Toast.LENGTH_LONG).show();
                        analysisText.append("\nBest Move: " + bestMove);
                    });
                } else {
                    runOnUiThread(() ->
                            Toast.makeText(this, "No valid moves found", Toast.LENGTH_LONG).show()
                    );
                }
            } catch (Exception e) {
                runOnUiThread(() ->
                        Toast.makeText(this, "API Error: " + e.getMessage(), Toast.LENGTH_LONG).show()
                );
                e.printStackTrace();
            }
        }).start();
    }
}
