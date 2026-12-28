package ru.omegachess.model.piece;

import ru.omegachess.model.Board;
import ru.omegachess.model.Color;
import ru.omegachess.model.Move;
import ru.omegachess.model.PieceType;
import ru.omegachess.model.Position;

import java.util.List;

/**
 * Король: ходит на 1 клетку в любом из 8 направлений (рокировка добавляется в движке).
 */
public final class King extends Piece {

    private static final int[][] OFFSETS = {
            {-1, -1}, {0, -1}, {1, -1},
            {-1, 0},           {1, 0},
            {-1, 1},  {0, 1},  {1, 1}
    };

    /**
     * Создаёт короля заданного цвета.
     *
     * @param color цвет стороны
     */
    public King(Color color) {
        super(color, PieceType.KING);
    }

    @Override
    public List<Move> generatePseudoLegalMoves(Board board, Position from, List<Position> enPassantTargets) {
        return generateLeapMoves(board, from, OFFSETS);
    }
}
