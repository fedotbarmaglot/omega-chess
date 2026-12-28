package ru.omegachess.player;

import ru.omegachess.model.Board;
import ru.omegachess.model.Color;
import ru.omegachess.model.GameStatus;
import ru.omegachess.model.Move;
import ru.omegachess.model.OmegaChessGame;
import ru.omegachess.model.PieceType;
import ru.omegachess.model.piece.Piece;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;

/**
 * Однопоточный бот на основе алгоритма минимакса с альфа-бета отсечением.
 * <p>
 * Поиск всегда выполняется на изолированной копии {@link OmegaChessGame#copy()},
 * поэтому слушатели событий и история отмены/повтора исходной партии не затрагиваются.
 * </p>
 */
public class MinimaxBot implements MoveStrategy {

    private static final int MATE_SCORE = 100_000;
    private static final int INFINITY = 1_000_000;

    private final int depth;
    private final long seed;
    private final BoardEvaluator evaluator;

    /**
     * Создаёт бота с указанной глубиной поиска и зерном для детерминированной сортировки равных ходов.
     *
     * @param depth глубина перебора в полуходах (не меньше 1)
     * @param seed  зерно для воспроизводимого разрешения ничьих между равноценными ходами
     */
    public MinimaxBot(int depth, long seed) {
        this(depth, seed, new BoardEvaluator());
    }

    /**
     * Создаёт бота с пользовательским оценщиком позиции.
     *
     * @param depth     глубина перебора в полуходах (не меньше 1)
     * @param seed      зерно для разрешения равенств
     * @param evaluator оценщик позиции
     */
    public MinimaxBot(int depth, long seed, BoardEvaluator evaluator) {
        if (depth < 1) {
            throw new IllegalArgumentException("Глубина поиска должна быть >= 1, получено: " + depth);
        }
        this.depth = depth;
        this.seed = seed;
        this.evaluator = Objects.requireNonNull(evaluator, "evaluator не должен быть null");
    }

    /**
     * Возвращает глубину перебора в полуходах.
     *
     * @return глубина поиска
     */
    public int getDepth() {
        return depth;
    }

    /**
     * Возвращает зерно сортировки.
     *
     * @return значение seed
     */
    public long getSeed() {
        return seed;
    }

    @Override
    public Move chooseMove(OmegaChessGame game) {
        OmegaChessGame working = game.copy();
        List<Move> orderedMoves = orderMoves(working.getBoard(), working.getLegalMoves(), seed);
        if (orderedMoves.isEmpty()) {
            throw new IllegalStateException("Нет доступных ходов для выбора");
        }

        boolean maximizing = working.getCurrentTurn() == Color.WHITE;
        Move bestMove = orderedMoves.get(0);
        int bestScore = maximizing ? -INFINITY : INFINITY;

        for (Move move : orderedMoves) {
            int score = searchSubtree(working, move, depth, seed, evaluator);
            if (isBetter(score, bestScore, maximizing)) {
                bestScore = score;
                bestMove = move;
            }
        }

        return bestMove;
    }

    @Override
    public String getName() {
        return "MinimaxBot (depth=" + depth + ", seed=" + seed + ")";
    }

    /**
     * Детерминированно упорядочивает список ходов (сначала взятия и превращения,
     * затем стабильный хеш от зерна и строковой нотации).
     * Общий порядок гарантирует совпадение результата с {@link ParallelMinimaxBot}.
     *
     * @param board текущая доска
     * @param moves список легальных ходов
     * @param seed  зерно для tie-breaking
     * @return новый отсортированный список ходов
     */
    static List<Move> orderMoves(Board board, List<Move> moves, long seed) {
        Comparator<Move> comparator = Comparator
                .comparingInt((Move m) -> captureValue(board, m)).reversed()
                .thenComparing(Comparator.comparingInt(MinimaxBot::promotionValue).reversed())
                .thenComparingInt(m -> tieBreaker(seed, m))
                .thenComparing(Move::toNotation);

        List<Move> ordered = new ArrayList<>(moves);
        ordered.sort(comparator);
        return ordered;
    }

    /**
     * Оценивает один корневой ход на заданную глубину с альфа-бета отсечением.
     *
     * @param workingGame изолированная копия партии (после возврата восстанавливается)
     * @param rootMove    исследуемый первый ход
     * @param depth       полная глубина поиска (включая {@code rootMove})
     * @param seed        зерно упорядочивания
     * @param evaluator   оценщик позиции
     * @return оценка позиции с точки зрения белых
     */
    static int searchSubtree(
            OmegaChessGame workingGame,
            Move rootMove,
            int depth,
            long seed,
            BoardEvaluator evaluator
    ) {
        workingGame.makeMove(rootMove);
        boolean nextMaximizing = workingGame.getCurrentTurn() == Color.WHITE;
        int score = alphabeta(workingGame, depth - 1, -INFINITY, INFINITY, nextMaximizing, seed, evaluator);
        workingGame.undo();
        return score;
    }

    /**
     * Проверяет, строго ли лучше оценка {@code candidate} по сравнению с {@code currentBest}.
     *
     * @param candidate   оценка нового хода
     * @param currentBest текущая лучшая оценка
     * @param maximizing  {@code true} для белых, {@code false} для чёрных
     * @return {@code true}, если кандидат строго лучше
     */
    static boolean isBetter(int candidate, int currentBest, boolean maximizing) {
        return maximizing ? candidate > currentBest : candidate < currentBest;
    }

    private static int alphabeta(
            OmegaChessGame game,
            int remainingDepth,
            int alpha,
            int beta,
            boolean maximizing,
            long seed,
            BoardEvaluator evaluator
    ) {
        GameStatus status = game.getStatus();
        if (status.isFinished()) {
            return terminalScore(status, remainingDepth);
        }
        if (remainingDepth == 0) {
            return evaluator.evaluate(game.getBoard());
        }

        List<Move> moves = orderMoves(game.getBoard(), game.getLegalMoves(), seed);
        if (maximizing) {
            int value = -INFINITY;
            for (Move move : moves) {
                game.makeMove(move);
                int child = alphabeta(game, remainingDepth - 1, alpha, beta, false, seed, evaluator);
                game.undo();
                value = Math.max(value, child);
                alpha = Math.max(alpha, value);
                if (alpha >= beta) {
                    break;
                }
            }
            return value;
        } else {
            int value = INFINITY;
            for (Move move : moves) {
                game.makeMove(move);
                int child = alphabeta(game, remainingDepth - 1, alpha, beta, true, seed, evaluator);
                game.undo();
                value = Math.min(value, child);
                beta = Math.min(beta, value);
                if (alpha >= beta) {
                    break;
                }
            }
            return value;
        }
    }

    private static int terminalScore(GameStatus status, int remainingDepth) {
        return switch (status) {
            case WHITE_WINS -> MATE_SCORE + remainingDepth;
            case BLACK_WINS -> -(MATE_SCORE + remainingDepth);
            default -> 0;
        };
    }

    private static int captureValue(Board board, Move move) {
        if (move.enPassant()) {
            return PieceType.PAWN.materialValue();
        }
        return board.getPiece(move.to())
                .map(Piece::getType)
                .map(PieceType::materialValue)
                .orElse(0);
    }

    private static int promotionValue(Move move) {
        return move.promotion() == null ? 0 : move.promotion().materialValue();
    }

    private static int tieBreaker(long seed, Move move) {
        long mixed = seed * 31L + move.toNotation().hashCode();
        return Long.hashCode(mixed);
    }
}
