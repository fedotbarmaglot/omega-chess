package ru.omegachess.model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * Полное изменяемое состояние партии Омега-шахмат:
 * расположение фигур, очередь хода, права на рокировку, цели взятия на проходе,
 * счётчики полуходов, статус партии, карта повторений позиций и история ходов.
 */
public class GameState {

    private final Board board;
    private Color currentTurn;
    private CastlingRights castlingRights;
    private List<Position> enPassantTargets;
    private Position enPassantPawnPosition;
    private int halfMoveClock;
    private int fullMoveNumber;
    private GameStatus status;
    private final Map<String, Integer> positionCounts;
    private final List<Move> moveHistory;

    /**
     * Создаёт состояние партии с явно заданными параметрами.
     *
     * @param board                 доска
     * @param currentTurn           сторона, делающая следующий ход
     * @param castlingRights        права на рокировку
     * @param enPassantTargets      пропущенные клетки для взятия на проходе
     * @param enPassantPawnPosition клетка пешки, которую можно взять на проходе (или {@code null})
     * @param halfMoveClock         счётчик полуходов без взятия и хода пешкой
     * @param fullMoveNumber        номер текущего полного хода (начиная с 1)
     * @param status                текущий статус партии
     * @param positionCounts        карта количества встреч каждого ключа позиции
     * @param moveHistory           история выполненных ходов
     */
    public GameState(
            Board board,
            Color currentTurn,
            CastlingRights castlingRights,
            List<Position> enPassantTargets,
            Position enPassantPawnPosition,
            int halfMoveClock,
            int fullMoveNumber,
            GameStatus status,
            Map<String, Integer> positionCounts,
            List<Move> moveHistory
    ) {
        this.board = Objects.requireNonNull(board, "board не должен быть null");
        this.currentTurn = Objects.requireNonNull(currentTurn, "currentTurn не должен быть null");
        this.castlingRights = Objects.requireNonNull(castlingRights, "castlingRights не должен быть null");
        this.enPassantTargets = new ArrayList<>(enPassantTargets == null ? List.of() : enPassantTargets);
        this.enPassantPawnPosition = enPassantPawnPosition;
        this.halfMoveClock = halfMoveClock;
        this.fullMoveNumber = fullMoveNumber;
        this.status = Objects.requireNonNull(status, "status не должен быть null");
        this.positionCounts = new HashMap<>(positionCounts == null ? Map.of() : positionCounts);
        this.moveHistory = new ArrayList<>(moveHistory == null ? List.of() : moveHistory);
    }

    /**
     * Создаёт стандартное начальное состояние партии Омега-шахмат (44 фигуры, ход белых).
     *
     * @return начальное состояние партии
     */
    public static GameState initial() {
        GameState state = new GameState(
                Board.createInitialBoard(),
                Color.WHITE,
                CastlingRights.ALL,
                List.of(),
                null,
                0,
                1,
                GameStatus.IN_PROGRESS,
                Map.of(),
                List.of()
        );
        state.recordCurrentPosition();
        return state;
    }

    /**
     * Создаёт состояние партии из произвольной доски (удобно для тестов и сценариев позиций).
     *
     * @param board          доска с расставленными фигурами
     * @param currentTurn    сторона, чей ход
     * @param castlingRights доступные права на рокировку
     * @return новое состояние партии со статусом {@link GameStatus#IN_PROGRESS}
     */
    public static GameState fromBoard(Board board, Color currentTurn, CastlingRights castlingRights) {
        GameState state = new GameState(
                board.copy(),
                currentTurn,
                castlingRights,
                List.of(),
                null,
                0,
                1,
                GameStatus.IN_PROGRESS,
                Map.of(),
                List.of()
        );
        state.recordCurrentPosition();
        return state;
    }

    /**
     * Возвращает доску текущей партии.
     *
     * @return объект {@link Board}
     */
    public Board getBoard() {
        return board;
    }

    /**
     * Возвращает сторону, которая должна ходить следующей.
     *
     * @return цвет активной стороны
     */
    public Color getCurrentTurn() {
        return currentTurn;
    }

    /**
     * Устанавливает цвет активной стороны.
     *
     * @param currentTurn цвет стороны
     */
    public void setCurrentTurn(Color currentTurn) {
        this.currentTurn = Objects.requireNonNull(currentTurn, "currentTurn не должен быть null");
    }

    /**
     * Возвращает текущие права на рокировку.
     *
     * @return объект {@link CastlingRights}
     */
    public CastlingRights getCastlingRights() {
        return castlingRights;
    }

    /**
     * Устанавливает права на рокировку.
     *
     * @param castlingRights новые права на рокировку
     */
    public void setCastlingRights(CastlingRights castlingRights) {
        this.castlingRights = Objects.requireNonNull(castlingRights, "castlingRights не должен быть null");
    }

    /**
     * Возвращает неизменяемый список клеток, доступных для взятия на проходе на текущем ходу.
     *
     * @return список целевых клеток взятия на проходе
     */
    public List<Position> getEnPassantTargets() {
        return Collections.unmodifiableList(enPassantTargets);
    }

