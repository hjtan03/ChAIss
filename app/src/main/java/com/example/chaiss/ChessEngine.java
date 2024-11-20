package com.example.chaiss;

import com.chaquo.python.PyObject;
import com.chaquo.python.Python;

public class ChessEngine {
    private Python python;
    private PyObject chessLogic;

    public ChessEngine() {
        // Initialize the Python environment and load the chess_logic module
        python = Python.getInstance();
        chessLogic = python.getModule("chess_logic");
    }

    public String createBoard() {
        // Calls the create_board function from chess_logic.py
        return chessLogic.callAttr("create_board").toString();
    }

    public String[] getLegalMoves(String fen) {
        // Calls the get_legal_moves function with a FEN string
        PyObject moves = chessLogic.callAttr("get_legal_moves", fen);
        return moves.asList().stream().map(Object::toString).toArray(String[]::new);
    }

    public String makeMove(String fen, String move) {
        // Calls the make_move function to update the board state
        return chessLogic.callAttr("make_move", fen, move).toString();
    }

    public String renderBoard(String fen) {
        // Calls the render_board function in chess_logic.py
        return chessLogic.callAttr("render_board", fen).toString();
    }
}
