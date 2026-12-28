package ru.omegachess.model;

/**
 * Исключение, выбрасываемое при попытке выполнить недопустимый ход или действие в текущей позиции.
 */
public class IllegalMoveException extends RuntimeException {

    /**
     * Создаёт исключение с пояснительным сообщением.
     *
     * @param message описание причины отклонения хода
     */
    public IllegalMoveException(String message) {
        super(message);
    }
}
