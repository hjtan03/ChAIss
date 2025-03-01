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
    try:
        if board.is_legal(chess.Move.from_uci(move)):
            board.push(chess.Move.from_uci(move))
        else:
            return fen
    except:
        return fen
    return board.fen()

def move_piece_anywhere(fen, from_square, to_square):
    board = chess.Board(fen)
    from_sq = chess.parse_square(from_square)
    to_sq = chess.parse_square(to_square)

    piece = board.piece_at(from_sq)
    if piece:
        board.remove_piece_at(from_sq)
        board.set_piece_at(to_sq, piece)

    return board.fen()

def render_chess_board(fen):
    board = chess.Board(fen)
    return chess.svg.board(board, size=400)

def check_game_result(fen):
    board = chess.Board(fen)
    if board.is_checkmate():
        return "Black wins!" if board.turn == chess.WHITE else "White wins!"
    elif board.is_stalemate():
        return "Stalemate!"
    elif board.is_insufficient_material():
        return "Draw (Insufficient Material)!"
    elif board.is_game_over():
        return "Game Over!"
    else:
        return "Game still in progress"
