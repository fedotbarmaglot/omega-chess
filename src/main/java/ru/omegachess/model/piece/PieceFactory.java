package ru.omegachess.model.piece;

import ru.omegachess.model.Color;
import ru.omegachess.model.PieceType;

import java.util.Objects;

/**
 * Фабрика создания неизменяемых экземпляров фигур по их типу и цвету.
 */
public final class PieceFactory {

    private PieceFactory() {
    }

    /**
     * Создаёт фигуру заданного типа и цвета.
     *
     * @param type  тип фигуры
     * @param color цвет стороны
     * @return экземпляр соответствующего подкласса {@link Piece}
     */
    public static Piece create(PieceType type, Color color) {
        Objects.requireNonNull(type, "type не должен быть null");
        Objects.requireNonNull(color, "color не должен быть null");
        return switch (type) {
            case KING -> new King(color);
            case QUEEN -> new Queen(color);
            case ROOK -> new Rook(color);
            case BISHOP -> new Bishop(color);
            case KNIGHT -> new Knight(color);
            case PAWN -> new Pawn(color);
            case CHAMPION -> new Champion(color);
            case WIZARD -> new Wizard(color);
        };
    }

    /**
     * Создаёт фигуру по её символьному обозначению (заглавная буква — белые, строчная — чёрные).
     *
     * @param symbol символ фигуры ({@code K, Q, C, R, W, B, N, P} или в нижнем регистре)
     * @return экземпляр фигуры
     */
    public static Piece fromSymbol(char symbol) {
        Color color = Character.isUpperCase(symbol) ? Color.WHITE : Color.BLACK;
        PieceType type = PieceType.fromSymbol(symbol);
        return create(type, color);
    }
}
