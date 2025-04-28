# This file handles chess board creation, move logic, board evaluation, and AI move generation.
import chess
import chess.svg
import random

# Creates a new chess board and returns its FEN string.
def create_board():
    board = chess.Board()
    return board.fen()

# Returns a list of legal moves from a given FEN board position.
def get_legal_moves(fen):
    board = chess.Board(fen)
    moves = [move.uci() for move in board.legal_moves]
    return moves

# Applies a move to the board and returns the new FEN and captured piece if any.
def make_move(fen, move):
    board = chess.Board(fen)
    captured_symbol = ""
    try:
        move_obj = chess.Move.from_uci(move)
        if board.is_legal(move_obj):
            if board.is_en_passant(move_obj):
                if board.turn == chess.WHITE:
                    capture_square = move_obj.to_square - 8
                else:
                    capture_square = move_obj.to_square + 8
                piece_on_to_square = board.piece_at(capture_square)
                if piece_on_to_square:
                    captured_symbol = piece_on_to_square.symbol()
                board.push(move_obj)
            else:
                piece_on_to_square = board.piece_at(move_obj.to_square)
                if piece_on_to_square:
                    captured_symbol = piece_on_to_square.symbol()
                board.push(move_obj)
        elif len(move) == 5 and move[4] in "qrbn":
            move_obj = chess.Move.from_uci(move)
            piece_on_to_square = board.piece_at(move_obj.to_square)
            if piece_on_to_square:
                captured_symbol = piece_on_to_square.symbol()
            board.push(move_obj)
        else:
            return fen, captured_symbol
    except:
        return fen, captured_symbol

    return board.fen(), captured_symbol

# Gets all legal moves that start from a specific square.
def get_legal_moves_from_square(fen, square):
    board = chess.Board(fen)
    legal_moves = []
    from_square = chess.parse_square(square)
    for move in board.legal_moves:
        if move.from_square == from_square:
            to_square = chess.square_name(move.to_square)
            legal_moves.append(to_square)
    return legal_moves

# Renders the chess board as an SVG image with optional highlights and themes.
def render_board(fen, selected_square=None, legal_moves=None, theme='classic', flip_board=False, premove=None):
    board = chess.Board(fen)
    squares_to_highlight = {}
    if selected_square:
        selected_sq = chess.parse_square(selected_square)
        squares_to_highlight[selected_sq] = "#a9a9f5"

    if legal_moves:
        for move_square in legal_moves:
            sq = chess.parse_square(move_square)
            squares_to_highlight[sq] = "#f5a9a9"

    if premove:
        try:
            premove_from = chess.parse_square(premove[0])
            premove_to = chess.parse_square(premove[1])
            squares_to_highlight[premove_from] = "#ffcccc"
            squares_to_highlight[premove_to] = "#ffcccc"
        except Exception as e:
            print("Error parsing premove squares:", e)

    if theme == 'blue':
        light_color, dark_color = '#DBEAF9', '#70A3D9'
    elif theme == 'green':
        light_color, dark_color = '#E0F0D9', '#4C8B5F'
    else:
        light_color, dark_color = '#F3D9B2', '#B78959'

    svg_data = chess.svg.board(
        board,
        size=400,
        squares=squares_to_highlight,
        orientation=chess.BLACK if flip_board else chess.WHITE,
        colors={
            'square light': light_color,
            'square dark': dark_color
        }
    )

    return svg_data

# Checks if the game has ended and returns the result as a string.
def check_game_result(fen):
    board = chess.Board(fen)
    if board.is_checkmate():
        if board.turn == chess.WHITE:
            return "Black wins!"
        else:
            return "White wins!"
    elif board.is_stalemate():
        return "Stalemate!"
    elif board.is_insufficient_material():
        return "Draw (Insufficient Material)!"
    elif board.is_game_over():
        return "Game Over!"
    else:
        return "Game still in progress"

# Returns True if the piece on a square is a pawn.
def is_pawn(fen, square):
    board = chess.Board(fen)
    piece = board.piece_at(chess.parse_square(square))
    return piece is not None and piece.symbol().lower() == 'p'

# Evaluates the board position based on material and center control.
def evaluate_board(board):
    value = 0
    for square in chess.SQUARES:
        piece = board.piece_at(square)
        if piece:
            val = piece_values.get(piece.piece_type, 0)
            if piece.color == chess.WHITE:
                value += val
            else:
                value -= val
    center_squares = [chess.D4, chess.D5, chess.E4, chess.E5]
    for square in center_squares:
        piece = board.piece_at(square)
        if piece:
            value += 0.5 if piece.color == chess.WHITE else -0.5
    return value

# Finds the best move based on opening book and simple evaluation.
def get_best_move(fen):
    board = chess.Board(fen)
    move_count = board.fullmove_number
    if move_count <= 2:
        if board.turn == chess.WHITE:
            opening_list = OPENING_BOOK["startpos_w"]
        else:
            opening_list = OPENING_BOOK["startpos_b"]
        chosen_opening = random.choice(opening_list)
        moves_so_far = board.ply() // 2
        if moves_so_far < len(chosen_opening):
            return chosen_opening[moves_so_far]
    best_move = None
    best_eval = float('-inf') if board.turn == chess.WHITE else float('inf')
    for move in board.legal_moves:
        board.push(move)
        eval_score = evaluate_board(board)
        board.pop()
        if board.turn == chess.WHITE and eval_score > best_eval:
            best_eval = eval_score
            best_move = move
        elif board.turn == chess.BLACK and eval_score < best_eval:
            best_eval = eval_score
            best_move = move

    if best_move is None:
        return get_random_move(fen)
    return best_move.uci()

def get_random_move(fen):
    board = chess.Board(fen)
    legal_moves = list(board.legal_moves)
    return random.choice(legal_moves).uci() if legal_moves else None
def get_piece_at(fen, square):
    board = chess.Board(fen)
    piece = board.piece_at(chess.SQUARE_NAMES.index(square))
    if piece is None:
        return None
    return piece.symbol()

# Medium difficulty common openings
OPENING_BOOK = {
    "startpos_w": [
        ["e2e4", "g1f3", "d2d4"],
        ["d2d4", "c2c4", "g1f3"],  # qeen's gambit
        ["c2c4", "g1f3", "d2d4"]   # english opening
    ],
    "startpos_b": [
        ["e7e5", "g8f6", "d7d6"],
        ["c7c5", "d7d6", "g8f6"],  # sicilian
        ["e7e6", "d7d5", "g8f6"]   # french defense
    ]
}

piece_values = {
    chess.PAWN: 1,
    chess.KNIGHT: 3,
    chess.BISHOP: 3.2,
    chess.ROOK: 5,
    chess.QUEEN: 9,
    chess.KING: 0
}