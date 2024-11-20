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
    board.push_uci(move)
    return board.fen()

def render_board(fen):
    board = chess.Board(fen)
    svg_data = chess.svg.board(board)  # Generate SVG representation of the board
    return svg_data
