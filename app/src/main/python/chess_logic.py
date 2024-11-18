import chess

def create_board():
    """
    Creates a new chess board with the starting position.
    Returns the board in FEN (Forsyth-Edwards Notation) format.
    """
    board = chess.Board()
    return board.fen()

def get_legal_moves(fen):
    """
    Gets all legal moves for the given board position.
    Args:
        fen (str): The FEN string representing the board position.
    Returns:
        list: A list of legal moves in UCI (Universal Chess Interface) format.
    """
    board = chess.Board(fen)
    return [move.uci() for move in board.legal_moves]

def make_move(fen, move):
    """
    Makes a move on the board and returns the new FEN position.
    Args:
        fen (str): The FEN string representing the current board position.
        move (str): The move to make in UCI format (e.g., "e2e4").
    Returns:
        str: The updated board position in FEN format.
    """
    board = chess.Board(fen)
    board.push_uci(move)
    return board.fen()
