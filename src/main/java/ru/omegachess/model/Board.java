package ru.omegachess.model;

import ru.omegachess.model.piece.Piece;
import ru.omegachess.model.piece.PieceFactory;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.TreeMap;

/**
 * Доска Омега-шахмат на 104 клетки, хранящая фигуры в упорядоченном отображении {@link TreeMap}.
 */
public class Board {

    private static final PieceType[] BACK_RANK_ORDER = {
            PieceType.CHAMPION, PieceType.ROOK, PieceType.KNIGHT, PieceType.BISHOP, PieceType.QUEEN,
            PieceType.KING, PieceType.BISHOP, PieceType.KNIGHT, PieceType.ROOK, PieceType.CHAMPION
    };

    private final Map<Position, Piece> squares = new TreeMap<>();

    /**
     * Создаёт пустую доску.
     */
    public Board() {
    }

    /**
     * Создаёт доску со стандартной начальной расстановкой Омега-шахмат (44 фигуры, по 22 у каждой стороны).
     *
     * @return заполненная стартовая доска
     */
    public static Board createInitialBoard() {
        Board board = new Board();

        // Угловые клетки волшебников
        board.setPiece(Position.W1, PieceFactory.create(PieceType.WIZARD, Color.WHITE));
        board.setPiece(Position.W2, PieceFactory.create(PieceType.WIZARD, Color.WHITE));
        board.setPiece(Position.W4, PieceFactory.create(PieceType.WIZARD, Color.BLACK));
        board.setPiece(Position.W3, PieceFactory.create(PieceType.WIZARD, Color.BLACK));

        // Задние горизонтали и ряды пешек
        for (int col = 1; col <= 10; col++) {
            PieceType type = BACK_RANK_ORDER[col - 1];
            board.setPiece(Position.of(col, Color.WHITE.backRankRow()), PieceFactory.create(type, Color.WHITE));
            board.setPiece(Position.of(col, Color.WHITE.pawnStartRow()), PieceFactory.create(PieceType.PAWN, Color.WHITE));

            board.setPiece(Position.of(col, Color.BLACK.backRankRow()), PieceFactory.create(type, Color.BLACK));
            board.setPiece(Position.of(col, Color.BLACK.pawnStartRow()), PieceFactory.create(PieceType.PAWN, Color.BLACK));
        }

        return board;
    }

    /**
     * Возвращает фигуру на указанной клетке.
     *
     * @param position клетка доски
     * @return {@link Optional} с фигурой или пустой, если клетка свободна
     */
    public Optional<Piece> getPiece(Position position) {
        Objects.requireNonNull(position, "position не должен быть null");
        return Optional.ofNullable(squares.get(position));
    }

    /**
     * Проверяет, свободна ли указанная клетка.
     *
     * @param position клетка доски
     * @return {@code true}, если на клетке нет фигуры
     */
    public boolean isEmpty(Position position) {
        return getPiece(position).isEmpty();
    }

    /**
     * Устанавливает фигуру на клетку (если {@code piece == null}, клетка очищается).
     *
     * @param position целевая клетка
     * @param piece    устанавливаемая фигура или {@code null}
     */
    public void setPiece(Position position, Piece piece) {
        Objects.requireNonNull(position, "position не должен быть null");
        if (piece == null) {
            squares.remove(position);
        } else {
            squares.put(position, piece);
        }
    }

    /**
     * Убирает фигуру с указанной клетки и возвращает её.
     *
     * @param position клетка доски
     * @return снятая фигура или {@code null}, если клетка была пуста
     */
    public Piece removePiece(Position position) {
        Objects.requireNonNull(position, "position не должен быть null");
        return squares.remove(position);
    }

    /**
     * Возвращает неизменяемое представление всех занятых клеток доски (в порядке {@link Position#compareTo}).
     *
     * @return карта {@code клетка -> фигура}
     */
    public Map<Position, Piece> getAllPieces() {
        return Collections.unmodifiableMap(squares);
    }

    /**
     * Возвращает неизменяемый список пар {@code клетка -> фигура}, отсортированный по координатам.
     *
     * @return список записей занятых клеток
     */
    public List<Map.Entry<Position, Piece>> getAllEntries() {
        return List.copyOf(squares.entrySet());
    }

    /**
     * Находит позицию короля указанного цвета.
     *
     * @param color цвет короля
     * @return {@link Optional} с клеткой короля или пустой, если король отсутствует
     */
    public Optional<Position> findKing(Color color) {
        Objects.requireNonNull(color, "color не должен быть null");
        return squares.entrySet().stream()
                .filter(entry -> entry.getValue().getColor() == color
                        && entry.getValue().getType() == PieceType.KING)
                .map(Map.Entry::getKey)
                .findFirst();
    }

    /**
     * Возвращает все позиции фигур указанного цвета в детерминированном порядке.
     *
     * @param color цвет фигур
     * @return список позиций
     */
    public List<Position> findPieces(Color color) {
        Objects.requireNonNull(color, "color не должен быть null");
        List<Position> result = new ArrayList<>();
        for (Map.Entry<Position, Piece> entry : squares.entrySet()) {
            if (entry.getValue().getColor() == color) {
                result.add(entry.getKey());
            }
        }
        result.sort(Comparator.naturalOrder());
        return result;
    }

    /**
     * Создаёт независимую копию доски (объекты фигур неизменяемы).
     *
     * @return копия доски с тем же расположением фигур
     */
    public Board copy() {
        Board clone = new Board();
        clone.squares.putAll(this.squares);
        return clone;
    }

    /**
     * Формирует каноническую строку расположения фигур для определения повторений позиции.
     *
     * @return строка вида {@code w1:W,a0:C,...}
     */
    public String toLayoutKey() {
        StringBuilder sb = new StringBuilder();
        for (Map.Entry<Position, Piece> entry : squares.entrySet()) {
            if (!sb.isEmpty()) {
                sb.append(',');
            }
            sb.append(entry.getKey().toNotation())
                    .append(':')
                    .append(entry.getValue().toSymbol());
        }
        return sb.toString();
    }
}
