package com.example.chaiss;

/**
 * HardActivity handles the hard difficulty using external api from chess-api.com
 * includes premoving, sound effects, and dragging-dropping pieces
 *
 * Renders board using FEN values and sends those values to get the best move based on the position
 * Requires internet connection
 */

import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.drawable.PictureDrawable;
import org.json.JSONObject;
import android.media.AudioAttributes;
import android.media.SoundPool;
import android.os.Bundle;
import android.util.Log;
import android.view.MotionEvent;
import android.view.View;
import android.view.Window;
import android.view.WindowManager;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;
import android.widget.LinearLayout;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import com.caverock.androidsvg.PreserveAspectRatio;
import com.caverock.androidsvg.SVG;
import com.caverock.androidsvg.SVGParseException;
import com.chaquo.python.PyObject;
import com.chaquo.python.Python;
import com.chaquo.python.android.AndroidPlatform;
import com.google.android.flexbox.FlexboxLayout;
import android.os.Handler;
import android.os.Looper;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.util.Map;
import java.util.HashMap;
import androidx.core.content.res.ResourcesCompat;
import android.graphics.Typeface;
import android.graphics.Color;

public class HardActivity extends AppCompatActivity {
    private boolean userIsWhite;
    private LockableScrollView scrollView;
    private ImageView dragPiece;
    private boolean isDraggingPiece = false;
    private float dragOffsetX = 0, dragOffsetY = 0;
    private boolean isSoundEnabled;
    private int retries = 5;
    private Python py;
    private PyObject chessLogic;
    private String currentFEN;
    private ImageView chessBoardImage;
    private String selectedSquare = null;
    private List<String> legalMoves = null;
    private View overlayContainer;
    private View overlayMenu;
    private SoundPool soundPool;
    private int moveSoundId;
    private RecyclerView moveFeedRecyclerView;
    private MoveFeedAdapter moveFeedAdapter;
    private List<MoveItem> moveFeedList;
    private int moveCounter = 1;
    private TextView capturedWhiteText, capturedBlackText;
    private List<String> capturedWhitePieces = new ArrayList<>();
    private List<String> capturedBlackPieces = new ArrayList<>();
    private FlexboxLayout whiteCapturesLayout;
    private FlexboxLayout blackCapturesLayout;
    private boolean boardFlipped = false;
    private PremoveManager premoveManager = new PremoveManager();
    private boolean gameOver = false;

    private static final Map<String, Integer> PIECE_IMAGES = new HashMap<>();
    static {
        // White pieces
        PIECE_IMAGES.put("P", R.drawable.wpawn);
        PIECE_IMAGES.put("R", R.drawable.wrook);
        PIECE_IMAGES.put("N", R.drawable.wknight);
        PIECE_IMAGES.put("B", R.drawable.wbishop);
        PIECE_IMAGES.put("Q", R.drawable.wqueen);
        PIECE_IMAGES.put("K", R.drawable.wking);

        // Black pieces
        PIECE_IMAGES.put("p", R.drawable.bpawn);
        PIECE_IMAGES.put("r", R.drawable.brook);
        PIECE_IMAGES.put("n", R.drawable.bknight);
        PIECE_IMAGES.put("b", R.drawable.bbishop);
        PIECE_IMAGES.put("q", R.drawable.bqueen);
        PIECE_IMAGES.put("k", R.drawable.bking);
    }

