package ru.omegachess.model;

import org.junit.jupiter.api.Test;
import ru.omegachess.model.piece.Piece;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class BoardAndGeometryTest {

    @Test
    void allPositionsContainsExactly104UniqueValidSquares() {
        List<Position> all = Position.allPositions();
        Set<Position> unique = new HashSet<>(all);

        assertEquals(104, all.size());
        assertEquals(104, unique.size());
        assertTrue(unique.contains(Position.W1));
        assertTrue(unique.contains(Position.W2));
        assertTrue(unique.contains(Position.W3));
        assertTrue(unique.contains(Position.W4));
        assertTrue(unique.contains(Position.fromNotation("a0")));
        assertTrue(unique.contains(Position.fromNotation("j9")));
    }

    @Test
    void invalidCoordinatesAndNotationsThrowException() {
        assertFalse(Position.isValid(0, 1));
        assertFalse(Position.isValid(11, 5));
        assertThrows(IllegalArgumentException.class, () -> Position.of(0, 5));
        assertThrows(IllegalArgumentException.class, () -> Position.of(11, 10));
        assertThrows(IllegalArgumentException.class, () -> Position.fromNotation("k0"));
        assertThrows(IllegalArgumentException.class, () -> Position.fromNotation("w5"));
        assertThrows(IllegalArgumentException.class, () -> Position.fromNotation("a10"));
        assertThrows(IllegalArgumentException.class, () -> Position.fromNotation(null));
    }

    @Test
    void notationRoundTripWorksForAll104Squares() {
        for (Position pos : Position.allPositions()) {
            assertEquals(pos, Position.fromNotation(pos.toNotation()));
            assertEquals(pos, Position.fromNotation(pos.toNotation().toUpperCase()));
        }
    }

    @Test
    void offsetHandlesWizardCornerBoundaries() {
        assertTrue(Position.W1.offset(1, 0).isEmpty());
        assertTrue(Position.W1.offset(0, 1).isEmpty());
        assertEquals(Position.fromNotation("a0"), Position.W1.offset(1, 1).orElseThrow());
        assertEquals(Position.fromNotation("a2"), Position.W1.offset(1, 3).orElseThrow());
        assertEquals(Position.fromNotation("j9"), Position.W3.offset(-1, -1).orElseThrow());
    }

    @Test
    void initialBoardHas44PiecesInOfficialOmegaSetup() {
        Board board = Board.createInitialBoard();
        assertEquals(44, board.getAllPieces().size());
        assertEquals(22, board.findPieces(Color.WHITE).size());
        assertEquals(22, board.findPieces(Color.BLACK).size());

        assertPiece(board, "w1", Color.WHITE, PieceType.WIZARD);
        assertPiece(board, "w2", Color.WHITE, PieceType.WIZARD);
        assertPiece(board, "w3", Color.BLACK, PieceType.WIZARD);
        assertPiece(board, "w4", Color.BLACK, PieceType.WIZARD);

        assertPiece(board, "a0", Color.WHITE, PieceType.CHAMPION);
        assertPiece(board, "j0", Color.WHITE, PieceType.CHAMPION);
        assertPiece(board, "b0", Color.WHITE, PieceType.ROOK);
        assertPiece(board, "i0", Color.WHITE, PieceType.ROOK);
        assertPiece(board, "e0", Color.WHITE, PieceType.QUEEN);
        assertPiece(board, "f0", Color.WHITE, PieceType.KING);

        assertPiece(board, "a9", Color.BLACK, PieceType.CHAMPION);
        assertPiece(board, "j9", Color.BLACK, PieceType.CHAMPION);
        assertPiece(board, "f9", Color.BLACK, PieceType.KING);
        assertPiece(board, "e9", Color.BLACK, PieceType.QUEEN);
    }

    @Test
    void wizardCornerSquareColorsMatchOppositeParityPerPlayer() {
        assertFalse(Position.W1.isLightSquare());
        assertTrue(Position.W2.isLightSquare());
        assertFalse(Position.W3.isLightSquare());
        assertTrue(Position.W4.isLightSquare());
    }

    private void assertPiece(Board board, String square, Color color, PieceType type) {
        Piece piece = board.getPiece(Position.fromNotation(square)).orElseThrow();
        assertEquals(color, piece.getColor());
        assertEquals(type, piece.getType());
    }
}
