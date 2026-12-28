package ru.omegachess.model.piece;

import ru.omegachess.model.Board;
import ru.omegachess.model.Color;
import ru.omegachess.model.Move;
import ru.omegachess.model.PieceType;
import ru.omegachess.model.Position;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

/**
 * Базовый неизменяемый класс фигуры Омега-шахмат.
 * Конкретные подклассы реализуют собственные правила ходов (полиморфизм).
 */
public abstract sealed class Piece permits King, Queen, Rook, Bishop, Knight, Pawn, Champion, Wizard {

    private final Color color;
    private final PieceType type;

    /**
     * Создаёт фигуру указанного цвета и типа.
     *
     * @param color цвет стороны
     * @param type  тип фигуры
     */
    protected Piece(Color color, PieceType type) {
        this.color = Objects.requireNonNull(color, "color не должен быть null");
        this.type = Objects.requireNonNull(type, "type не должен быть null");
    }

    /**
     * Возвращает цвет стороны данной фигуры.
     *
     * @return цвет фигуры
     */
    public Color getColor() {
        return color;
    }

    /**
     * Возвращает тип фигуры.
     *
     * @return тип фигуры
     */
    public PieceType getType() {
        return type;
    }

    /**
     * Возвращает односимвольное обозначение фигуры: заглавная буква для белых, строчная для чёрных.
     *
     * @return символ фигуры
     */
    public char toSymbol() {
        char base = type.symbol();
        return color == Color.WHITE ? base : Character.toLowerCase(base);
    }

    /**
     * Генерирует список псевдолегальных ходов фигуры с клетки {@code from} без проверки шаха своему королю
     * и без рокировок (рокировки добавляются движком с учётом прав и атакованных полей).
     *
     * @param board            текущая доска
     * @param from             клетка, на которой стоит фигура
     * @param enPassantTargets клетки, доступные для взятия на проходе на текущем ходу
     * @return список псевдолегальных ходов
     */
    public abstract List<Move> generatePseudoLegalMoves(Board board, Position from, List<Position> enPassantTargets);

    /**
     * Добавляет ходы по заданному набору одиночных смещений (используется королём, конём, чемпионом и волшебником).
     *
     * @param board   текущая доска
     * @param from    исходная клетка
     * @param offsets массив пар смещений {@code {dCol, dRow}}
     * @return список ходов на свободные клетки или со взятием фигуры соперника
     */
    protected List<Move> generateLeapMoves(Board board, Position from, int[][] offsets) {
        List<Move> moves = new ArrayList<>();
        for (int[] offset : offsets) {
            Optional<Position> targetOpt = from.offset(offset[0], offset[1]);
            if (targetOpt.isEmpty()) {
                continue;
            }
            Position target = targetOpt.get();
            Optional<Piece> occupant = board.getPiece(target);
            if (occupant.isEmpty() || occupant.get().getColor() != getColor()) {
                moves.add(new Move(from, target));
            }
        }
        return moves;
    }

    /**
     * Добавляет скользящие ходы вдоль лучей заданных направлений (используется ладьёй, слоном и ферзём).
     *
     * @param board      текущая доска
     * @param from       исходная клетка
     * @param directions массив единичных направлений {@code {dCol, dRow}}
     * @return список ходов вдоль всех открытых лучей
     */
    protected List<Move> generateSlidingMoves(Board board, Position from, int[][] directions) {
        List<Move> moves = new ArrayList<>();
        for (int[] dir : directions) {
            Position current = from;
            while (true) {
                Optional<Position> nextOpt = current.offset(dir[0], dir[1]);
                if (nextOpt.isEmpty()) {
                    break;
                }
                Position next = nextOpt.get();
                Optional<Piece> occupant = board.getPiece(next);
                if (occupant.isEmpty()) {
                    moves.add(new Move(from, next));
                    current = next;
                } else {
                    if (occupant.get().getColor() != getColor()) {
                        moves.add(new Move(from, next));
                    }
                    break;
                }
            }
        }
        return moves;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof Piece other)) {
            return false;
        }
        return color == other.color && type == other.type;
    }

    @Override
    public int hashCode() {
        return Objects.hash(color, type);
    }

    @Override
    public String toString() {
        return String.valueOf(toSymbol());
    }
}
