package ru.omegachess.model.piece;

import ru.omegachess.model.Board;
import ru.omegachess.model.Color;
import ru.omegachess.model.Move;
import ru.omegachess.model.PieceType;
import ru.omegachess.model.Position;

import java.util.List;

/**
 * Конь: прыгает буквой «Г» {@code (±2, ±1)} и {@code (±1, ±2)}, перепрыгивая через другие фигуры.
 */
public final class Knight extends Piece {

    private static final int[][] OFFSETS = {
            {-2, -1}, {-2, 1}, {-1, -2}, {-1, 2},
            {1, -2},  {1, 2},  {2, -1},  {2, 1}
    };

    /**
     * Создаёт коня заданного цвета.
     *
     * @param color цвет стороны
     */
    public Knight(Color color) {
        super(color, PieceType.KNIGHT);
    }

    @Override
    public List<Move> generatePseudoLegalMoves(Board board, Position from, List<Position> enPassantTargets) {
        return generateLeapMoves(board, from, OFFSETS);
    }
}
