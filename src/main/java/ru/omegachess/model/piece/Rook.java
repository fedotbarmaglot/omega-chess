package ru.omegachess.model.piece;

import ru.omegachess.model.Board;
import ru.omegachess.model.Color;
import ru.omegachess.model.Move;
import ru.omegachess.model.PieceType;
import ru.omegachess.model.Position;

import java.util.List;

/**
 * Ладья: скользит по вертикалям и горизонталям (в угловые клетки {@code w1..w4} зайти не может).
 */
public final class Rook extends Piece {

    private static final int[][] DIRECTIONS = {
            {0, -1}, {0, 1}, {-1, 0}, {1, 0}
    };

    /**
     * Создаёт ладью заданного цвета.
     *
     * @param color цвет стороны
     */
    public Rook(Color color) {
        super(color, PieceType.ROOK);
    }

    @Override
    public List<Move> generatePseudoLegalMoves(Board board, Position from, List<Position> enPassantTargets) {
        return generateSlidingMoves(board, from, DIRECTIONS);
    }
}
