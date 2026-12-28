package ru.omegachess.model;

/**
 * Доменное событие, возвращаемое движком партии вместо прямого вывода в консоль.
 */
public sealed interface GameEvent permits
        GameEvent.MoveExecuted,
        GameEvent.CheckDeclared,
        GameEvent.GameFinished,
        GameEvent.MoveUndone,
        GameEvent.MoveRedone {

    /**
     * Событие успешного выполнения хода.
     *
     * @param move          выполненный ход
     * @param movedPiece    тип походившей фигуры
     * @param capturedPiece тип взятой фигуры или {@code null}
     * @param actor         сторона, сделавшая ход
     */
    record MoveExecuted(Move move, PieceType movedPiece, PieceType capturedPiece, Color actor) implements GameEvent {
    }

    /**
     * Событие объявления шаха.
     *
     * @param checkedColor цвет короля под шахом
     */
    record CheckDeclared(Color checkedColor) implements GameEvent {
    }

    /**
     * Событие завершения партии.
     *
     * @param status итоговый статус партии
     */
    record GameFinished(GameStatus status) implements GameEvent {
    }

    /**
     * Событие отмены последнего хода.
     *
     * @param move отменённый ход
     */
    record MoveUndone(Move move) implements GameEvent {
    }

    /**
     * Событие повтора ранее отменённого хода.
     *
     * @param move повторённый ход
     */
    record MoveRedone(Move move) implements GameEvent {
    }
}
