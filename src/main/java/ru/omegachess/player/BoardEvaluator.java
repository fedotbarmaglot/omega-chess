package ru.omegachess.player;

import ru.omegachess.model.Board;
import ru.omegachess.model.Color;
import ru.omegachess.model.PieceType;
import ru.omegachess.model.Position;
import ru.omegachess.model.piece.Piece;

/**
 * Статическая функция оценки позиции Омега-шахмат с точки зрения белых.
 * Положительное значение благоприятно для белых, отрицательное — для чёрных.
 * Реализована через Stream API.
 */
public class BoardEvaluator {

    private static final int CENTER_BONUS = 15;
    private static final int PAWN_ADVANCE_BONUS = 8;
    private static final int CORNER_ACTIVITY_PENALTY = 10;

    /**
     * Создаёт оценщик позиции с весами по умолчанию.
     */
    public BoardEvaluator() {
    }

    /**
     * Оценивает текущую доску в сотых долях пешки с позиции белых.
     *
     * @param board оцениваемая доска
     * @return числовая оценка (больше 0 — перевес белых, меньше 0 — перевес чёрных)
     */
    public int evaluate(Board board) {
        return board.getAllEntries().stream()
                .mapToInt(entry -> evaluatePiece(entry.getKey(), entry.getValue()))
                .sum();
    }

    private int evaluatePiece(Position pos, Piece piece) {
        int score = piece.getType().materialValue() + positionalBonus(pos, piece);
        return piece.getColor() == Color.WHITE ? score : -score;
    }

    private int positionalBonus(Position pos, Piece piece) {
        if (piece.getType() == PieceType.PAWN) {
            int startRow = piece.getColor().pawnStartRow();
            int advancement = Math.abs(pos.row() - startRow);
            int center = isCenterSquare(pos) ? CENTER_BONUS : 0;
            return advancement * PAWN_ADVANCE_BONUS + center;
        }
        if (piece.getType() == PieceType.WIZARD || piece.getType() == PieceType.CHAMPION) {
            if (pos.isWizardCorner()) {
                return -CORNER_ACTIVITY_PENALTY;
            }
            return isCenterSquare(pos) ? CENTER_BONUS : 0;
        }
        if (piece.getType() == PieceType.KNIGHT || piece.getType() == PieceType.BISHOP) {
            return isCenterSquare(pos) ? CENTER_BONUS : 0;
        }
        return 0;
    }

    private boolean isCenterSquare(Position pos) {
        // Центральная зона 4x4 на основной доске 10x10: d3..g6 (внутренние индексы 4..7)
        return pos.col() >= 4 && pos.col() <= 7 && pos.row() >= 4 && pos.row() <= 7;
    }
}
