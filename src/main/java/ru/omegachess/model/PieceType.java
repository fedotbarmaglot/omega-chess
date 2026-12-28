package ru.omegachess.model;

import java.util.Arrays;
import java.util.List;

/**
 * Типы фигур в Омега-шахматах, включая чемпиона и волшебника.
 */
public enum PieceType {
    /** Король. */
    KING('K', 20000, "Король", false),
    /** Ферзь. */
    QUEEN('Q', 900, "Ферзь", true),
    /** Чемпион — особая фигура Омега-шахмат (шаг на 1 по ортогонали, прыжок на 2 по ортогонали или диагонали). */
    CHAMPION('C', 550, "Чемпион", true),
    /** Ладья. */
    ROOK('R', 500, "Ладья", true),
    /** Волшебник — одноцветная фигура Омега-шахмат (шаг на 1 по диагонали или прыжок (3, 1)). */
    WIZARD('W', 400, "Волшебник", true),
    /** Слон. */
    BISHOP('B', 330, "Слон", true),
    /** Конь. */
    KNIGHT('N', 320, "Конь", true),
    /** Пешка. */
    PAWN('P', 100, "Пешка", false);

    private static final List<PieceType> PROMOTABLE_TYPES = Arrays.stream(values())
            .filter(PieceType::isPromotable)
            .toList();

    private final char symbol;
    private final int materialValue;
    private final String russianName;
    private final boolean promotable;

    PieceType(char symbol, int materialValue, String russianName, boolean promotable) {
        this.symbol = symbol;
        this.materialValue = materialValue;
        this.russianName = russianName;
        this.promotable = promotable;
    }

    /**
     * Возвращает однобуквенный символ типа фигуры в верхнем регистре.
     *
     * @return символ фигуры
     */
    public char symbol() {
        return symbol;
    }

    /**
     * Возвращает условную материальную оценку фигуры (в сотых долях пешки).
     *
     * @return материальная ценность
     */
    public int materialValue() {
        return materialValue;
    }

    /**
     * Возвращает русское название фигуры.
     *
     * @return название фигуры
     */
    public String russianName() {
        return russianName;
    }

    /**
     * Проверяет, может ли пешка превратиться в фигуру данного типа.
     *
     * @return {@code true}, если превращение в этот тип разрешено
     */
    public boolean isPromotable() {
        return promotable;
    }

    /**
     * Возвращает список всех типов фигур, в которые может превратиться пешка.
     *
     * @return неизменяемый список допустимых типов превращения
     */
    public static List<PieceType> promotableTypes() {
        return PROMOTABLE_TYPES;
    }

    /**
     * Определяет тип фигуры по символу (регистр не учитывается).
     *
     * @param ch символ фигуры ({@code K, Q, C, R, W, B, N, P})
     * @return соответствующий тип фигуры
     * @throws IllegalArgumentException если символ неизвестен
     */
    public static PieceType fromSymbol(char ch) {
        char upper = Character.toUpperCase(ch);
        for (PieceType type : values()) {
            if (type.symbol == upper) {
                return type;
            }
        }
        throw new IllegalArgumentException("Неизвестный символ фигуры: " + ch);
    }
}
