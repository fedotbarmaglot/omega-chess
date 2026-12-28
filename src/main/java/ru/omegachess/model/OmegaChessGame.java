package ru.omegachess.model;

import ru.omegachess.model.command.CommandHistory;
import ru.omegachess.model.command.MoveCommand;
import ru.omegachess.model.piece.Piece;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.function.Consumer;

/**
 * Основной движок партии Омега-шахмат.
 * <p>
 * Полностью отделён от консольного вывода: не обращается к {@code System.out}/{@code System.err},
 * а возвращает доменные события {@link GameEvent} и поддерживает подписку наблюдателей
 * через {@link #addListener(Consumer)}.
 * </p>
 */
public class OmegaChessGame {

    private static final int[][] KNIGHT_OFFSETS = {
            {-2, -1}, {-2, 1}, {-1, -2}, {-1, 2},
            {1, -2},  {1, 2},  {2, -1},  {2, 1}
    };
    private static final int[][] KING_OFFSETS = {
            {-1, -1}, {0, -1}, {1, -1},
            {-1, 0},           {1, 0},
            {-1, 1},  {0, 1},  {1, 1}
    };
    private static final int[][] CHAMPION_OFFSETS = {
            {-1, 0}, {1, 0}, {0, -1}, {0, 1},
            {-2, 0}, {2, 0}, {0, -2}, {0, 2},
            {-2, -2}, {-2, 2}, {2, -2}, {2, 2}
    };
    private static final int[][] WIZARD_OFFSETS = {
            {-1, -1}, {-1, 1}, {1, -1}, {1, 1},
            {-3, -1}, {-3, 1}, {3, -1}, {3, 1},
            {-1, -3}, {-1, 3}, {1, -3}, {1, 3}
    };
    private static final int[][] ORTHOGONAL_DIRS = {
            {0, -1}, {0, 1}, {-1, 0}, {1, 0}
    };
    private static final int[][] DIAGONAL_DIRS = {
            {-1, -1}, {1, -1}, {-1, 1}, {1, 1}
    };

    private static final Comparator<Move> CANONICAL_MOVE_ORDER = Comparator.comparing(Move::toNotation);

    private final GameState state;
    private final CommandHistory<MoveCommand> commandHistory = new CommandHistory<>();
    private final List<Consumer<GameEvent>> listeners = new ArrayList<>();

    /**
     * Создаёт новую партию со стандартной стартовой расстановкой.
     */
    public OmegaChessGame() {
        this(GameState.initial());
    }

    /**
     * Создаёт движок партии поверх указанного состояния.
     *
     * @param state состояние партии
     */
    public OmegaChessGame(GameState state) {
        this.state = Objects.requireNonNull(state, "state не должен быть null");
    }

    /**
     * Возвращает текущее состояние партии.
     *
     * @return состояние {@link GameState}
     */
    public GameState getState() {
        return state;
    }

    /**
     * Возвращает доску текущей партии.
     *
     * @return доска {@link Board}
     */
    public Board getBoard() {
        return state.getBoard();
    }

    /**
     * Возвращает сторону, которая должна ходить следующей.
     *
     * @return цвет активного игрока
     */
    public Color getCurrentTurn() {
        return state.getCurrentTurn();
    }

    /**
     * Возвращает текущий статус партии.
     *
     * @return статус {@link GameStatus}
     */
    public GameStatus getStatus() {
        return state.getStatus();
    }

    /**
     * Регистрирует наблюдателя доменных событий (паттерн «Наблюдатель»).
     *
     * @param listener обработчик события
     */
    public void addListener(Consumer<GameEvent> listener) {
        listeners.add(Objects.requireNonNull(listener, "listener не должен быть null"));
    }

    /**
     * Удаляет ранее зарегистрированного наблюдателя.
     *
     * @param listener обработчик события
     */
    public void removeListener(Consumer<GameEvent> listener) {
        listeners.remove(listener);
    }