    // Initializes board, pieces, settings, and feed
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_play);
        scrollView = findViewById(R.id.scroll_container);
        SharedPreferences prefs = getSharedPreferences("AppSettings", MODE_PRIVATE);
        isSoundEnabled = prefs.getBoolean("soundEnabled", true);

        if (!Python.isStarted()) {
            Python.start(new AndroidPlatform(this));
        }
        py = Python.getInstance();
        chessLogic = py.getModule("chess_logic");
        capturedWhiteText = findViewById(R.id.capturedWhiteText);
        capturedBlackText = findViewById(R.id.capturedBlackText);
        whiteCapturesLayout = findViewById(R.id.whiteCapturesLayout);
        blackCapturesLayout = findViewById(R.id.blackCapturesLayout);
        chessBoardImage = findViewById(R.id.chess_board);
        ImageView backArrow = findViewById(R.id.back_arrow);
        dragPiece = new ImageView(this);
        addContentView(dragPiece, new LinearLayout.LayoutParams(0, 0));
        dragPiece.setVisibility(View.GONE);
        AudioAttributes audioAttributes = new AudioAttributes.Builder()
                .setUsage(AudioAttributes.USAGE_GAME)
                .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                .build();
        soundPool = new SoundPool.Builder()
                .setMaxStreams(1)
                .setAudioAttributes(audioAttributes)
                .build();
        moveSoundId = soundPool.load(this, R.raw.piece_move, 1);
        backArrow.setOnClickListener(v -> finish());
        currentFEN = chessLogic.callAttr("create_board").toString();
        updateBoard();
        chessBoardImage.setOnTouchListener((v, event) -> {
            switch (event.getAction()) {
                case MotionEvent.ACTION_DOWN:
                    if (scrollView != null) {
                        scrollView.setScrollingEnabled(false);
                    }
                    handleTouch(event.getX(), event.getY());
                    break;
                case MotionEvent.ACTION_MOVE:
                    if (selectedSquare != null) {
                        if (!isDraggingPiece) {
                            int pieceSize = chessBoardImage.getWidth() / 8;
                            String piece = getPieceAtSquare(selectedSquare);
                            if (piece != null && PIECE_IMAGES.containsKey(piece)) {
                                dragPiece.setImageResource(PIECE_IMAGES.get(piece));
                            }
                            dragPiece.getLayoutParams().width = pieceSize;
                            dragPiece.getLayoutParams().height = pieceSize;
                            dragPiece.requestLayout();
                            dragPiece.setVisibility(View.VISIBLE);
                            isDraggingPiece = true;
                        }
                        dragPiece.setX(event.getRawX() - pieceSize() / 2);
                        dragPiece.setY(event.getRawY() - pieceSize() / 2);
                    }
                    break;
                case MotionEvent.ACTION_UP:
                    if (scrollView != null) {
                        scrollView.setScrollingEnabled(true);
                    }
                    if (isDraggingPiece) {
                        isDraggingPiece = false;
                        dragPiece.setVisibility(View.GONE);
                        String destinationSquare = getSquareFromTouch(event.getX(), event.getY());
                        if (destinationSquare != null && selectedSquare != null) {
                            if (isPawnPromotion(selectedSquare, destinationSquare)) {
                                showPromotionDialog(selectedSquare + destinationSquare);
                            } else {
                                makeMove(selectedSquare + destinationSquare);
                            }
                        }
                        selectedSquare = null;
                        legalMoves = null;
                        updateBoard();
                    }
                    break;
            }
            return true;
        });
        overlayContainer = findViewById(R.id.overlay_container);
        overlayMenu = findViewById(R.id.overlay_menu);
        Button btnSettings = findViewById(R.id.btn_settings);
        Button btnMainMenu = findViewById(R.id.btn_main_menu);
        ImageView optionsButton = findViewById(R.id.options_button);
        optionsButton.setOnClickListener(v -> {
            if (overlayContainer.getVisibility() == View.VISIBLE) {
                overlayContainer.setVisibility(View.GONE);
            } else {
                overlayContainer.setVisibility(View.VISIBLE);
            }
        });
        overlayContainer.setOnClickListener(v -> overlayContainer.setVisibility(View.GONE));
        overlayMenu.setOnClickListener(v -> {});
        btnSettings.setOnClickListener(v -> {
            Intent intent = new Intent(HardActivity.this, SettingsActivity.class);
            startActivityForResult(intent, 1);
            overlayContainer.setVisibility(View.GONE);
        });
        btnMainMenu.setOnClickListener(v -> {
            Intent intent = new Intent(HardActivity.this, MainMenu.class);
            startActivity(intent);
            finish();
        });
        moveFeedRecyclerView = findViewById(R.id.move_feed_recycler_view);
        moveFeedList = new ArrayList<>();
        moveFeedAdapter = new MoveFeedAdapter(moveFeedList);
        moveFeedRecyclerView.setAdapter(moveFeedAdapter);
        moveFeedRecyclerView.setLayoutManager(new LinearLayoutManager(this));
        showColorSelectionDialog();
    }

    private void showGameOverDialog(String result) {
        gameOver = true;
        AlertDialog dialog = new AlertDialog.Builder(this)
                .setTitle("Game Over")
                .setMessage("The game is over. " + result + "\nWould you like to rematch?")
                .setPositiveButton("Rematch", (d, w) -> startRematch())
                .setNegativeButton("Exit", null)
                .create();
        dialog.setOnShowListener(dlg -> {
            Typeface font = ResourcesCompat.getFont(this, R.font.joti_one);
            Window win = dialog.getWindow();
            if (win != null) {
                win.clearFlags(WindowManager.LayoutParams.FLAG_DIM_BEHIND);
                win.setBackgroundDrawableResource(android.R.color.black);
            }

            TextView title = dialog.findViewById(
                    getResources().getIdentifier("alertTitle", "id", "android"));
            if (title != null) {
                title.setTextColor(Color.WHITE);
                title.setTypeface(font);
            }
            TextView msg = dialog.findViewById(android.R.id.message);
            if (msg != null) {
                msg.setTextColor(Color.WHITE);
                msg.setTypeface(font);
            }
            Button positive = dialog.getButton(AlertDialog.BUTTON_POSITIVE);
            Button negative = dialog.getButton(AlertDialog.BUTTON_NEGATIVE);

            if (positive != null) {
                positive.setTextColor(Color.WHITE);
                positive.setTypeface(font);
            }
            if (negative != null) {
                negative.setTextColor(Color.WHITE);
                negative.setTypeface(font);
                negative.setOnClickListener(v -> dialog.dismiss());
            }
        });
        dialog.show();
    }

    private void startRematch() {
        gameOver = false;
        currentFEN = chessLogic.callAttr("create_board").toString();
        selectedSquare = null;
        legalMoves = null;
        updateBoard();
        if (moveFeedAdapter != null) {
            moveFeedAdapter.clearMoves();
        }
        moveCounter = 1;

        capturedWhitePieces.clear();
        capturedBlackPieces.clear();
        updateCapturedPiecesUI();
    }
    // Handles premoving and sensors for touch for all purposes
    private void handleTouch(float x, float y) {
        if (gameOver) return;
        String square = getSquareFromTouch(x, y);
        if (square == null) return;

        if (isBotTurn()) {
            if (selectedSquare == null) {
                selectedSquare = square;
                Toast.makeText(this, "Premove: selected " + selectedSquare, Toast.LENGTH_SHORT).show();
            } else {
                if (selectedSquare.equals(square)) {
                    selectedSquare = null;
                    premoveManager.clearPremove();
                    Toast.makeText(this, "Premove canceled", Toast.LENGTH_SHORT).show();
                    updateBoard();
                } else {
                    String premove = selectedSquare + square;
                    premoveManager.setPremove(selectedSquare, square);
                    Toast.makeText(this, "Premove set: " + premove, Toast.LENGTH_SHORT).show();
                    selectedSquare = null;
                    legalMoves = null;
                    updateBoard();
                }
            }
            return;
        }
        if (selectedSquare == null) {
            selectedSquare = square;
            try {
                PyObject legalMovesPy = chessLogic.callAttr("get_legal_moves_from_square", currentFEN, selectedSquare);
                List<String> moves = new ArrayList<>();
                for (PyObject move : legalMovesPy.asList()) moves.add(move.toString());
                if (moves.isEmpty()) {
                    Toast.makeText(this, "No legal moves from " + selectedSquare, Toast.LENGTH_SHORT).show();
                    selectedSquare = null;
                } else {
                    this.legalMoves = moves;
                    updateBoard();
                }
            } catch (Exception e) {
                Toast.makeText(this, "Error finding legal moves: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                selectedSquare = null;
            }
        } else {
            String move = selectedSquare + square;
            if (isPawnPromotion(selectedSquare, square)) {
                showPromotionDialog(move);
            } else {
                makeMove(move);
            }
        }
    }

    private boolean isPawnPromotion(String from, String to) {
        int fromRank = Character.getNumericValue(from.charAt(1));
        int toRank = Character.getNumericValue(to.charAt(1));
        boolean isWhitePromotion, isBlackPromotion;
        if (userIsWhite) {
            isWhitePromotion = (fromRank == 7 && toRank == 8);
            isBlackPromotion = false;
        } else {
            isWhitePromotion = false;
            isBlackPromotion = (fromRank == 2 && toRank == 1);
        }
        if (!isWhitePromotion && !isBlackPromotion) {
            return false;
        }
        try {
            PyObject isPawn = chessLogic.callAttr("is_pawn", currentFEN, from);
            return isPawn.toBoolean();
        } catch (Exception e) {
            Log.e("ChessApp", "Error checking if piece is a pawn: " + e.getMessage());
            return false;
        }
    }

    private void showPromotionDialog(String move) {
        final String[] promotionPieces = {"q", "r", "b", "n"};
        new AlertDialog.Builder(this)
                .setTitle("Choose Promotion Piece")
                .setItems(new CharSequence[]{"Queen", "Rook", "Bishop", "Knight"}, (dialog, which) -> {
                    String promotionMove = move + promotionPieces[which];
                    makeMove(promotionMove);
                })
                .show();
    }

    private void handleCapturedPiece(String capturedSymbol) {
        if (!PIECE_IMAGES.containsKey(capturedSymbol)) {
            return;
        }
        int imageRes = PIECE_IMAGES.get(capturedSymbol);
        ImageView pieceImage = new ImageView(this);
        pieceImage.setImageResource(imageRes);

        int sizeInDp = 20;
        float scale = getResources().getDisplayMetrics().density;
        int sizeInPx = (int) (sizeInDp * scale + 0.5f);

        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(sizeInPx, sizeInPx);
        pieceImage.setLayoutParams(params);
        pieceImage.setAdjustViewBounds(true);
        pieceImage.setScaleType(ImageView.ScaleType.FIT_CENTER);
        boolean whitePiece = Character.isUpperCase(capturedSymbol.charAt(0));

        if ((whitePiece && !boardFlipped) || (!whitePiece && boardFlipped)) {
            capturedWhitePieces.add(capturedSymbol);
            whiteCapturesLayout.addView(pieceImage);
        } else {
            capturedBlackPieces.add(capturedSymbol);
            blackCapturesLayout.addView(pieceImage);
        }

        updateCapturedPiecesUI();
    }

    private void updateCapturedPiecesUI() {
        capturedWhiteText.setText("");
        capturedBlackText.setText("");
    }

    // Handles logic behind all legal moves for pieces
    private void makeMove(String move) {
        try {
            char turnBefore = currentFEN.split(" ")[1].charAt(0);
            PyObject result = chessLogic.callAttr("make_move", currentFEN, move);
            List<PyObject> tuple = result.asList();
            String newFen = tuple.get(0).toString();
            String capturedSymbol = tuple.get(1).toString();
            char turnAfter = newFen.split(" ")[1].charAt(0);
            if (turnBefore == turnAfter) {
                Toast.makeText(this, "Invalid move: Move did not change the turn", Toast.LENGTH_SHORT).show();
                selectedSquare = null;
                legalMoves = null;
                updateBoard();
                return;
            }
            currentFEN = newFen;
            Log.d("ChessApp", "After move, FEN = " + currentFEN + ", next turn = " + turnAfter);
            if (!capturedSymbol.isEmpty()) {
                handleCapturedPiece(capturedSymbol);
            }
            if (soundPool != null) {
                soundPool.play(moveSoundId, 1, 1, 0, 0, 1);
            }
            String currentPlayer = (moveCounter % 2 == 1) ? "White" : "Black";
            if (moveFeedAdapter != null) {
                MoveItem moveItem = new MoveItem(moveCounter, currentPlayer, move);
                moveFeedAdapter.addMove(moveItem);
                moveFeedRecyclerView.smoothScrollToPosition(moveFeedAdapter.getItemCount() - 1);
            }
            moveCounter++;
            selectedSquare = null;
            legalMoves = null;
            updateBoard();
            if (isBotTurn()) {
                new Handler(Looper.getMainLooper()).postDelayed(this::makeBestAIMove, 2000);
            } else {
                checkAndPlayPremove();
            }
        } catch (Exception e) {
            Toast.makeText(this, "Invalid move: " + e.getMessage(), Toast.LENGTH_SHORT).show();
            selectedSquare = null;
            legalMoves = null;
            updateBoard();
        }
    }

    private String getSquareFromTouch(float x, float y) {
        int[] location = new int[2];
        chessBoardImage.getLocationOnScreen(location);
        int boardLeft = location[0];
        int boardTop = location[1];
        int boardSize = chessBoardImage.getWidth(); // assumes square board
        float localX = x;
        float localY = y;
        int squareSize = boardSize / 8;
        int col = (int) (localX / squareSize);
        int row = (int) (localY / squareSize);

        if (col < 0 || col > 7 || row < 0 || row > 7) {
            return null;
        }
        if (boardFlipped) {
            col = 7 - col;
            row = row;
        } else {
            row = 7 - row;
        }
        char file = (char) ('a' + col);
        int rank = row + 1;
        Log.d("TouchSquare", "Touched: file=" + file + ", rank=" + rank + " -> " + file + rank);
        return "" + file + rank;
    }

    // Analyzes the FEN of the current position
    private void updateBoard() {
        new Thread(() -> {
            try {
                SharedPreferences prefs = getSharedPreferences("AppSettings", MODE_PRIVATE);
                String currentTheme = prefs.getString("boardTheme", "classic");
                String[] legalMovesArray = null;
                if (selectedSquare != null && legalMoves != null) {
                    legalMovesArray = legalMoves.toArray(new String[0]);
                }
                String[] premove = null;
                if (premoveManager.hasPremove()) {
                    String premoveStr = premoveManager.getPremove();
                    if (premoveStr != null && premoveStr.length() >= 4) {
                        premove = new String[] { premoveStr.substring(0, 2), premoveStr.substring(2, 4) };
                    }
                }
                ChessEngine engine = new ChessEngine();
                String boardSvg;
                if (selectedSquare != null && legalMovesArray != null) {
                    boardSvg = engine.renderBoardWithTheme(currentFEN, selectedSquare, legalMovesArray, currentTheme, boardFlipped, premove);
                } else {
                    boardSvg = engine.renderBoardWithTheme(currentFEN, null, null, currentTheme, boardFlipped, premove);
                }
                runOnUiThread(() -> {
                    try {
                        SVG svg = SVG.getFromString(boardSvg);
                        svg.setDocumentWidth("100%");
                        svg.setDocumentHeight("100%");
                        svg.setDocumentPreserveAspectRatio(PreserveAspectRatio.LETTERBOX);
                        chessBoardImage.setLayerType(View.LAYER_TYPE_SOFTWARE, null);
                        chessBoardImage.setImageDrawable(new PictureDrawable(svg.renderToPicture()));
                        if (!gameOver) {
                            PyObject gameResult = chessLogic.callAttr("check_game_result", currentFEN);
                            if (!gameResult.toString().equals("Game still in progress")) {
                                new Handler(Looper.getMainLooper()).postDelayed(() -> {
                                    showGameOverDialog(gameResult.toString());
                                }, 300);
                            }
                        }
                    } catch (SVGParseException e) {
                        Toast.makeText(this, "Error rendering board: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                        e.printStackTrace();
                    }
                });
            } catch (Exception e) {
                runOnUiThread(() -> Toast.makeText(this, "Error rendering board: " + e.getMessage(), Toast.LENGTH_LONG).show());
                e.printStackTrace();
            }
        }).start();
    }

    @Override
    protected void onSaveInstanceState(Bundle outState) {
        super.onSaveInstanceState(outState);
        outState.putString("currentFEN", currentFEN);
        outState.putString("selectedSquare", selectedSquare);
        if (legalMoves != null) {
            outState.putStringArrayList("legalMoves", new ArrayList<>(legalMoves));
        }
    }

    @Override
    protected void onRestoreInstanceState(Bundle savedInstanceState) {
        super.onRestoreInstanceState(savedInstanceState);
        currentFEN = savedInstanceState.getString("currentFEN");
        selectedSquare = savedInstanceState.getString("selectedSquare");
        legalMoves = savedInstanceState.getStringArrayList("legalMoves");
        updateBoard();
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (soundPool != null) {
            soundPool.release();
            soundPool = null;
        }
    }

    // Key function in using API and JSON to get the best move for bot
    private void makeBestAIMove() {
        new Thread(() -> {
            try {
                if (retries <= 0) {
                    runOnUiThread(() -> Toast.makeText(HardActivity.this, "Bot failed to make a valid move after multiple tries.", Toast.LENGTH_LONG).show());
                    return;
                }
                JSONObject requestData = new JSONObject();
                requestData.put("fen", currentFEN);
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
                    retries--;
                    runOnUiThread(() -> Toast.makeText(HardActivity.this, "Error: API returned " + responseCode, Toast.LENGTH_LONG).show());
                    makeRandomMove();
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
                if (jsonResponse.has("move")) {
                    String bestMove = jsonResponse.getString("move");
                    runOnUiThread(() -> makeMove(bestMove));
                } else {
                    retries--;
                    runOnUiThread(() -> Toast.makeText(HardActivity.this, "No valid moves found", Toast.LENGTH_LONG).show());
                    makeRandomMove();
                }
            } catch (Exception e) {
                retries--;
                runOnUiThread(() -> Toast.makeText(HardActivity.this, "No internet access. Please connect to play hard bot.", Toast.LENGTH_LONG).show());
                e.printStackTrace();
                makeRandomMove();
            }
        }).start();
    }

    // Random move in case API fails
    private void makeRandomMove() {
        try {
            PyObject legalMovesPy = chessLogic.callAttr("get_legal_moves", currentFEN);
            List<String> legalMovesList = new ArrayList<>();
            for (PyObject move : legalMovesPy.asList()) {
                legalMovesList.add(move.toString());
            }
            if (legalMovesList.isEmpty()) {
                runOnUiThread(() -> showGameOverDialog("No moves available. Game Over."));
                return;
            }
            Random random = new Random();
            String randomMove = legalMovesList.get(random.nextInt(legalMovesList.size()));
            runOnUiThread(() -> makeMove(randomMove));
        } catch (Exception e) {
            runOnUiThread(() -> Toast.makeText(HardActivity.this, "Error selecting random move: " + e.getMessage(), Toast.LENGTH_LONG).show());
            e.printStackTrace();
        }
    }

    private void showColorSelectionDialog() {
        AlertDialog dialog = new AlertDialog.Builder(this)
                .setTitle("Choose Your Color")
                .setMessage("Do you want to play as White or Black?")
                .setPositiveButton("White", (dialogInterface, which) -> {
                    userIsWhite = true;
                    boardFlipped = false;
                    startGame();
                })
                .setNegativeButton("Black", (dialogInterface, which) -> {
                    userIsWhite = false;
                    boardFlipped = true;
                    startGame();
                    new Handler(Looper.getMainLooper()).postDelayed(this::makeBestAIMove, 2000);
                })
                .setCancelable(false)
                .create();

        dialog.setOnShowListener(dialogInterface -> {
            Typeface jotiFont = ResourcesCompat.getFont(this, R.font.joti_one);
            dialog.getWindow().setBackgroundDrawableResource(android.R.color.black);
            int titleId = getResources().getIdentifier("alertTitle", "id", "android");
            TextView title = dialog.findViewById(titleId);
            if (title != null) {
                title.setTextColor(Color.WHITE);
                title.setTypeface(jotiFont);
            }
            TextView message = dialog.findViewById(android.R.id.message);
            if (message != null) {
                message.setTextColor(Color.WHITE);
                message.setTypeface(jotiFont);
            }
            Button positiveButton = dialog.getButton(AlertDialog.BUTTON_POSITIVE);
            Button negativeButton = dialog.getButton(AlertDialog.BUTTON_NEGATIVE);
            if (positiveButton != null) {
                positiveButton.setTextColor(Color.WHITE);
                positiveButton.setTypeface(jotiFont);
            }
            if (negativeButton != null) {
                negativeButton.setTextColor(Color.WHITE);
                negativeButton.setTypeface(jotiFont);
            }
        });
        dialog.show();
    }

    // Starts game after color selection. Also handles piece selection and scrolling of board
    private void startGame() {
        currentFEN = chessLogic.callAttr("create_board").toString();
        updateBoard();
        chessBoardImage.setOnTouchListener((v, event) -> {
            switch (event.getAction()) {
                case MotionEvent.ACTION_DOWN:
                    if (scrollView != null) {
                        scrollView.setScrollingEnabled(false);
                    }
                    handleTouch(event.getX(), event.getY());
                    break;
                case MotionEvent.ACTION_MOVE:
                    if (selectedSquare != null) {
                        if (!isDraggingPiece) {
                            int pieceSize = chessBoardImage.getWidth() / 8;
                            String piece = getPieceAtSquare(selectedSquare);
                            if (piece != null && PIECE_IMAGES.containsKey(piece)) {
                                dragPiece.setImageResource(PIECE_IMAGES.get(piece));
                            }
                            dragPiece.getLayoutParams().width = pieceSize;
                            dragPiece.getLayoutParams().height = pieceSize;
                            dragPiece.requestLayout();
                            dragPiece.setAlpha(0.8f);
                            dragPiece.bringToFront();
                            dragPiece.setVisibility(View.VISIBLE);
                            dragPiece.setScaleX(1.1f);
                            dragPiece.setScaleY(1.1f);
                            dragPiece.setAlpha(0.8f);
                            isDraggingPiece = true;
                        }
                        int[] boardLocation = new int[2];
                        chessBoardImage.getLocationOnScreen(boardLocation);
                        float boardX = boardLocation[0];
                        float boardY = boardLocation[1];

                        float fingerX = boardX + event.getX();
                        float fingerY = boardY + event.getY();

                        dragPiece.setX(fingerX - pieceSize() / 2);
                        dragPiece.setY(fingerY - pieceSize() / 2 - (pieceSize() * 2.4f));
                    }
                    break;
                case MotionEvent.ACTION_UP:
                    if (scrollView != null) {
                        scrollView.setScrollingEnabled(true);
                    }
                    if (isDraggingPiece) {
                        isDraggingPiece = false;
                        dragPiece.setVisibility(View.GONE);
                        dragPiece.setScaleX(1f);
                        dragPiece.setScaleY(1f);
                        dragPiece.setAlpha(1f);
                        String destinationSquare = getSquareFromTouch(event.getX(), event.getY());
                        if (destinationSquare != null && selectedSquare != null) {
                            if (isBotTurn()) {
                                String premove = selectedSquare + destinationSquare;
                                premoveManager.setPremove(selectedSquare, destinationSquare);
                                Toast.makeText(this, "Premove set: " + premove, Toast.LENGTH_SHORT).show();
                            } else {
                                if (isPawnPromotion(selectedSquare, destinationSquare)) {
                                    showPromotionDialog(selectedSquare + destinationSquare);
                                } else {
                                    makeMove(selectedSquare + destinationSquare);
                                }
                            }
                        }
                        selectedSquare = null;
                        legalMoves = null;
                        updateBoard();
                    }
                    break;
            }
            return true;
        });
    }

    private void checkAndPlayPremove() {
        if (!premoveManager.hasPremove()) return;

        try {
            PyObject legalMovesPy = chessLogic.callAttr("get_legal_moves", currentFEN);
            List<String> legalMovesList = new ArrayList<>();
            for (PyObject move : legalMovesPy.asList()) legalMovesList.add(move.toString());

            if (premoveManager.isPremoveLegal(legalMovesList)) {
                String move = premoveManager.getPremove();
                premoveManager.clearPremove();
                Toast.makeText(this, "Premove played: " + move, Toast.LENGTH_SHORT).show();
                makeMove(move);
            } else {
                Toast.makeText(this, "Premove was illegal. Discarded.", Toast.LENGTH_SHORT).show();
                premoveManager.clearPremove();
                updateBoard();
            }
        } catch (Exception e) {
            Toast.makeText(this, "Premove error: " + e.getMessage(), Toast.LENGTH_SHORT).show();
            premoveManager.clearPremove();
            updateBoard();
        }
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);

        if (requestCode == 1) {
            // Refresh board theme
            updateBoard();

            // Refresh sound setting
            SharedPreferences prefs = getSharedPreferences("AppSettings", MODE_PRIVATE);
            isSoundEnabled = prefs.getBoolean("soundEnabled", true);

            Toast.makeText(this, "Settings updated!", Toast.LENGTH_SHORT).show();
        }
    }


    private boolean isBotTurn() {
        char currentTurn = currentFEN.split(" ")[1].charAt(0);
        Log.d("ChessApp", "isBotTurn() called: currentTurn = " + currentTurn);
        return (userIsWhite && currentTurn == 'b') || (!userIsWhite && currentTurn == 'w');
    }
    private int pieceSize() {
        return chessBoardImage.getWidth() / 8;
    }
    private String getPieceAtSquare(String square) {
        try {
            PyObject result = chessLogic.callAttr("get_piece_at", currentFEN, square);
            String piece = result.toString();
            if (piece.isEmpty() || piece.equals("None")) {
                return null;
            }
            return piece;
        } catch (Exception e) {
            return null;
        }
    }
    private int getBoardTopPadding() {
        int[] boardLocation = new int[2];
        chessBoardImage.getLocationOnScreen(boardLocation);
        return boardLocation[1];
    }
}
