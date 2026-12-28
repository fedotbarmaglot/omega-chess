package ru.omegachess.model;

/**
 * Статус партии Омега-шахмат.
 */
public enum GameStatus {
    /** Партия продолжается. */
    IN_PROGRESS("Партия идёт", false),
    /** Победа белых (мат чёрным). */
    WHITE_WINS("Победа белых (мат)", true),
    /** Победа чёрных (мат белым). */
    BLACK_WINS("Победа чёрных (мат)", true),
    /** Ничья по пату. */
    DRAW_STALEMATE("Ничья (пат)", true),
    /** Ничья по правилу 50 ходов без взятия и хода пешкой. */
    DRAW_FIFTY_MOVE("Ничья (правило 50 ходов)", true),
    /** Ничья по троекратному повторению позиции. */
    DRAW_REPETITION("Ничья (троекратное повторение)", true),
    /** Ничья из-за недостаточности материала для мата. */
    DRAW_INSUFFICIENT_MATERIAL("Ничья (недостаточно материала)", true);

    private final String description;
    private final boolean finished;

    GameStatus(String description, boolean finished) {
        this.description = description;
        this.finished = finished;
    }

    /**
     * Возвращает {@code true}, если партия завершена.
     *
     * @return признак окончания партии
     */
    public boolean isFinished() {
        return finished;
    }

    /**
     * Возвращает текстовое описание статуса на русском языке.
     *
     * @return описание статуса
     */
    public String description() {
        return description;
    }
}
