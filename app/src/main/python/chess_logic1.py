# This file handles board editing, evaluating positions, piece movement, and FEN validation for a chess app.

import chess
import chess.svg

# Creates a new chess board and returns its FEN string.
def create_board():
    board = chess.Board()
    return board.fen()

# Evaluates the material balance on the board based on piece values.
def evaluate_position(fen):
    board = chess.Board(fen)
    score = sum(piece_value(piece) for piece in board.piece_map().values())
    return score

# Deletes a piece from a specified square and returns the updated FEN.
def delete_piece(fen, square):
    import chess
    board = chess.Board(fen)
    try:
        square_idx = chess.parse_square(square)
    except ValueError:
        print(f"Invalid square: {square}")
        return fen
    piece = board.piece_at(square_idx)
    if piece is None:
        print(f"No piece found at {square}. Nothing to delete.")
        return fen
    print(f"Deleting piece {piece.symbol()} from {square}")
    board.remove_piece_at(square_idx)
    print(f"Board state after deletion: {board.fen()}")
    return board.fen()

# Adds a new piece to a specified square if allowed and returns the updated FEN.
def add_piece(fen, square, piece):
    board = chess.Board(fen)
    piece_map = {
        "Q": chess.QUEEN, "q": chess.QUEEN,
        "R": chess.ROOK, "r": chess.ROOK,
        "B": chess.BISHOP, "b": chess.BISHOP,
        "N": chess.KNIGHT, "n": chess.KNIGHT,
        "P": chess.PAWN, "p": chess.PAWN,
        "K": chess.KING, "k": chess.KING
    }
    if piece not in piece_map:
        return fen, f"Invalid piece: {piece}"
    color = chess.WHITE if piece.isupper() else chess.BLACK
    try:
        square_idx = chess.parse_square(square)
    except ValueError:
        return fen, f"Invalid square: {square}"
    if board.piece_at(square_idx) is not None:
        return fen, f"Cannot add piece, square {square} is occupied!"
    if piece.upper() == 'K':
        kings = [s for s, p in board.piece_map().items() if p.piece_type == chess.KING and p.color == color]
        if kings:
            return fen, f"Cannot add another {'White' if color == chess.WHITE else 'Black'} King!"
    board.set_piece_at(square_idx, chess.Piece(piece_map[piece], color))
    return board.fen(), f"Added {piece} to {square}"

# Returns a list of legal moves from a given FEN.
def get_legal_moves(fen):
    board = chess.Board(fen)
    return [move.uci() for move in board.legal_moves]

# Makes a move if it is legal and returns the updated FEN.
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

# Moves a piece from one square to another regardless of legality.
def move_piece_anywhere(fen, from_square, to_square):
    board = chess.Board(fen)
    from_sq = chess.parse_square(from_square)
    to_sq = chess.parse_square(to_square)
    piece = board.piece_at(from_sq)
    if piece:
        board.remove_piece_at(from_sq)
        board.set_piece_at(to_sq, piece)
    return board.fen()

# Renders a chess board SVG with an optional theme and highlights unmoved pieces.
def render_chess_board(fen, theme='classic', flipped=False):
    board = chess.Board(fen)
    squares = {}
    if theme == 'blue':
        light_color = '#DBEAF9'
        dark_color = '#70A3D9'
    elif theme == 'green':
        light_color = '#E0F0D9'
        dark_color = '#4C8B5F'
    else:
        light_color = '#F3D9B2'
        dark_color = '#B78959'
    back_rank_squares = {
        chess.WHITE: {chess.A1, chess.B1, chess.C1, chess.D1, chess.E1, chess.F1, chess.G1, chess.H1},
        chess.BLACK: {chess.A8, chess.B8, chess.C8, chess.D8, chess.E8, chess.F8, chess.G8, chess.H8},
    }
    for square, piece in board.piece_map().items():
        if square in back_rank_squares[piece.color]:
            squares[square] = "X"
    svg_data = chess.svg.board(
        board,
        size=400,
        squares=squares,
        colors={
            'square light': light_color,
            'square dark': dark_color
        },
        flipped=flipped
    )
    return svg_data

# Checks if the game is over and returns the result as a string.
def check_game_result(fen, theme='classic'):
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

