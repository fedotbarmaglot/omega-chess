package ru.omegachess.model;

import org.junit.jupiter.api.Test;
import ru.omegachess.model.piece.PieceFactory;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class CommandUndoRedoTest {

    @Test
    void undoAndRedoNormalMoveRestoresExactPositionKeyAndClocks() {
        OmegaChessGame game = new OmegaChessGame();
        String initialKey = game.getState().toPositionKey();

        game.makeMove("e1e4");
        String afterKey = game.getState().toPositionKey();

        assertTrue(game.canUndo());
        game.undo();
        assertEquals(initialKey, game.getState().toPositionKey());
        assertEquals(0, game.getState().getMoveHistory().size());
        assertEquals(1, game.getState().getFullMoveNumber());
        assertTrue(game.canRedo());

        game.redo();
        assertEquals(afterKey, game.getState().toPositionKey());
        assertEquals(1, game.getState().getMoveHistory().size());
    }

    @Test
    void undoAndRedoCastlingRestoresKingRookAndRights() {
        Board board = new Board();
        board.setPiece(Position.fromNotation("f0"), PieceFactory.create(PieceType.KING, Color.WHITE));
        board.setPiece(Position.fromNotation("i0"), PieceFactory.create(PieceType.ROOK, Color.WHITE));
        board.setPiece(Position.fromNotation("f9"), PieceFactory.create(PieceType.KING, Color.BLACK));
        OmegaChessGame game = new OmegaChessGame(GameState.fromBoard(board, Color.WHITE, CastlingRights.ALL));

        game.makeMove("f0h0");
        game.undo();
        assertEquals(PieceType.KING, game.getBoard().getPiece(Position.fromNotation("f0")).orElseThrow().getType());
        assertEquals(PieceType.ROOK, game.getBoard().getPiece(Position.fromNotation("i0")).orElseThrow().getType());
        assertTrue(game.getBoard().isEmpty(Position.fromNotation("g0")));
        assertTrue(game.getBoard().isEmpty(Position.fromNotation("h0")));
        assertEquals(CastlingRights.ALL, game.getState().getCastlingRights());

        game.redo();
        assertEquals(PieceType.KING, game.getBoard().getPiece(Position.fromNotation("h0")).orElseThrow().getType());
        assertEquals(PieceType.ROOK, game.getBoard().getPiece(Position.fromNotation("g0")).orElseThrow().getType());
    }

    @Test
    void undoAndRedoEnPassantRestoresCapturedPawnAndTargets() {
        Board board = new Board();
        board.setPiece(Position.fromNotation("f0"), PieceFactory.create(PieceType.KING, Color.WHITE));
        board.setPiece(Position.fromNotation("f9"), PieceFactory.create(PieceType.KING, Color.BLACK));
        board.setPiece(Position.fromNotation("e1"), PieceFactory.create(PieceType.PAWN, Color.WHITE));
        board.setPiece(Position.fromNotation("d3"), PieceFactory.create(PieceType.PAWN, Color.BLACK));
        OmegaChessGame game = new OmegaChessGame(GameState.fromBoard(board, Color.WHITE, CastlingRights.NONE));

        game.makeMove("e1e4");
        game.makeMove("d3e2");
        game.undo();

        assertEquals(PieceType.PAWN, game.getBoard().getPiece(Position.fromNotation("e4")).orElseThrow().getType());
        assertEquals(Color.WHITE, game.getBoard().getPiece(Position.fromNotation("e4")).orElseThrow().getColor());
        assertEquals(PieceType.PAWN, game.getBoard().getPiece(Position.fromNotation("d3")).orElseThrow().getType());
        assertEquals(2, game.getState().getEnPassantTargets().size());

        game.redo();
        assertTrue(game.getBoard().isEmpty(Position.fromNotation("e4")));
    }

    @Test
    void undoAndRedoPromotionRestoresOriginalPawn() {
        Board board = new Board();
        board.setPiece(Position.fromNotation("f0"), PieceFactory.create(PieceType.KING, Color.WHITE));
        board.setPiece(Position.fromNotation("f9"), PieceFactory.create(PieceType.KING, Color.BLACK));
        board.setPiece(Position.fromNotation("a8"), PieceFactory.create(PieceType.PAWN, Color.WHITE));
        OmegaChessGame game = new OmegaChessGame(GameState.fromBoard(board, Color.WHITE, CastlingRights.NONE));

        game.makeMove("a8a9C");
        assertEquals(PieceType.CHAMPION, game.getBoard().getPiece(Position.fromNotation("a9")).orElseThrow().getType());

        game.undo();
        assertEquals(PieceType.PAWN, game.getBoard().getPiece(Position.fromNotation("a8")).orElseThrow().getType());
        assertTrue(game.getBoard().isEmpty(Position.fromNotation("a9")));

        game.redo();
        assertEquals(PieceType.CHAMPION, game.getBoard().getPiece(Position.fromNotation("a9")).orElseThrow().getType());
    }

    @Test
    void newMoveClearsRedoStackAndEmptyUndoIsSafe() {
        OmegaChessGame game = new OmegaChessGame();
        assertTrue(game.undo().isEmpty());
        assertTrue(game.redo().isEmpty());

        game.makeMove("e1e4");
        game.undo();
        assertTrue(game.canRedo());

        game.makeMove("d1d4");
        assertFalse(game.canRedo());
    }
}
