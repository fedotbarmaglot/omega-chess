package ru.omegachess.model.command;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.Objects;
import java.util.Optional;

/**
 * Обобщённая история обратимых команд на двух стеках {@link Deque} для поддержки Undo / Redo.
 *
 * @param <T> тип команды, реализующий {@link Command}
 */
public class CommandHistory<T extends Command> {

    private final Deque<T> undoStack = new ArrayDeque<>();
    private final Deque<T> redoStack = new ArrayDeque<>();

    /**
     * Создаёт пустую историю команд.
     */
    public CommandHistory() {
    }

    /**
     * Выполняет новую команду, помещает её в стек отмены и очищает стек повтора.
     *
     * @param command команда для выполнения
     */
    public void execute(T command) {
        Objects.requireNonNull(command, "command не должен быть null");
        command.execute();
        undoStack.push(command);
        redoStack.clear();
    }

    /**
     * Отменяет последнюю выполненную команду и переносит её в стек повтора.
     *
     * @return {@link Optional} с отменённой командой или пустой, если история пуста
     */
    public Optional<T> undo() {
        if (undoStack.isEmpty()) {
            return Optional.empty();
        }
        T command = undoStack.pop();
        command.undo();
        redoStack.push(command);
        return Optional.of(command);
    }

    /**
     * Повторяет последнюю отменённую команду и возвращает её в стек отмены.
     *
     * @return {@link Optional} с повторённой командой или пустой, если повторять нечего
     */
    public Optional<T> redo() {
        if (redoStack.isEmpty()) {
            return Optional.empty();
        }
        T command = redoStack.pop();
        command.execute();
        undoStack.push(command);
        return Optional.of(command);
    }

    /**
     * Проверяет, возможна ли отмена хода.
     *
     * @return {@code true}, если стек отмены не пуст
     */
    public boolean canUndo() {
        return !undoStack.isEmpty();
    }

    /**
     * Проверяет, возможен ли повтор отменённого хода.
     *
     * @return {@code true}, если стек повтора не пуст
     */
    public boolean canRedo() {
        return !redoStack.isEmpty();
    }

    /**
     * Возвращает количество команд, доступных для отмены.
     *
     * @return размер стека отмены
     */
    public int undoSize() {
        return undoStack.size();
    }

    /**
     * Возвращает количество команд, доступных для повтора.
     *
     * @return размер стека повтора
     */
    public int redoSize() {
        return redoStack.size();
    }

    /**
     * Полностью очищает стеки отмены и повтора.
     */
    public void clear() {
        undoStack.clear();
        redoStack.clear();
    }
}
