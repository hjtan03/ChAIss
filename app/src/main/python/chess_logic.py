import chess
import chess.svg

def create_board():
    board = chess.Board()
    return board.fen()

def get_legal_moves(fen):
    board = chess.Board(fen)
    return [move.uci() for move in board.legal_moves]

def make_move(fen, move):
    board = chess.Board(fen)
    if move in [m.uci() for m in board.legal_moves]:
        board.push_uci(move)
        return board.fen()
    else:
        raise ValueError("Invalid move")

def render_board(fen):
    board = chess.Board(fen)
    svg_data = chess.svg.board(board)
    return svg_data
