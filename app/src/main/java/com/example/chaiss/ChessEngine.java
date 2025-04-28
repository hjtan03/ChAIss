package com.example.chaiss;

import com.chaquo.python.PyObject;
import com.chaquo.python.Python;

// Class that bridges Java code with Python chess logic functions.
public class ChessEngine {
    private Python python;
    private PyObject chessLogic;
    private PyObject chessLogic1;

    // Initializes the Python instance and loads the chess logic modules.
    public ChessEngine() {
        python = Python.getInstance();
        chessLogic = python.getModule("chess_logic");
        chessLogic1 = python.getModule("chess_logic1");
    }

    // Creates a new chess board and returns its FEN string.
    public String createBoard() {
        return chessLogic.callAttr("create_board").toString();
    }

    // Gets all legal moves for a given FEN position.
    public String[] getLegalMoves(String fen) {
        PyObject moves = chessLogic.callAttr("get_legal_moves", fen);
        return moves.asList().stream().map(Object::toString).toArray(String[]::new);
    }

    // Gets all legal moves starting from a specific square.
    public String[] getLegalMoves(String fen, String square) {
        PyObject moves = chessLogic.callAttr("get_legal_moves", fen, square);
        return moves.asList().stream().map(Object::toString).toArray(String[]::new);
    }

    // Makes a move on the board and returns the new FEN.
    public String makeMove(String fen, String move) {
        return chessLogic.callAttr("make_move", fen, move).toString();
    }

    // Renders the chess board as an SVG string without highlights.
    public String renderBoard(String fen) {
        return chessLogic.callAttr("render_board", fen).toString();
    }

    // Renders the board with highlighted moves.
    public String renderBoard(String fen, String[] highlights) {
        PyObject highlightsList = Python.getInstance().getBuiltins().callAttr("list", (Object) highlights);
        return chessLogic.callAttr("render_board", fen, highlightsList).toString();
    }

    // Sets a piece on a specific square and returns the updated FEN.
    public String setPiece(String fen, String piece, String square) {
        return chessLogic.callAttr("set_piece", fen, piece, square).toString();
    }

    // Renders the board with theme, flipped orientation, highlights, and premove support.
    public String renderBoardWithTheme(String fen, String selectedSquare, String[] highlights, String theme, boolean flipBoard, String[] premove) {
        PyObject pySelected = (selectedSquare != null) ? PyObject.fromJava(selectedSquare) : PyObject.fromJava(null);
        PyObject pyMoves;
        if (highlights != null) {
            pyMoves = Python.getInstance().getBuiltins().callAttr("list", (Object) highlights);
        } else {
            pyMoves = PyObject.fromJava(null);
        }
        PyObject pyPremove = (premove != null) ? Python.getInstance().getBuiltins().callAttr("list", (Object) premove) : PyObject.fromJava(null);
        return chessLogic.callAttr("render_board", fen, pySelected, pyMoves, theme, flipBoard, pyPremove).toString();
    }

    // Renders the analysis board with a specific theme and orientation.
    public String renderAnalysisBoardWithTheme(String fen, String theme, boolean flipped) {
        return chessLogic1.callAttr("render_chess_board", fen, theme, flipped).toString();
    }
}
