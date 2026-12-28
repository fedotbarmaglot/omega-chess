package ru.omegachess.model.piece;

import ru.omegachess.model.Board;
import ru.omegachess.model.Color;
import ru.omegachess.model.Move;
import ru.omegachess.model.PieceType;
import ru.omegachess.model.Position;

import java.util.List;

/**
 * Чемпион — особая фигура Омега-шахмат (комбинация вазира, даббабы и альфиля).
 * <p>
 * Может ходить:
 * </p>
 * <ul>
 *     <li>на 1 клетку по вертикали или горизонтали;</li>
 *     <li>прыжком на 2 клетки по вертикали или горизонтали;</li>
 *     <li>прыжком на 2 клетки по диагонали.</li>
 * </ul>
 * При прыжках на 2 клетки свободно перепрыгивает через другие фигуры.
 */
public final class Champion extends Piece {

    private static final int[][] OFFSETS = {
            {-1, 0}, {1, 0}, {0, -1}, {0, 1},
            {-2, 0}, {2, 0}, {0, -2}, {0, 2},
            {-2, -2}, {-2, 2}, {2, -2}, {2, 2}
    };

    /**
     * Создаёт чемпиона заданного цвета.
     *
     * @param color цвет стороны
     */
    public Champion(Color color) {
        super(color, PieceType.CHAMPION);
    }

    @Override
    public List<Move> generatePseudoLegalMoves(Board board, Position from, List<Position> enPassantTargets) {
        return generateLeapMoves(board, from, OFFSETS);
    }
}
