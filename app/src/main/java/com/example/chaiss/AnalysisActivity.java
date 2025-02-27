package com.example.chaiss;

import android.graphics.drawable.PictureDrawable;
import android.os.Bundle;
import android.util.Log;
import android.view.MotionEvent;
import android.view.View;
import android.widget.ImageView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;

import com.caverock.androidsvg.SVG;
import com.caverock.androidsvg.PreserveAspectRatio;
import com.caverock.androidsvg.SVGParseException;
import com.chaquo.python.PyObject;
import com.chaquo.python.Python;
import com.chaquo.python.android.AndroidPlatform;

 public class AnalysisActivity extends AppCompatActivity {

    private Python py;
    private PyObject chessLogic;
    private String currentFEN;
    private ImageView chessBoardImage;
    private String selectedSquare = null;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_analysis);

        if (!Python.isStarted()) {
            Python.start(new AndroidPlatform(this));
        }
        py = Python.getInstance();
        chessLogic = py.getModule("chess_logic");

        chessBoardImage = findViewById(R.id.chess_board);

        currentFEN = chessLogic.callAttr("create_board").toString();
        updateBoard();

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

        ImageView backArrow = findViewById(R.id.back_arrow);
        backArrow.setOnClickListener(v -> finish());
    }

    private void handleTouch(float x, float y) {
        String square = getSquareFromTouch(x, y);
        if (square == null) {
            return;
        }

        if (selectedSquare == null) {
            selectedSquare = square;
        } else {
            String move = selectedSquare + square;
            Log.d("ChessApp", "Attempting move: " + move);
            try {
                PyObject result = chessLogic.callAttr("make_move", currentFEN, move);
                currentFEN = result.toString();
                selectedSquare = null;
                updateBoard();
            } catch (Exception e) {
                Toast.makeText(this, "Invalid move: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                selectedSquare = null;
            }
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
                PyObject svgData = chessLogic.callAttr("render_board", currentFEN);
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
}
