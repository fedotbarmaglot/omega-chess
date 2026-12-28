package ru.omegachess.model;

import java.util.Objects;

/**
 * Описание одного хода в Омега-шахматах.
 *
 * @param from      исходная клетка
 * @param to        целевая клетка
 * @param promotion тип фигуры при превращении пешки (или {@code null})
 * @param castling  признак рокировки
 * @param enPassant признак взятия на проходе
 */
public record Move(
        Position from,
        Position to,
        PieceType promotion,
        boolean castling,
        boolean enPassant
) {
    /**
     * Компактный конструктор с валидацией обязательных полей.
     */
    public Move {
        Objects.requireNonNull(from, "Исходная клетка не может быть null");
        Objects.requireNonNull(to, "Целевая клетка не может быть null");
        if (promotion != null && !promotion.isPromotable()) {
            throw new IllegalArgumentException("Нельзя превратить пешку в фигуру типа: " + promotion);
        }
    }

    /**
     * Создаёт обычный ход без превращения и специальных флагов.
     *
     * @param from исходная клетка
     * @param to   целевая клетка
     */
    public Move(Position from, Position to) {
        this(from, to, null, false, false);
    }

    /**
     * Создаёт ход с превращением пешки.
     *
     * @param from      исходная клетка
     * @param to        целевая клетка
     * @param promotion тип фигуры превращения
     */
    public Move(Position from, Position to, PieceType promotion) {
        this(from, to, promotion, false, false);
    }

    /**
     * Создаёт ход-рокировку.
     *
     * @param from исходная клетка короля
     * @param to   целевая клетка короля
     * @return ход с установленным признаком рокировки
     */
    public static Move castling(Position from, Position to) {
        return new Move(from, to, null, true, false);
    }

    /**
     * Создаёт ход взятия на проходе.
     *
     * @param from исходная клетка пешки
     * @param to   целевая клетка за взятой пешкой
     * @return ход с установленным признаком взятия на проходе
     */
    public static Move enPassant(Position from, Position to) {
        return new Move(from, to, null, false, true);
    }

    /**
     * Форматирует ход в координатной нотации (например, {@code e1e4}, {@code w1a0}, {@code e8e9Q}).
     *
     * @return строковое представление хода
     */
    public String toNotation() {
        String base = from.toNotation() + to.toNotation();
        return promotion == null ? base : base + promotion.symbol();
    }

    /**
     * Разбирает координатную запись хода длиной 4 или 5 символов (например, {@code e1e4}, {@code w1b2}, {@code a8a9W}).
     * Специальные признаки рокировки и взятия на проходе уточняет движок при проверке легальности хода.
     *
     * @param notation строка хода
     * @return объект хода
     * @throws IllegalArgumentException если строка имеет неверный формат
     */
    public static Move fromNotation(String notation) {
        if (notation == null) {
            throw new IllegalArgumentException("Нотация хода не может быть null");
        }
        String clean = notation.trim();
        if (clean.length() != 4 && clean.length() != 5) {
            throw new IllegalArgumentException(
                    "Ожидается ход из 4 или 5 символов (например e1e4 или a8a9Q), получено: '" + notation + "'"
            );
        }
        Position from = Position.fromNotation(clean.substring(0, 2));
        Position to = Position.fromNotation(clean.substring(2, 4));
        PieceType promotion = null;
        if (clean.length() == 5) {
            promotion = PieceType.fromSymbol(clean.charAt(4));
        }
        return new Move(from, to, promotion, false, false);
    }

    /**
     * Проверяет совпадение базовых параметров хода (откуда, куда и тип превращения).
     *
     * @param other сравниваемый ход
     * @return {@code true}, если координаты и превращение совпадают
     */
    public boolean matches(Move other) {
        return other != null
                && from.equals(other.from)
                && to.equals(other.to)
                && Objects.equals(promotion, other.promotion);
    }

    @Override
    public String toString() {
        return toNotation();
    }
}
