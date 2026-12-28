package ru.omegachess.model.piece;

import ru.omegachess.model.Board;
import ru.omegachess.model.Color;
import ru.omegachess.model.Move;
import ru.omegachess.model.PieceType;
import ru.omegachess.model.Position;

import java.util.List;

/**
 * Ферзь: скользит по ортогоналям и диагоналям на любое число свободных клеток (включая выход в {@code w1..w4}).
 */
public final class Queen extends Piece {

    private static final int[][] DIRECTIONS = {
            {-1, -1}, {0, -1}, {1, -1},
            {-1, 0},           {1, 0},
            {-1, 1},  {0, 1},  {1, 1}
    };

    /**
     * Создаёт ферзя заданного цвета.
     *
     * @param color цвет стороны
     */
    public Queen(Color color) {
        super(color, PieceType.QUEEN);
    }

    @Override
    public List<Move> generatePseudoLegalMoves(Board board, Position from, List<Position> enPassantTargets) {
        return generateSlidingMoves(board, from, DIRECTIONS);
    }
}