    /**
     * Проверяет, атакована ли клетка {@code target} фигурами цвета {@code byColor}.
     * Проверка выполняется геометрически без рекурсивного вызова генерации рокировок.
     *
     * @param board   доска
     * @param target  проверяемая клетка
     * @param byColor цвет атакующей стороны
     * @return {@code true}, если клетка находится под боем
     */
    public boolean isSquareAttacked(Board board, Position target, Color byColor) {
        if (!target.isWizardCorner()) {
            int pawnRowOffset = -byColor.pawnDirection();
            if (hasPieceAtOffset(board, target, -1, pawnRowOffset, byColor, PieceType.PAWN)
                    || hasPieceAtOffset(board, target, 1, pawnRowOffset, byColor, PieceType.PAWN)) {
                return true;
            }
        }

        if (isAttackedByOffsets(board, target, KNIGHT_OFFSETS, byColor, PieceType.KNIGHT)
                || isAttackedByOffsets(board, target, KING_OFFSETS, byColor, PieceType.KING)
                || isAttackedByOffsets(board, target, CHAMPION_OFFSETS, byColor, PieceType.CHAMPION)
                || isAttackedByOffsets(board, target, WIZARD_OFFSETS, byColor, PieceType.WIZARD)) {
            return true;
        }

        return isAttackedByRays(board, target, ORTHOGONAL_DIRS, byColor, PieceType.ROOK, PieceType.QUEEN)
                || isAttackedByRays(board, target, DIAGONAL_DIRS, byColor, PieceType.BISHOP, PieceType.QUEEN);
    }

    /**
     * Проверяет, находится ли король указанного цвета под шахом.
     *
     * @param color цвет проверяемого короля
     * @return {@code true}, если король под шахом
     */
    public boolean isInCheck(Color color) {
        Optional<Position> kingPos = state.getBoard().findKing(color);
        return kingPos.isPresent() && isSquareAttacked(state.getBoard(), kingPos.get(), color.opposite());
    }

    /**
     * Возвращает все легальные ходы текущей стороны в каноническом порядке {@link Move#toNotation()}.
     *
     * @return неизменяемый отсортированный список допустимых ходов
     */
    public List<Move> getLegalMoves() {
        if (state.getStatus().isFinished()) {
            return List.of();
        }
        return generateLegalMovesForCurrentTurn();
    }

    /**
     * Возвращает все легальные ходы фигуры, стоящей на указанной клетке.
     *
     * @param from исходная клетка
     * @return список легальных ходов с данной клетки
     */
    public List<Move> getLegalMovesFrom(Position from) {
        Objects.requireNonNull(from, "from не должен быть null");
        return getLegalMoves().stream()
                .filter(move -> move.from().equals(from))
                .toList();
    }

    /**
     * Выполняет ход, заданный строковой координатной нотацией (например, {@code e1e4}, {@code w1a0}, {@code e8e9Q}).
     *
     * @param notation строковая запись хода
     * @return список событий, произошедших в результате хода
     * @throws IllegalMoveException     если ход недопустим в текущей позиции
     * @throws IllegalArgumentException если строка хода имеет некорректный формат
     */
    public List<GameEvent> makeMove(String notation) {
        return makeMove(Move.fromNotation(notation));
    }

    /**
     * Проверяет и выполняет указанный ход через {@link CommandHistory}.
     *
     * @param requested запрашиваемый ход
     * @return список доменных событий, порождённых ходом
     * @throws IllegalMoveException если партия завершена или ход нарушает правила
     */
    public List<GameEvent> makeMove(Move requested) {
        Objects.requireNonNull(requested, "requested не должен быть null");
        if (state.getStatus().isFinished()) {
            throw new IllegalMoveException("Партия уже завершена: " + state.getStatus().description());
        }

        Move matched = getLegalMoves().stream()
                .filter(candidate -> candidate.matches(requested))
                .findFirst()
                .orElseThrow(() -> new IllegalMoveException(
                        "Недопустимый ход " + requested.toNotation() + " для стороны " + state.getCurrentTurn().displayName()
                ));

        Color actor = state.getCurrentTurn();
        MoveCommand command = new MoveCommand(state, matched);
        commandHistory.execute(command);

        List<GameEvent> events = new ArrayList<>();
        PieceType capturedType = command.getCapturedPiece() == null ? null : command.getCapturedPiece().getType();
        events.add(new GameEvent.MoveExecuted(matched, command.getMovedPiece().getType(), capturedType, actor));

        updateGameStatus();
        appendStatusEvents(events);
        notifyListeners(events);
        return List.copyOf(events);
    }

