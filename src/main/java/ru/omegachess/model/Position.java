package ru.omegachess.model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

/**
 * Клетка доски Омега-шахмат во внутренней системе координат {@code (col, row)} в диапазоне {@code 0..11}.
 * <p>
 * Основная доска 10×10 занимает координаты {@code col = 1..10} (вертикали {@code a..j})
 * и {@code row = 1..10} (горизонтали {@code 0..9}).
 * Четыре дополнительные угловые клетки волшебников расположены по диагонали за углами:
 * </p>
 * <ul>
 *     <li>{@code w1 = (0, 0)} — за {@code a0} (ферзевый фланг белых);</li>
 *     <li>{@code w2 = (11, 0)} — за {@code j0} (королевский фланг белых);</li>
 *     <li>{@code w3 = (11, 11)} — за {@code j9} (королевский фланг чёрных);</li>
 *     <li>{@code w4 = (0, 11)} — за {@code a9} (ферзевый фланг чёрных).</li>
 * </ul>
 *
 * @param col внутренний индекс столбца ({@code 0..11})
 * @param row внутренний индекс строки ({@code 0..11})
 */
public record Position(int col, int row) implements Comparable<Position> {

    /** Угловая клетка волшебника {@code w1} рядом с {@code a0}. */
    public static final Position W1 = new Position(0, 0);
    /** Угловая клетка волшебника {@code w2} рядом с {@code j0}. */
    public static final Position W2 = new Position(11, 0);
    /** Угловая клетка волшебника {@code w3} рядом с {@code j9}. */
    public static final Position W3 = new Position(11, 11);
    /** Угловая клетка волшебника {@code w4} рядом с {@code a9}. */
    public static final Position W4 = new Position(0, 11);

    /** Минимальный допустимый индекс координаты. */
    public static final int MIN_INDEX = 0;
    /** Максимальный допустимый индекс координаты. */
    public static final int MAX_INDEX = 11;

    private static final List<Position> ALL_POSITIONS = buildAllPositions();

    /**
     * Компактный конструктор с проверкой принадлежности клетки доске из 104 полей.
     *
     * @throws IllegalArgumentException если координаты не соответствуют допустимой клетке Омега-шахмат
     */
    public Position {
        if (!isValid(col, row)) {
            throw new IllegalArgumentException(
                    "Недопустимая клетка Омега-шахмат: (" + col + ", " + row + ")"
            );
        }
    }

    private static List<Position> buildAllPositions() {
        List<Position> result = new ArrayList<>(104);
        result.add(W1);
        result.add(W2);
        for (int r = 1; r <= 10; r++) {
            for (int c = 1; c <= 10; c++) {
                result.add(new Position(c, r));
            }
        }
        result.add(W4);
        result.add(W3);
        return Collections.unmodifiableList(result);
    }

    /**
     * Проверяет, принадлежит ли пара координат доске Омега-шахмат (10×10 + 4 угловые клетки).
     *
     * @param col индекс столбца
     * @param row индекс строки
     * @return {@code true}, если клетка существует на доске
     */
    public static boolean isValid(int col, int row) {
        boolean inMainBoard = col >= 1 && col <= 10 && row >= 1 && row <= 10;
        return inMainBoard || isWizardCorner(col, row);
    }

    /**
     * Проверяет, является ли пара координат одной из четырёх угловых клеток волшебников.
     *
     * @param col индекс столбца
     * @param row индекс строки
     * @return {@code true}, если это клетка {@code w1..w4}
     */
    public static boolean isWizardCorner(int col, int row) {
        return (col == 0 && row == 0)
                || (col == 11 && row == 0)
                || (col == 11 && row == 11)
                || (col == 0 && row == 11);
    }

    /**
     * Создаёт объект клетки по внутренним координатам с проверкой допустимости.
     *
     * @param col индекс столбца
     * @param row индекс строки
     * @return объект {@link Position}
     * @throws IllegalArgumentException если координаты вне 104 клеток доски
     */
    public static Position of(int col, int row) {
        return new Position(col, row);
    }

    /**
     * Разбирает алгебраическую запись клетки ({@code a0..j9} или {@code w1..w4}).
     *
     * @param notation строковая запись клетки из двух символов
     * @return объект {@link Position}
     * @throws IllegalArgumentException если строка пуста или не соответствует клетке доски
     */
    public static Position fromNotation(String notation) {
        if (notation == null) {
            throw new IllegalArgumentException("Обозначение клетки не может быть null");
        }
        String clean = notation.trim().toLowerCase();
        if (clean.length() != 2) {
            throw new IllegalArgumentException("Неверный формат клетки: '" + notation + "'");
        }
        return switch (clean) {
            case "w1" -> W1;
            case "w2" -> W2;
            case "w3" -> W3;
            case "w4" -> W4;
            default -> {
                char file = clean.charAt(0);
                char rank = clean.charAt(1);
                if (file < 'a' || file > 'j' || rank < '0' || rank > '9') {
                    throw new IllegalArgumentException("Неизвестная клетка: '" + notation + "'");
                }
                yield new Position((file - 'a') + 1, (rank - '0') + 1);
            }
        };
    }

    /**
     * Возвращает неизменяемый отсортированный список всех 104 клеток доски.
     *
     * @return список всех допустимых позиций
     */
    public static List<Position> allPositions() {
        return ALL_POSITIONS;
    }

    /**
     * Сдвигает текущую клетку на заданное смещение, если целевая клетка существует на доске.
     *
     * @param dCol смещение по столбцам
     * @param dRow смещение по строкам
     * @return {@link Optional} с новой позицией или пустой, если смещение выходит за пределы 104 клеток
     */
    public Optional<Position> offset(int dCol, int dRow) {
        int nextCol = col + dCol;
        int nextRow = row + dRow;
        if (!isValid(nextCol, nextRow)) {
            return Optional.empty();
        }
        return Optional.of(new Position(nextCol, nextRow));
    }

    /**
     * Возвращает {@code true}, если текущая клетка является клеткой волшебника ({@code w1..w4}).
     *
     * @return признак угловой клетки
     */
    public boolean isWizardCorner() {
        return isWizardCorner(col, row);
    }

    /**
     * Возвращает {@code true}, если клетка светлого цвета (для проверки одноцветности волшебника и слона).
     *
     * @return {@code true} для светлой клетки, {@code false} для тёмной
     */
    public boolean isLightSquare() {
        return (col + row) % 2 != 0;
    }

    /**
     * Преобразует клетку в двухсимвольную нотацию ({@code a0..j9} или {@code w1..w4}).
     *
     * @return строковое обозначение клетки
     */
    public String toNotation() {
        if (equals(W1)) {
            return "w1";
        }
        if (equals(W2)) {
            return "w2";
        }
        if (equals(W3)) {
            return "w3";
        }
        if (equals(W4)) {
            return "w4";
        }
        char file = (char) ('a' + (col - 1));
        char rank = (char) ('0' + (row - 1));
        return "" + file + rank;
    }

    @Override
    public int compareTo(Position other) {
        int byRow = Integer.compare(this.row, other.row);
        if (byRow != 0) {
            return byRow;
        }
        return Integer.compare(this.col, other.col);
    }

    @Override
    public String toString() {
        return toNotation();
    }
}
