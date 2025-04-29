package com.example.chaiss;

import android.app.AlertDialog;
import android.content.Intent;
import android.graphics.drawable.PictureDrawable;
import android.os.Bundle;
import android.util.Log;
import android.widget.FrameLayout;
import android.view.MotionEvent;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;
import android.content.SharedPreferences;
import androidx.appcompat.app.AppCompatActivity;
import com.caverock.androidsvg.PreserveAspectRatio;
import com.caverock.androidsvg.SVG;
import com.caverock.androidsvg.SVGParseException;
import com.chaquo.python.PyObject;
import com.chaquo.python.Python;
import com.chaquo.python.android.AndroidPlatform;
import org.json.JSONArray;
import org.json.JSONObject;
import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import android.widget.LinearLayout;

public class AnalysisActivity extends AppCompatActivity {

    private Python py;
    private PyObject chessLogic1;
    private String currentFEN;
    private ImageView chessBoardImage;
    private TextView analysisText, pawnText, developmentText, kingSafetyText;
    private String selectedSquare = null;
    private boolean isDragging = false;
    private boolean isLocked = false;
    private boolean boardFlipped = false;
    private boolean isFreeMoveMode = true;
    private LockableScrollView scrollView;
    private ImageView dragPiece;
    private boolean isDraggingPiece = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_analysis);

        // Initialize views
        scrollView = findViewById(R.id.scroll_view_analysis);
        chessBoardImage = findViewById(R.id.chess_board);
        analysisText = findViewById(R.id.analysis_text);
        pawnText = findViewById(R.id.pawn_structure_text);
        developmentText = findViewById(R.id.piece_development_text);
        kingSafetyText = findViewById(R.id.king_safety_text);

        // Initialize buttons
        Button addPieceButton = findViewById(R.id.add_piece_button);
        Button lockButton = findViewById(R.id.lock_button);
        Button analyzeButton = findViewById(R.id.analyze_button);
        Button resetButton = findViewById(R.id.reset_button);
        Button deletePieceButton = findViewById(R.id.delete_piece_button);
        Button flipButton = findViewById(R.id.flip_button);
        Button toggleModeButton = findViewById(R.id.toggle_mode_button);
        ImageButton infoButton = findViewById(R.id.info_button);
        ImageButton settingsButton = findViewById(R.id.imageButton2);
        ImageView backArrow = findViewById(R.id.back_arrow);

        // Initialize Python
        if (!Python.isStarted()) {
            Python.start(new AndroidPlatform(this));
        }
        py = Python.getInstance();
        chessLogic1 = py.getModule("chess_logic1");

        // Setup chessboard touch
        chessBoardImage.setOnTouchListener((v, event) -> {
            handleTouch(event);
            return true;
        });

        // Setup buttons
        addPieceButton.setOnClickListener(v -> showPieceSelectionDialog());
        lockButton.setOnClickListener(v -> {
            isLocked = !isLocked;
            lockButton.setText(isLocked ? "Unlock" : "Lock");
            Toast.makeText(this, isLocked ? "Board Locked" : "Board Unlocked", Toast.LENGTH_SHORT).show();
        });
        analyzeButton.setOnClickListener(v -> analyzePosition());
        resetButton.setOnClickListener(v -> {
            currentFEN = chessLogic1.callAttr("create_board").toString();
            updateBoard();
            Toast.makeText(this, "Board Reset", Toast.LENGTH_SHORT).show();
        });
        deletePieceButton.setOnClickListener(v -> showDeletePieceDialog());
        flipButton.setOnClickListener(v -> {
            boardFlipped = !boardFlipped;
            updateBoard();
        });
        toggleModeButton.setOnClickListener(v -> {
            isFreeMoveMode = !isFreeMoveMode;
            String mode = isFreeMoveMode ? "Free Move Mode" : "Legal Move Mode";
            toggleModeButton.setText(mode);
            Toast.makeText(this, "Switched to " + mode, Toast.LENGTH_SHORT).show();
        });
        infoButton.setOnClickListener(v -> showInstructionsDialog());
        settingsButton.setOnClickListener(v -> {
            Intent intent = new Intent(AnalysisActivity.this, SettingsActivity.class);
            intent.putExtra("fen", currentFEN);
            startActivityForResult(intent, 1);
        });
        backArrow.setOnClickListener(v -> finish());

        // Setup dragPiece ImageView
        dragPiece = new ImageView(this);
        dragPiece.setVisibility(View.GONE);
        dragPiece.setScaleX(1.1f);
        dragPiece.setScaleY(1.1f);

        // Attach dragPiece to FrameLayout
        FrameLayout dragLayer = findViewById(R.id.drag_layer);
        FrameLayout.LayoutParams params = new FrameLayout.LayoutParams(100, 100);
        dragLayer.addView(dragPiece, params);

        // Create initial board
        currentFEN = chessLogic1.callAttr("create_board").toString();
        updateBoard();
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == 1 && resultCode == RESULT_OK) {
            if (data != null && data.hasExtra("fen")) {
                currentFEN = data.getStringExtra("fen");
                updateBoard();
            }
        }
    }

    // Show dialog to delete a piece
    private void showDeletePieceDialog() {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Delete Piece");

        final EditText input = new EditText(this);
        input.setHint("Enter square (e.g., e4)");
        builder.setView(input);

        builder.setPositiveButton("Delete", (dialog, which) -> {
            String square = input.getText().toString().trim().toLowerCase();

            if (!square.matches("^[a-h][1-8]$")) {
                Toast.makeText(this, "Invalid square. Use format like e4.", Toast.LENGTH_SHORT).show();
                return;
            }

            try {
                PyObject result = chessLogic1.callAttr("delete_piece", currentFEN, square);
                currentFEN = result.toString();
                updateBoard();
                Toast.makeText(this, "Piece deleted at " + square, Toast.LENGTH_SHORT).show();
            } catch (Exception e) {
                Toast.makeText(this, "Error deleting piece.", Toast.LENGTH_SHORT).show();
                e.printStackTrace();
            }
        });

        builder.setNegativeButton("Cancel", (dialog, which) -> dialog.cancel());

        builder.show();
    }

    // Show dialog to select which piece to add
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

    // Show dialog to input square for placing piece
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

    // Show dialog to select color for the new piece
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

    // Add selected piece to board
    private void addPieceToBoard(String square, String piece) {
        try {
            PyObject result = chessLogic1.callAttr("add_piece", currentFEN, square, piece);

            // Assuming result is a Python tuple (new_fen, message)
            PyObject newFENObj = result.asList().get(0);
            PyObject messageObj = result.asList().get(1);

            String newFEN = newFENObj.toString();
            String message = messageObj.toString();

            if (!newFEN.equals(currentFEN)) {
                currentFEN = newFEN;
                updateBoard();
            }

            Toast.makeText(this, message, Toast.LENGTH_SHORT).show();

        } catch (Exception e) {
            Toast.makeText(this, "Error adding piece: " + e.getMessage(), Toast.LENGTH_SHORT).show();
        }
    }

    // Show instructions about using analysis page
    private void showInstructionsDialog() {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Instructions");
        builder.setMessage("The analysis feature allows users to set up their board however they want. The \"X's\" represent non-pawn pieces still in their original row. This promotes piece development.\n" +
                "\n" +
                "Drag any piece you want to move to any open square to move it. If you want to remove a piece, simply drag any piece on top of it, or you can use our \"Delete Piece\" button. \n" +
                "\n" +
                "If you mistakenly removed a piece, you may add a piece back through the \"Add Piece\" button. If you want to start over, simply press the \"Reset Board\" Button.\n" +
                "\n" +
                "Our analysis feature gives the current score evaluation of the given game by scoring the pieces of both sides. If you analyze with \"White to Move\", a positive number is better for the white position, while a negative number is better for black. If you analyze with \"Black to Move\", a positive number is better for the black position, while a negative number is better for white.  Pawns are worth 1, Knights/Bishops are worth 3, Rooks are worth 5, and Queens are worth 9.\n" +
                "\n" +
                "The lock button stops any possible movement on the board to ensure you have the correct position to analyze. The free move button allows you to drag any piece on any position to quickly help you recreate, replicate, or build a position. The legal move mode enforces legal rules of chess so you must drag the pieces in only legal positions move by move.\n" + "\n" + "For the pawn structure score, it looks at two common weaknesses: Two pawns stacked on the same file, or any pawn with no friendly pawns on adjacent files. These weaknesses will hurt your position, and modify the score in increments of 0.5. A positive number is better for the analyzing position, while a negative number is better for opposing side. 0 indicates a balanced pawn structure.\n" +
                "\n" +
                "For the piece development score, it evaluates how many of each side’s knights and bishops have moved off the back rank into more active squares. These developed pieces are crucial for controlling space and will modify the score in increments of 1. The score is the difference between the number of developed white pieces and developed black pieces. A positive number is better for the analyzing position, while a negative number is better for opposing side. 0 indicates a balanced pawn structure.\n" +
                "\n" +
                "For the king safety score, the engine evaluates how well each king is protected. A king is considered safer when it remains on the back rank, and slightly penalized if it has moved forward. The function also checks whether there are pawns in front of the king by examining the three squares directly in front of it: front-left, front-center, and front-right. For each friendly pawn in those squares, the king earns +0.5 points, reflecting a stronger protective shield. A positive number is better for the analyzing position, while a negative number is better for opposing side. A score of 0 indicates that both kings are equally protected.\n" +
                "\n" +
                "Once you analyze the position, we also provide the next best move based on the all of our data, and who's turn it is to move. (Note: internet access is required for best move)\n");
        builder.setPositiveButton("OK", (dialog, which) -> dialog.dismiss());
        builder.show();
    }

    // Handles touch interactions on the chessboard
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
                if (scrollView != null) scrollView.setScrollingEnabled(false);

                if (selectedSquare != null) {
                    try {
                        String piece = chessLogic1.callAttr("get_piece_at", currentFEN, selectedSquare).toString();
                        if (piece != null && !piece.equals("None")) {
                            int pieceSize = chessBoardImage.getWidth() / 8;
                            int resId = getPieceResource(piece);
                            if (resId != 0) {
                                dragPiece.setImageResource(resId);
                                dragPiece.getLayoutParams().width = pieceSize;
                                dragPiece.getLayoutParams().height = pieceSize;
                                dragPiece.requestLayout();
                                dragPiece.setAlpha(0.8f);
                                dragPiece.bringToFront();
                                dragPiece.setScaleX(1.1f);
                                dragPiece.setScaleY(1.1f);
                                dragPiece.setVisibility(View.VISIBLE);
                                isDraggingPiece = true;
                                int[] boardLocation = new int[2];
                                chessBoardImage.getLocationOnScreen(boardLocation);
                                float boardX = boardLocation[0];
                                float boardY = boardLocation[1];

                                float fingerX = boardX + event.getX();
                                float fingerY = boardY + event.getY();

                                dragPiece.setX(fingerX - pieceSize / 2f);
                                dragPiece.setY(fingerY - pieceSize / 2f - (pieceSize * 2.4f));
                            }
                        }
                    } catch (Exception e) {
                        e.printStackTrace();
                    }
                }
                break;

            case MotionEvent.ACTION_MOVE:
                if (isDraggingPiece) {
                    int[] boardLocation = new int[2];
                    chessBoardImage.getLocationOnScreen(boardLocation);
                    float boardX = boardLocation[0];
                    float boardY = boardLocation[1];

                    float fingerX = boardX + event.getX();
                    float fingerY = boardY + event.getY();

                    dragPiece.setX(fingerX - pieceSize() / 2f);
                    dragPiece.setY(fingerY - pieceSize() / 2f - (pieceSize() * 2.4f));
                }
                break;

            case MotionEvent.ACTION_UP:
                if (scrollView != null) scrollView.setScrollingEnabled(true);

                if (isDraggingPiece) {
                    isDraggingPiece = false;
                    dragPiece.setVisibility(View.GONE);
                    dragPiece.setScaleX(1f);
                    dragPiece.setScaleY(1f);
                    dragPiece.setAlpha(1f);

                    String targetSquare = getSquareFromTouch(x, y);
                    if (targetSquare != null && selectedSquare != null && !selectedSquare.equals(targetSquare)) {
                        movePiece(selectedSquare, targetSquare);
                    }
                    selectedSquare = null;
                    isDragging = false;
                } else {
                    if (selectedSquare != null && square != null && !selectedSquare.equals(square)) {
                        movePiece(selectedSquare, square);
                        selectedSquare = null;
                    } else {
                        selectedSquare = square;
                    }
                    isDragging = false;
                }
                break;
        }
    }

    // Converts touch screen coordinates into a chessboard square nam
    private String getSquareFromTouch(float x, float y) {
        int boardSize = chessBoardImage.getWidth();
        int squareSize = boardSize / 8;
        int col, row;
        if (boardFlipped) {
            // In a flipped board, the leftmost pixel corresponds to file 'h'
            col = 7 - (int)(x / squareSize);
            // And the top corresponds to rank 1 (so row is calculated normally)
            row = (int)(y / squareSize);
        } else {
            col = (int)(x / squareSize);
            row = 7 - (int)(y / squareSize);
        }
        if (col < 0 || col > 7 || row < 0 || row > 7) {
            return null;
        }
        char file = (char) ('a' + col);
        int rank = row + 1;
        return "" + file + rank;
    }

    // Updates the displayed chessboard based on the current FEN and theme settings
    private void updateBoard() {
        new Thread(() -> {
            try {
                SharedPreferences prefs = getSharedPreferences("AppSettings", MODE_PRIVATE);
                String currentTheme = prefs.getString("boardTheme", "classic");
                ChessEngine engine = new ChessEngine();
                String boardSvg = engine.renderAnalysisBoardWithTheme(currentFEN, currentTheme, boardFlipped);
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

    // Prompts user to select whose turn it is to move, then analyzes the current board position
    private void analyzePosition() {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Select Turn");
        builder.setItems(new String[]{"White to Move", "Black to Move"}, (dialog, which) -> {
            String[] fenParts = currentFEN.split(" ");
            boolean isWhiteToMove = (which == 0);
            if (fenParts.length > 1) {
                fenParts[1] = isWhiteToMove ? "w" : "b";
                currentFEN = String.join(" ", fenParts);
            }
            try {
                String legality = chessLogic1.callAttr("validate_fen", currentFEN).toString();
                if (!legality.equals("OK")) {
                    Toast.makeText(this, legality, Toast.LENGTH_LONG).show();
                    analysisText.setText("Evaluation: 0.0\nBest Move:");
                    pawnText.setText("Pawn Structure Score: 0.0");
                    developmentText.setText("Piece Development Score: 0.0");
                    kingSafetyText.setText("King Safety Score: 0.0");
                    return;
                }
                double eval = Double.parseDouble(chessLogic1.callAttr("evaluate_position", currentFEN).toString());
                double pawnScore = Double.parseDouble(chessLogic1.callAttr("evaluate_pawn_structure", currentFEN).toString());
                double devScore = Double.parseDouble(chessLogic1.callAttr("evaluate_piece_development", currentFEN).toString());
                double kingScore = Double.parseDouble(chessLogic1.callAttr("evaluate_king_safety", currentFEN).toString());
                if (!isWhiteToMove) {
                    eval *= -1;
                    pawnScore *= -1;
                    devScore *= -1;
                    kingScore *= -1;
                }
                if (eval == -0.0) eval = 0.0;
                if (pawnScore == -0.0) pawnScore = 0.0;
                if (devScore == -0.0) devScore = 0.0;
                if (kingScore == -0.0 || Double.isInfinite(kingScore)) kingScore = 0.0;
                analysisText.setText(String.format("Evaluation: %.1f", eval));
                pawnText.setText(String.format("Pawn Structure Score: %.1f", pawnScore));
                developmentText.setText(String.format("Piece Development Score: %.1f", devScore));
                kingSafetyText.setText(String.format("King Safety Score: %.1f", kingScore));
                getBestMoveFromAPI(currentFEN);
            } catch (Exception e) {
                Toast.makeText(this, "Analysis error: " + e.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
        builder.show();
    }

    // Sends the current board position (FEN)
    private void getBestMoveFromAPI(String fen) {
        new Thread(() -> {
            try {
                JSONObject requestData = new JSONObject();
                requestData.put("fen", fen);
                requestData.put("variants", 1);
                requestData.put("depth", 12);
                requestData.put("maxThinkingTime", 50);

                URL url = new URL("https://chess-api.com/v1");
                HttpURLConnection connection = (HttpURLConnection) url.openConnection();
                connection.setRequestMethod("POST");
                connection.setDoOutput(true);
                connection.setRequestProperty("Content-Type", "application/json");
                connection.getOutputStream().write(requestData.toString().getBytes("UTF-8"));

                int responseCode = connection.getResponseCode();
                if (responseCode != HttpURLConnection.HTTP_OK) {
                    runOnUiThread(() ->
                            Toast.makeText(this, "Illegal Position", Toast.LENGTH_LONG).show()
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

                // Check for valid move
                if (jsonResponse.has("move")) {
                    String bestMove = jsonResponse.getString("move");
                    if (bestMove == null || bestMove.trim().isEmpty()) {
                        runOnUiThread(() ->
                                Toast.makeText(this, "Illegal Position", Toast.LENGTH_LONG).show()
                        );
                        return;
                    }

                    runOnUiThread(() -> {
                        Toast.makeText(this, "Best move: " + bestMove, Toast.LENGTH_LONG).show();
                        analysisText.append("\nBest Move: " + bestMove);
                    });
                } else {
                    runOnUiThread(() ->
                            Toast.makeText(this, "Illegal Position", Toast.LENGTH_LONG).show()
                    );
                }

            } catch (Exception e) {
                runOnUiThread(() ->
                        Toast.makeText(this, "Illegal Position", Toast.LENGTH_LONG).show()
                );
                e.printStackTrace();
            }
        }).start();
    }

    // Returns the drawable resource ID
    private int getPieceResource(String piece) {
        switch (piece) {
            case "P": return R.drawable.wpawn;
            case "R": return R.drawable.wrook;
            case "N": return R.drawable.wknight;
            case "B": return R.drawable.wbishop;
            case "Q": return R.drawable.wqueen;
            case "K": return R.drawable.wking;
            case "p": return R.drawable.bpawn;
            case "r": return R.drawable.brook;
            case "n": return R.drawable.bknight;
            case "b": return R.drawable.bbishop;
            case "q": return R.drawable.bqueen;
            case "k": return R.drawable.bking;
            default: return 0;
        }
    }

    // Moves a piece from one square to another
    private void movePiece(String fromSquare, String toSquare) {
        try {
            if (isFreeMoveMode) {
                // Free move mode: allow dragging any piece anywhere
                PyObject result = chessLogic1.callAttr("move_piece_anywhere", currentFEN, fromSquare, toSquare);
                currentFEN = result.toString();
                updateBoard();
            } else {
                // Legal move mode: enforce legal moves only
                PyObject isLegal = chessLogic1.callAttr("is_legal_move", currentFEN, fromSquare, toSquare);
                if (isLegal.toBoolean()) {
                    String moveUci = fromSquare + toSquare;
                    PyObject result = chessLogic1.callAttr("make_move", currentFEN, moveUci);
                    currentFEN = result.toString();
                    updateBoard();
                } else {
                    Toast.makeText(this, "Illegal move!", Toast.LENGTH_SHORT).show();
                }
            }
        } catch (Exception e) {
            Toast.makeText(this, "Move error: " + e.getMessage(), Toast.LENGTH_SHORT).show();
            e.printStackTrace();
        }
    }
    private int pieceSize() {
        return chessBoardImage.getWidth() / 8;
    }

}