    /**
     * Отменяет последний выполненный ход, если история отмены не пуста.
     *
     * @return список событий (пустой, если отменять нечего)
     */
    public List<GameEvent> undo() {
        Optional<MoveCommand> undone = commandHistory.undo();
        if (undone.isEmpty()) {
            return List.of();
        }
        List<GameEvent> events = List.of(new GameEvent.MoveUndone(undone.get().getMove()));
        notifyListeners(events);
        return events;
    }

    /**
     * Повторяет последний отменённый ход, если стек повтора не пуст.
     *
     * @return список событий (пустой, если повторять нечего)
     */
    public List<GameEvent> redo() {
        Optional<MoveCommand> redone = commandHistory.redo();
        if (redone.isEmpty()) {
            return List.of();
        }
        List<GameEvent> events = new ArrayList<>();
        events.add(new GameEvent.MoveRedone(redone.get().getMove()));
        updateGameStatus();
        appendStatusEvents(events);
        notifyListeners(events);
        return List.copyOf(events);
    }

    /**
     * Проверяет, возможна ли отмена хода.
     *
     * @return {@code true}, если можно выполнить {@link #undo()}
     */
    public boolean canUndo() {
        return commandHistory.canUndo();
    }

    /**
     * Проверяет, возможен ли повтор отменённого хода.
     *
     * @return {@code true}, если можно выполнить {@link #redo()}
     */
    public boolean canRedo() {
        return commandHistory.canRedo();
    }

    /**
     * Пересчитывает и обновляет статус партии (мат, пат, 50 ходов, троекратное повторение, недостаточность материала).
     */
    public void updateGameStatus() {
        Color turn = state.getCurrentTurn();
        List<Move> legalMoves = generateLegalMovesForCurrentTurn();

        if (legalMoves.isEmpty()) {
            if (isInCheck(turn)) {
                state.setStatus(turn == Color.WHITE ? GameStatus.BLACK_WINS : GameStatus.WHITE_WINS);
            } else {
                state.setStatus(GameStatus.DRAW_STALEMATE);
            }
            return;
        }
        if (state.getHalfMoveClock() >= 100) {
            state.setStatus(GameStatus.DRAW_FIFTY_MOVE);
            return;
        }
        if (state.getCurrentPositionCount() >= 3) {
            state.setStatus(GameStatus.DRAW_REPETITION);
            return;
        }
        if (isInsufficientMaterial()) {
            state.setStatus(GameStatus.DRAW_INSUFFICIENT_MATERIAL);
            return;
        }
        state.setStatus(GameStatus.IN_PROGRESS);
    }

    /**
     * Проверяет простейшие случаи гарантированно недостаточного материала в Омега-шахматах:
     * K против K, K+B против K, K+N против K и K+W против K.
     * Пара коней (K+2N против K) не считается ничейной, так как в угловых клетках возможен мат.
     *
     * @return {@code true}, если мат невозможен имеющимся материалом
     */
    public boolean isInsufficientMaterial() {
        List<Piece> nonKings = state.getBoard().getAllPieces().values().stream()
                .filter(piece -> piece.getType() != PieceType.KING)
                .toList();

        if (nonKings.isEmpty()) {
            return true;
        }
        if (nonKings.size() == 1) {
            PieceType type = nonKings.get(0).getType();
            return type == PieceType.BISHOP || type == PieceType.KNIGHT || type == PieceType.WIZARD;
        }
        return false;
    }

    /**
     * Создаёт независимую копию партии (глубокая копия {@link GameState}, пустые стеки отмены и слушателей).
     * Используется при параллельном переборе ходов ботом.
     *
     * @return независимый экземпляр {@link OmegaChessGame}
     */
    public OmegaChessGame copy() {
        return new OmegaChessGame(state.copy());
    }

    private List<Move> generateLegalMovesForCurrentTurn() {
        Color turn = state.getCurrentTurn();
        Board board = state.getBoard();
        List<Position> enPassantTargets = state.getEnPassantTargets();

        List<Move> pseudoMoves = new ArrayList<>();
        for (Position pos : board.findPieces(turn)) {
            Piece piece = board.getPiece(pos).orElseThrow();
            pseudoMoves.addAll(piece.generatePseudoLegalMoves(board, pos, enPassantTargets));
        }
        pseudoMoves.addAll(generateCastlingMoves(turn));

        return pseudoMoves.stream()
                .filter(move -> !leavesOwnKingInCheck(move, turn))
                .sorted(CANONICAL_MOVE_ORDER)
                .toList();
    }

