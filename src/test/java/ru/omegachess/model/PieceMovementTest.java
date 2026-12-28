package ru.omegachess.model;

import org.junit.jupiter.api.Test;
import ru.omegachess.model.piece.PieceFactory;

import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class PieceMovementTest {

    @Test
    void championGeneratesAll12MovesAndLeapsOverBlockers() {
        Board board = new Board();
        Position e4 = Position.fromNotation("e4");
        board.setPiece(e4, PieceFactory.create(PieceType.CHAMPION, Color.WHITE));
        // Окружаем чемпиона союзными пешками на соседних диагоналях и ортогоналях
        board.setPiece(Position.fromNotation("d5"), PieceFactory.create(PieceType.PAWN, Color.WHITE));
        board.setPiece(Position.fromNotation("e5"), PieceFactory.create(PieceType.PAWN, Color.WHITE));
        board.setPiece(Position.fromNotation("f5"), PieceFactory.create(PieceType.PAWN, Color.WHITE));

        Set<String> targets = board.getPiece(e4).orElseThrow()
                .generatePseudoLegalMoves(board, e4, List.of())
                .stream()
                .map(m -> m.to().toNotation())
                .collect(Collectors.toSet());

        assertEquals(Set.of("d4", "f4", "e3", "c4", "g4", "e2", "e6", "c2", "g2", "c6", "g6"), targets);
        assertFalse(targets.contains("e5"));
    }

    @Test
    void wizardGeneratesAll12MovesAndRemainsColorBound() {
        Board board = new Board();
        Position e4 = Position.fromNotation("e4");
        board.setPiece(e4, PieceFactory.create(PieceType.WIZARD, Color.WHITE));

        List<Move> moves = board.getPiece(e4).orElseThrow()
                .generatePseudoLegalMoves(board, e4, List.of());

        assertEquals(12, moves.size());
        for (Move move : moves) {
            assertEquals(e4.isLightSquare(), move.to().isLightSquare(),
                    "Волшебник должен оставаться на клетках того же цвета: " + move.toNotation());
        }
    }

    @Test
    void wizardCanJumpOutOfStartingCornerOverChampion() {
        Board board = Board.createInitialBoard();
        Set<String> targets = board.getPiece(Position.W1).orElseThrow()
                .generatePseudoLegalMoves(board, Position.W1, List.of())
                .stream()
                .map(m -> m.to().toNotation())
                .collect(Collectors.toSet());

        assertEquals(Set.of("a2"), targets);
    }

    @Test
    void bishopAndQueenCanEnterWizardCornerWhileRookCannot() {
        Board board = new Board();
        Position b1 = Position.fromNotation("b1");
        board.setPiece(b1, PieceFactory.create(PieceType.BISHOP, Color.WHITE));
        Set<String> bishopTargets = board.getPiece(b1).orElseThrow()
                .generatePseudoLegalMoves(board, b1, List.of())
                .stream().map(m -> m.to().toNotation()).collect(Collectors.toSet());
        assertTrue(bishopTargets.contains("w1"));

        Position a0 = Position.fromNotation("a0");
        board.setPiece(a0, PieceFactory.create(PieceType.ROOK, Color.WHITE));
        Set<String> rookTargets = board.getPiece(a0).orElseThrow()
                .generatePseudoLegalMoves(board, a0, List.of())
                .stream().map(m -> m.to().toNotation()).collect(Collectors.toSet());
        assertFalse(rookTargets.contains("w1"));
    }

    @Test
    void pawnCanAdvanceOneTwoOrThreeSquaresFromStartRankIfUnblocked() {
        Board board = new Board();
        Position e1 = Position.fromNotation("e1");
        board.setPiece(e1, PieceFactory.create(PieceType.PAWN, Color.WHITE));

        Set<String> freeTargets = board.getPiece(e1).orElseThrow()
                .generatePseudoLegalMoves(board, e1, List.of())
                .stream().map(m -> m.to().toNotation()).collect(Collectors.toSet());
        assertEquals(Set.of("e2", "e3", "e4"), freeTargets);

        board.setPiece(Position.fromNotation("e3"), PieceFactory.create(PieceType.PAWN, Color.BLACK));
        Set<String> blockedTargets = board.getPiece(e1).orElseThrow()
                .generatePseudoLegalMoves(board, e1, List.of())
                .stream().map(m -> m.to().toNotation()).collect(Collectors.toSet());
        assertEquals(Set.of("e2"), blockedTargets);
    }

    @Test
    void pawnCanAdvanceOnlyOneSquareAfterLeavingStartRank() {
        Board board = new Board();
        Position e2 = Position.fromNotation("e2");
        board.setPiece(e2, PieceFactory.create(PieceType.PAWN, Color.WHITE));

        Set<String> targets = board.getPiece(e2).orElseThrow()
                .generatePseudoLegalMoves(board, e2, List.of())
                .stream().map(m -> m.to().toNotation()).collect(Collectors.toSet());
        assertEquals(Set.of("e3"), targets);
    }

    @Test
    void pawnPromotionIncludesChampionAndWizard() {
        Board board = new Board();
        Position e8 = Position.fromNotation("e8");
        board.setPiece(e8, PieceFactory.create(PieceType.PAWN, Color.WHITE));

        Set<PieceType> promoTypes = board.getPiece(e8).orElseThrow()
                .generatePseudoLegalMoves(board, e8, List.of())
                .stream()
                .map(Move::promotion)
                .collect(Collectors.toSet());

        assertEquals(Set.of(
                PieceType.QUEEN, PieceType.CHAMPION, PieceType.WIZARD,
                PieceType.ROOK, PieceType.BISHOP, PieceType.KNIGHT
        ), promoTypes);
    }
}