# Evaluates the pawn structure by checking for doubled and isolated pawns.
def evaluate_pawn_structure(fen):
    board = chess.Board(fen)
    pawns = {chess.WHITE: [], chess.BLACK: []}
    for square, piece in board.piece_map().items():
        if piece.piece_type == chess.PAWN:
            pawns[piece.color].append(square)
    def count_doubled_and_isolated(pawn_squares):
        file_dict = {}
        for square in pawn_squares:
            file = chess.square_file(square)
            file_dict[file] = file_dict.get(file, 0) + 1
        doubled_pawns = sum(1 for count in file_dict.values() if count > 1)
        isolated_pawns = sum(1 for file in file_dict if file-1 not in file_dict and file+1 not in file_dict)
        return doubled_pawns, isolated_pawns
    white_doubled, white_isolated = count_doubled_and_isolated(pawns[chess.WHITE])
    black_doubled, black_isolated = count_doubled_and_isolated(pawns[chess.BLACK])
    return (white_doubled - black_doubled) * -0.5 + (white_isolated - black_isolated) * -0.5

# Evaluates development by counting how many minor pieces have left the back rank.
def evaluate_piece_development(fen):
    board = chess.Board(fen)
    developed_pieces = {chess.WHITE: 0, chess.BLACK: 0}
    for square, piece in board.piece_map().items():
        if piece.piece_type in {chess.KNIGHT, chess.BISHOP}:
            rank = chess.square_rank(square)
            if piece.color == chess.WHITE and rank > 1:
                developed_pieces[chess.WHITE] += 1
            if piece.color == chess.BLACK and rank < 6:
                developed_pieces[chess.BLACK] += 1
    return developed_pieces[chess.WHITE] - developed_pieces[chess.BLACK]

# Evaluates king safety based on pawn shield and king's rank.
def evaluate_king_safety(fen):
    board = chess.Board(fen)
    def king_safety(color):
        king_square = board.king(color)
        if king_square is None:
            return float('0.0')
        file = chess.square_file(king_square)
        rank = chess.square_rank(king_square)
        score = 0
        if (color == chess.WHITE and rank == 0) or (color == chess.BLACK and rank == 7):
            score -= 1
        direction = 1 if color == chess.WHITE else -1
        shield_rank = rank + direction
        pawns_in_front = 0
        for df in [-1, 0, 1]:
            f = file + df
            if 0 <= f <= 7 and 0 <= shield_rank <= 7:
                sq = chess.square(f, shield_rank)
                piece = board.piece_at(sq)
                if piece and piece.piece_type == chess.PAWN and piece.color == color:
                    pawns_in_front += 1
        score -= pawns_in_front * 0.5
        return score
    white_safety = king_safety(chess.WHITE)
    black_safety = king_safety(chess.BLACK)
    return black_safety - white_safety

# Validates a FEN string for legality, king presence, and pawn positioning.
def validate_fen(fen):
    try:
        board = chess.Board(fen)
        if not board.is_valid():
            return "Illegal Position"
        if board.king(chess.WHITE) is None or board.king(chess.BLACK) is None:
            return "Illegal Position: missing king"
        for square, piece in board.piece_map().items():
            if piece.piece_type == chess.PAWN:
                rank = chess.square_rank(square)
                if rank == 0 or rank == 7:
                    return "Illegal Position: pawn on first or last rank"
        return "OK"
    except Exception as e:
        return f"FEN error: {str(e)}"

# Checks if a move from one square to another is legal.
def is_legal_move(fen, from_square, to_square):
    board = chess.Board(fen)
    move = chess.Move.from_uci(from_square + to_square)
    return move in board.legal_moves
def get_piece_at(fen, square):
    board = chess.Board(fen)
    piece = board.piece_at(chess.SQUARE_NAMES.index(square))
    if piece is None:
        return None
    return piece.symbol()
def get_legal_moves_from_square(fen, square):
    board = chess.Board(fen)
    moves = []
    for move in board.legal_moves:
        if chess.square_name(move.from_square) == square:
            moves.append(move.uci())
    return moves
def piece_value(piece):
    values = {chess.PAWN: 1, chess.KNIGHT: 3, chess.BISHOP: 3, chess.ROOK: 5, chess.QUEEN: 9}
    return values.get(piece.piece_type, 0) * (1 if piece.color == chess.WHITE else -1)