    private List<Move> generateCastlingMoves(Color color) {
        if (isInCheck(color)) {
            return List.of();
        }
        Board board = state.getBoard();
        CastlingRights rights = state.getCastlingRights();
        int row = color.backRankRow();
        Position kingPos = Position.of(6, row); // f0 или f9

        Optional<Piece> kingOpt = board.getPiece(kingPos);
        if (kingOpt.isEmpty() || kingOpt.get().getType() != PieceType.KING || kingOpt.get().getColor() != color) {
            return List.of();
        }

        List<Move> castles = new ArrayList<>();
        Color opponent = color.opposite();

        boolean canKingside = color == Color.WHITE ? rights.whiteKingside() : rights.blackKingside();
        if (canKingside && hasFriendlyRook(board, Position.of(9, row), color)) {
            Position g = Position.of(7, row);
            Position h = Position.of(8, row);
            if (board.isEmpty(g) && board.isEmpty(h)
                    && !isSquareAttacked(board, g, opponent)
                    && !isSquareAttacked(board, h, opponent)) {
                castles.add(Move.castling(kingPos, h));
            }
        }

        boolean canQueenside = color == Color.WHITE ? rights.whiteQueenside() : rights.blackQueenside();
        if (canQueenside && hasFriendlyRook(board, Position.of(2, row), color)) {
            Position c = Position.of(3, row);
            Position d = Position.of(4, row);
            Position e = Position.of(5, row);
            if (board.isEmpty(c) && board.isEmpty(d) && board.isEmpty(e)
                    && !isSquareAttacked(board, e, opponent)
                    && !isSquareAttacked(board, d, opponent)) {
                castles.add(Move.castling(kingPos, d));
            }
        }

        return castles;
    }

    private boolean hasFriendlyRook(Board board, Position pos, Color color) {
        return board.getPiece(pos)
                .map(piece -> piece.getColor() == color && piece.getType() == PieceType.ROOK)
                .orElse(false);
    }

    private boolean leavesOwnKingInCheck(Move move, Color movingColor) {
        MoveCommand probe = new MoveCommand(state, move);
        probe.execute();
        boolean inCheck = isInCheck(movingColor);
        probe.undo();
        return inCheck;
    }

    private boolean hasPieceAtOffset(Board board, Position origin, int dCol, int dRow, Color color, PieceType type) {
        return origin.offset(dCol, dRow)
                .flatMap(board::getPiece)
                .map(piece -> piece.getColor() == color && piece.getType() == type)
                .orElse(false);
    }

    private boolean isAttackedByOffsets(Board board, Position target, int[][] offsets, Color color, PieceType type) {
        for (int[] offset : offsets) {
            if (hasPieceAtOffset(board, target, offset[0], offset[1], color, type)) {
                return true;
            }
        }
        return false;
    }

    private boolean isAttackedByRays(
            Board board,
            Position target,
            int[][] directions,
            Color color,
            PieceType primary,
            PieceType secondary
    ) {
        for (int[] dir : directions) {
            Position current = target;
            while (true) {
                Optional<Position> nextOpt = current.offset(dir[0], dir[1]);
                if (nextOpt.isEmpty()) {
                    break;
                }
                Position next = nextOpt.get();
                Optional<Piece> occupant = board.getPiece(next);
                if (occupant.isPresent()) {
                    Piece piece = occupant.get();
                    if (piece.getColor() == color
                            && (piece.getType() == primary || piece.getType() == secondary)) {
                        return true;
                    }
                    break;
                }
                current = next;
            }
        }
        return false;
    }

    private void appendStatusEvents(List<GameEvent> events) {
        if (state.getStatus().isFinished()) {
            events.add(new GameEvent.GameFinished(state.getStatus()));
        } else if (isInCheck(state.getCurrentTurn())) {
            events.add(new GameEvent.CheckDeclared(state.getCurrentTurn()));
        }
    }

    private void notifyListeners(List<GameEvent> events) {
        for (GameEvent event : events) {
            for (Consumer<GameEvent> listener : listeners) {
                listener.accept(event);
            }
        }
    }
}
