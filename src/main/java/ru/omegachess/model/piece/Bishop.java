package ru.omegachess.model.piece;

import ru.omegachess.model.Board;
import ru.omegachess.model.Color;
import ru.omegachess.model.Move;
import ru.omegachess.model.PieceType;
import ru.omegachess.model.Position;

import java.util.List;

/**
 * Слон: скользит по диагоналям, в том числе может входить в угловые клетки {@code w1..w4}.
 */
public final class Bishop extends Piece {

    private static final int[][] DIRECTIONS = {
            {-1, -1}, {1, -1}, {-1, 1}, {1, 1}
    };

    /**
     * Создаёт слона заданного цвета.
     *
     * @param color цвет стороны
     */
    public Bishop(Color color) {
        super(color, PieceType.BISHOP);
    }

    @Override
    public List<Move> generatePseudoLegalMoves(Board board, Position from, List<Position> enPassantTargets) {
        return generateSlidingMoves(board, from, DIRECTIONS);
    }
}