    /**
     * Устанавливает список клеток для взятия на проходе.
     *
     * @param targets новый список целевых клеток
     */
    public void setEnPassantTargets(List<Position> targets) {
        this.enPassantTargets = new ArrayList<>(targets == null ? List.of() : targets);
    }

    /**
     * Возвращает позицию пешки, доступной для взятия на проходе, либо {@code null}.
     *
     * @return позиция пешки или {@code null}
     */
    public Position getEnPassantPawnPosition() {
        return enPassantPawnPosition;
    }

    /**
     * Устанавливает позицию пешки, доступной для взятия на проходе.
     *
     * @param enPassantPawnPosition позиция пешки или {@code null}
     */
    public void setEnPassantPawnPosition(Position enPassantPawnPosition) {
        this.enPassantPawnPosition = enPassantPawnPosition;
    }

    /**
     * Возвращает число полуходов без взятия и хода пешкой.
     *
     * @return счётчик полуходов
     */
    public int getHalfMoveClock() {
        return halfMoveClock;
    }

    /**
     * Устанавливает число полуходов без взятия и хода пешкой.
     *
     * @param halfMoveClock новое значение счётчика
     */
    public void setHalfMoveClock(int halfMoveClock) {
        this.halfMoveClock = halfMoveClock;
    }

    /**
     * Возвращает номер текущего полного хода (начинается с 1).
     *
     * @return номер хода
     */
    public int getFullMoveNumber() {
        return fullMoveNumber;
    }

    /**
     * Устанавливает номер текущего полного хода.
     *
     * @param fullMoveNumber номер хода
     */
    public void setFullMoveNumber(int fullMoveNumber) {
        this.fullMoveNumber = fullMoveNumber;
    }

    /**
     * Возвращает текущий статус партии.
     *
     * @return статус партии
     */
    public GameStatus getStatus() {
        return status;
    }

    /**
     * Устанавливает статус партии.
     *
     * @param status новый статус
     */
    public void setStatus(GameStatus status) {
        this.status = Objects.requireNonNull(status, "status не должен быть null");
    }

    /**
     * Возвращает неизменяемую карту количества повторений позиций.
     *
     * @return карта {@code ключ позиции -> число повторений}
     */
    public Map<String, Integer> getPositionCounts() {
        return Collections.unmodifiableMap(positionCounts);
    }

    /**
     * Возвращает неизменяемую историю выполненных ходов.
     *
     * @return список ходов в хронологическом порядке
     */
    public List<Move> getMoveHistory() {
        return Collections.unmodifiableList(moveHistory);
    }

    /**
     * Добавляет ход в конец истории партии.
     *
     * @param move выполненный ход
     */
    public void addMoveToHistory(Move move) {
        moveHistory.add(Objects.requireNonNull(move, "move не должен быть null"));
    }

    /**
     * Удаляет последний ход из истории партии (используется при отмене хода).
     *
     * @return удалённый ход или {@code null}, если история пуста
     */
    public Move removeLastMoveFromHistory() {
        if (moveHistory.isEmpty()) {
            return null;
        }
        return moveHistory.remove(moveHistory.size() - 1);
    }

    /**
     * Формирует уникальный строковый ключ текущей позиции для обнаружения троекратного повторения.
     *
     * @return канонический ключ позиции
     */
    public String toPositionKey() {
        String epKey = enPassantTargets.isEmpty()
                ? "-"
                : enPassantTargets.stream()
                        .sorted()
                        .map(Position::toNotation)
                        .collect(Collectors.joining(","));
        return board.toLayoutKey()
                + "|" + currentTurn.name()
                + "|" + castlingRights.toKey()
                + "|" + epKey;
    }

    /**
     * Увеличивает счётчик текущей позиции на 1 и возвращает полученный ключ.
     *
     * @return ключ зарегистрированной позиции
     */
    public String recordCurrentPosition() {
        String key = toPositionKey();
        positionCounts.merge(key, 1, Integer::sum);
        return key;
    }

    /**
     * Уменьшает счётчик указанного ключа позиции на 1 (удаляет ключ при достижении нуля).
     *
     * @param key ранее зарегистрированный ключ позиции
     */
    public void decrementPositionCount(String key) {
        if (key == null) {
            return;
        }
        positionCounts.computeIfPresent(key, (k, count) -> count <= 1 ? null : count - 1);
    }

    /**
     * Возвращает количество раз, которое текущая позиция уже встречалась в партии.
     *
     * @return число повторений текущей позиции
     */
    public int getCurrentPositionCount() {
        return positionCounts.getOrDefault(toPositionKey(), 0);
    }

    /**
     * Создаёт глубокую независимую копию состояния партии.
     *
     * @return копия {@link GameState}
     */
    public GameState copy() {
        return new GameState(
                board.copy(),
                currentTurn,
                castlingRights,
                enPassantTargets,
                enPassantPawnPosition,
                halfMoveClock,
                fullMoveNumber,
                status,
                positionCounts,
                moveHistory
        );
    }
}
