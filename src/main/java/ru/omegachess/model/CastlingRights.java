package ru.omegachess.model;

import java.util.Objects;

/**
 * Неизменяемый набор прав на рокировку для обеих сторон.
 *
 * @param whiteKingside  право белых на короткую рокировку (ладья на {@code i0})
 * @param whiteQueenside право белых на длинную рокировку (ладья на {@code b0})
 * @param blackKingside  право чёрных на короткую рокировку (ладья на {@code i9})
 * @param blackQueenside право чёрных на длинную рокировку (ладья на {@code b9})
 */
public record CastlingRights(
        boolean whiteKingside,
        boolean whiteQueenside,
        boolean blackKingside,
        boolean blackQueenside
) {
    /** Начальные права: доступны все четыре рокировки. */
    public static final CastlingRights ALL = new CastlingRights(true, true, true, true);
    /** Все права на рокировку утрачены. */
    public static final CastlingRights NONE = new CastlingRights(false, false, false, false);

    private static final Position WHITE_QUEENSIDE_ROOK = Position.fromNotation("b0");
    private static final Position WHITE_KINGSIDE_ROOK = Position.fromNotation("i0");
    private static final Position BLACK_QUEENSIDE_ROOK = Position.fromNotation("b9");
    private static final Position BLACK_KINGSIDE_ROOK = Position.fromNotation("i9");

    /**
     * Лишает белых обоих прав на рокировку.
     *
     * @return обновлённые права на рокировку
     */
    public CastlingRights revokeWhiteAll() {
        return new CastlingRights(false, false, blackKingside, blackQueenside);
    }

    /**
     * Лишает чёрных обоих прав на рокировку.
     *
     * @return обновлённые права на рокировку
     */
    public CastlingRights revokeBlackAll() {
        return new CastlingRights(whiteKingside, whiteQueenside, false, false);
    }

    /**
     * Лишает прав на рокировку сторону, чей король сделал ход.
     *
     * @param color цвет стороны
     * @return обновлённые права на рокировку
     */
    public CastlingRights revokeForColor(Color color) {
        Objects.requireNonNull(color, "color не должен быть null");
        return color == Color.WHITE ? revokeWhiteAll() : revokeBlackAll();
    }

    /**
     * Отзывает право рокировки с ладьёй, стоящей на указанной стартовой клетке (при её ходе или взятии).
     *
     * @param square клетка, затронутая ходом
     * @return обновлённые права на рокировку
     */
    public CastlingRights revokeForSquare(Position square) {
        if (square == null) {
            return this;
        }
        if (square.equals(WHITE_KINGSIDE_ROOK)) {
            return new CastlingRights(false, whiteQueenside, blackKingside, blackQueenside);
        }
        if (square.equals(WHITE_QUEENSIDE_ROOK)) {
            return new CastlingRights(whiteKingside, false, blackKingside, blackQueenside);
        }
        if (square.equals(BLACK_KINGSIDE_ROOK)) {
            return new CastlingRights(whiteKingside, whiteQueenside, false, blackQueenside);
        }
        if (square.equals(BLACK_QUEENSIDE_ROOK)) {
            return new CastlingRights(whiteKingside, whiteQueenside, blackKingside, false);
        }
        return this;
    }

    /**
     * Возвращает компактную строковую запись прав на рокировку (аналог FEN).
     *
     * @return строка вида {@code KQkq} или {@code -}
     */
    public String toKey() {
        StringBuilder sb = new StringBuilder(4);
        if (whiteKingside) {
            sb.append('K');
        }
        if (whiteQueenside) {
            sb.append('Q');
        }
        if (blackKingside) {
            sb.append('k');
        }
        if (blackQueenside) {
            sb.append('q');
        }
        return sb.isEmpty() ? "-" : sb.toString();
    }
}
