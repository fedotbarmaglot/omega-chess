package ru.omegachess.model.command;

import ru.omegachess.model.Board;
import ru.omegachess.model.CastlingRights;
import ru.omegachess.model.Color;
import ru.omegachess.model.GameState;
import ru.omegachess.model.GameStatus;
import ru.omegachess.model.Move;
import ru.omegachess.model.PieceType;
import ru.omegachess.model.Position;
import ru.omegachess.model.piece.Piece;
import ru.omegachess.model.piece.PieceFactory;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * Обратимая команда выполнения одного легального хода в Омега-шахматах.
 * Полностью сохраняет снимок затронутых полей для безошибочного {@link #undo()} и {@code redo()}.
 */
public class MoveCommand implements Command {

    private final GameState state;
    private final Move move;

    private Piece movedPiece;
    private Piece capturedPiece;
    private Position capturedPosition;

    private Position rookFrom;
    private Position rookTo;
    private Piece castlingRook;

    private CastlingRights previousCastlingRights;
    private List<Position> previousEnPassantTargets;
    private Position previousEnPassantPawnPosition;
    private int previousHalfMoveClock;
    private int previousFullMoveNumber;
    private GameStatus previousStatus;
    private String recordedPositionKey;

    /**
     * Создаёт команду для выполнения хода над указанным состоянием партии.
     *
     * @param state изменяемое состояние партии
     * @param move  нормализованный легальный ход
     */
    public MoveCommand(GameState state, Move move) {
        this.state = Objects.requireNonNull(state, "state не должен быть null");
        this.move = Objects.requireNonNull(move, "move не должен быть null");
    }

    /**
     * Возвращает ход, связанный с этой командой.
     *
     * @return объект хода
     */
    public Move getMove() {
        return move;
    }

    /**
     * Возвращает фигуру, сделавшую ход (доступно после {@link #execute()}).
     *
     * @return походившая фигура
     */
    public Piece getMovedPiece() {
        return movedPiece;
    }

    /**
     * Возвращает взятую фигуру (доступно после {@link #execute()}, либо {@code null}).
     *
     * @return взятая фигура или {@code null}
     */
    public Piece getCapturedPiece() {
        return capturedPiece;
    }

    @Override
    public void execute() {
        Board board = state.getBoard();

        this.previousCastlingRights = state.getCastlingRights();
        this.previousEnPassantTargets = new ArrayList<>(state.getEnPassantTargets());
        this.previousEnPassantPawnPosition = state.getEnPassantPawnPosition();
        this.previousHalfMoveClock = state.getHalfMoveClock();
        this.previousFullMoveNumber = state.getFullMoveNumber();
        this.previousStatus = state.getStatus();

        this.movedPiece = board.removePiece(move.from());
        if (this.movedPiece == null) {
            throw new IllegalStateException("На исходной клетке " + move.from() + " нет фигуры");
        }

        if (move.enPassant()) {
            this.capturedPosition = previousEnPassantPawnPosition != null
                    ? previousEnPassantPawnPosition
                    : Position.of(move.to().col(), move.from().row());
            this.capturedPiece = board.removePiece(capturedPosition);
        } else {
            this.capturedPosition = move.to();
            this.capturedPiece = board.removePiece(move.to());
        }

        Piece placedPiece = move.promotion() != null
                ? PieceFactory.create(move.promotion(), movedPiece.getColor())
                : movedPiece;
        board.setPiece(move.to(), placedPiece);

        this.rookFrom = null;
        this.rookTo = null;
        this.castlingRook = null;
        if (move.castling()) {
            int row = move.from().row();
            boolean kingside = move.to().col() > move.from().col();
            this.rookFrom = Position.of(kingside ? 9 : 2, row);
            this.rookTo = Position.of(kingside ? 7 : 5, row);
            this.castlingRook = board.removePiece(rookFrom);
            if (castlingRook == null) {
                throw new IllegalStateException("Не найдена ладья для рокировки на клетке " + rookFrom);
            }
            board.setPiece(rookTo, castlingRook);
        }

        CastlingRights updatedRights = previousCastlingRights;
        if (movedPiece.getType() == PieceType.KING) {
            updatedRights = updatedRights.revokeForColor(movedPiece.getColor());
        }
        updatedRights = updatedRights.revokeForSquare(move.from());
        updatedRights = updatedRights.revokeForSquare(move.to());
        state.setCastlingRights(updatedRights);

        if (movedPiece.getType() == PieceType.PAWN && Math.abs(move.to().row() - move.from().row()) >= 2) {
            int step = movedPiece.getColor().pawnDirection();
            List<Position> targets = new ArrayList<>();
            for (int r = move.from().row() + step; r != move.to().row(); r += step) {
                targets.add(Position.of(move.from().col(), r));
            }
            state.setEnPassantTargets(targets);
            state.setEnPassantPawnPosition(move.to());
        } else {
            state.setEnPassantTargets(List.of());
            state.setEnPassantPawnPosition(null);
        }

        boolean resetClock = movedPiece.getType() == PieceType.PAWN || capturedPiece != null;
        state.setHalfMoveClock(resetClock ? 0 : previousHalfMoveClock + 1);
        if (movedPiece.getColor() == Color.BLACK) {
            state.setFullMoveNumber(previousFullMoveNumber + 1);
        }

        state.setCurrentTurn(movedPiece.getColor().opposite());
        state.addMoveToHistory(move);
        this.recordedPositionKey = state.recordCurrentPosition();
    }

    @Override
    public void undo() {
        Board board = state.getBoard();

        state.decrementPositionCount(recordedPositionKey);
        state.removeLastMoveFromHistory();

        if (move.castling() && castlingRook != null) {
            board.removePiece(rookTo);
            board.setPiece(rookFrom, castlingRook);
        }

        board.removePiece(move.to());
        board.setPiece(move.from(), movedPiece);

        if (capturedPiece != null && capturedPosition != null) {
            board.setPiece(capturedPosition, capturedPiece);
        }

        state.setCurrentTurn(movedPiece.getColor());
        state.setCastlingRights(previousCastlingRights);
        state.setEnPassantTargets(previousEnPassantTargets);
        state.setEnPassantPawnPosition(previousEnPassantPawnPosition);
        state.setHalfMoveClock(previousHalfMoveClock);
        state.setFullMoveNumber(previousFullMoveNumber);
        state.setStatus(previousStatus);
    }
}
