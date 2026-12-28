package ru.omegachess.model.piece;

import ru.omegachess.model.Board;
import ru.omegachess.model.Color;
import ru.omegachess.model.Move;
import ru.omegachess.model.PieceType;
import ru.omegachess.model.Position;

import java.util.List;

/**
 * Волшебник (колдун) — одноцветная особая фигура Омега-шахмат (комбинация ферза и верблюда).
 * <p>
 * Может ходить:
 * </p>
 * <ul>
 *     <li>на 1 клетку по диагонали;</li>
 *     <li>удлинённым прыжком «верблюда» {@code (±3, ±1)} или {@code (±1, ±3)}.</li>
 * </ul>
 * Все ходы сохраняют чётность суммы координат, поэтому волшебник всегда остаётся на клетках своего цвета.
 */
public final class Wizard extends Piece {

    private static final int[][] OFFSETS = {
            {-1, -1}, {-1, 1}, {1, -1}, {1, 1},
            {-3, -1}, {-3, 1}, {3, -1}, {3, 1},
            {-1, -3}, {-1, 3}, {1, -3}, {1, 3}
    };

    /**
     * Создаёт волшебника заданного цвета.
     *
     * @param color цвет стороны
     */
    public Wizard(Color color) {
        super(color, PieceType.WIZARD);
    }

    @Override
    public List<Move> generatePseudoLegalMoves(Board board, Position from, List<Position> enPassantTargets) {
        return generateLeapMoves(board, from, OFFSETS);
    }
}
