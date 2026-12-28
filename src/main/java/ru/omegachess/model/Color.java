package ru.omegachess.model;

/**
 * Цвет стороны в партии Омега-шахмат.
 */
public enum Color {
    /** Белые фигуры (ходят первыми, стартуют снизу). */
    WHITE("Белые", 1, 2, 10, 1),
    /** Чёрные фигуры (стартуют сверху). */
    BLACK("Чёрные", -1, 9, 1, 10);

    private final String displayName;
    private final int pawnDirection;
    private final int pawnStartRow;
    private final int promotionRow;
    private final int backRankRow;

    Color(String displayName, int pawnDirection, int pawnStartRow, int promotionRow, int backRankRow) {
        this.displayName = displayName;
        this.pawnDirection = pawnDirection;
        this.pawnStartRow = pawnStartRow;
        this.promotionRow = promotionRow;
        this.backRankRow = backRankRow;
    }

    /**
     * Возвращает цвет соперника.
     *
     * @return противоположный цвет
     */
    public Color opposite() {
        return this == WHITE ? BLACK : WHITE;
    }

    /**
     * Возвращает направление движения пешек по индексу строки ({@code +1} или {@code -1}).
     *
     * @return шаг изменения строки для хода пешки вперёд
     */
    public int pawnDirection() {
        return pawnDirection;
    }

    /**
     * Возвращает внутренний индекс строки начального положения пешек данного цвета.
     *
     * @return {@code 2} для белых (горизонталь {@code 1}) и {@code 9} для чёрных (горизонталь {@code 8})
     */
    public int pawnStartRow() {
        return pawnStartRow;
    }

    /**
     * Возвращает внутренний индекс строки превращения пешки.
     *
     * @return {@code 10} для белых (горизонталь {@code 9}) и {@code 1} для чёрных (горизонталь {@code 0})
     */
    public int promotionRow() {
        return promotionRow;
    }

    /**
     * Возвращает внутренний индекс задней горизонтали данного цвета.
     *
     * @return {@code 1} для белых (горизонталь {@code 0}) и {@code 10} для чёрных (горизонталь {@code 9})
     */
    public int backRankRow() {
        return backRankRow;
    }

    /**
     * Возвращает русское название стороны.
     *
     * @return название цвета
     */
    public String displayName() {
        return displayName;
    }
}
