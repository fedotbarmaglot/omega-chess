package ru.omegachess.player;

import ru.omegachess.model.Color;
import ru.omegachess.model.Move;
import ru.omegachess.model.OmegaChessGame;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

/**
 * Многопоточный бот на основе минимакса с альфа-бета отсечением, использующий пул потоков {@link ExecutorService}.
 * <p>
 * Детерминизм по отношению к {@link MinimaxBot} обеспечивается тремя условиями:
 * </p>
 * <ol>
 *     <li>Одинаковая сортировка корневых ходов ({@link MinimaxBot#orderMoves}).</li>
 *     <li>Каждая задача работает на своей изолированной копии {@link OmegaChessGame#copy()} без разделяемого состояния.</li>
 *     <li>Выбор лучшего хода выполняется строго в исходном порядке списка {@code futures} с тем же строгим сравнением.</li>
 * </ol>
 */
public class ParallelMinimaxBot implements MoveStrategy {

    private static final int INFINITY = 1_000_000;

    private final int depth;
    private final long seed;
    private final int threads;
    private final BoardEvaluator evaluator;

    /**
     * Создаёт параллельного бота с заданной глубиной, зерном и числом потоков.
     *
     * @param depth   глубина перебора в полуходах (не меньше 1)
     * @param seed    зерно детерминированной сортировки
     * @param threads размер пула потоков (не меньше 1)
     */
    public ParallelMinimaxBot(int depth, long seed, int threads) {
        this(depth, seed, threads, new BoardEvaluator());
    }

    /**
     * Создаёт параллельного бота с пользовательским оценщиком позиции.
     *
     * @param depth     глубина перебора в полуходах (не меньше 1)
     * @param seed      зерно детерминированной сортировки
     * @param threads   размер пула потоков (не меньше 1)
     * @param evaluator оценщик позиции
     */
    public ParallelMinimaxBot(int depth, long seed, int threads, BoardEvaluator evaluator) {
        if (depth < 1) {
            throw new IllegalArgumentException("Глубина поиска должна быть >= 1, получено: " + depth);
        }
        if (threads < 1) {
            throw new IllegalArgumentException("Количество потоков должно быть >= 1, получено: " + threads);
        }
        this.depth = depth;
        this.seed = seed;
        this.threads = threads;
        this.evaluator = Objects.requireNonNull(evaluator, "evaluator не должен быть null");
    }

    /**
     * Возвращает глубину поиска.
     *
     * @return глубина перебора в полуходах
     */
    public int getDepth() {
        return depth;
    }

    /**
     * Возвращает число рабочих потоков пула.
     *
     * @return количество потоков
     */
    public int getThreads() {
        return threads;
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
        OmegaChessGame baseSnapshot = game.copy();
        List<Move> orderedMoves = MinimaxBot.orderMoves(baseSnapshot.getBoard(), baseSnapshot.getLegalMoves(), seed);
        if (orderedMoves.isEmpty()) {
            throw new IllegalStateException("Нет доступных ходов для выбора");
        }

        boolean maximizing = baseSnapshot.getCurrentTurn() == Color.WHITE;
        List<Future<Integer>> futures = new ArrayList<>(orderedMoves.size());

        try (ExecutorService executor = Executors.newFixedThreadPool(threads)) {
            for (Move move : orderedMoves) {
                OmegaChessGame taskCopy = baseSnapshot.copy();
                futures.add(executor.submit(
                        () -> MinimaxBot.searchSubtree(taskCopy, move, depth, seed, evaluator)
                ));
            }

            Move bestMove = orderedMoves.get(0);
            int bestScore = maximizing ? -INFINITY : INFINITY;

            for (int i = 0; i < orderedMoves.size(); i++) {
                int score = futures.get(i).get();
                if (MinimaxBot.isBetter(score, bestScore, maximizing)) {
                    bestScore = score;
                    bestMove = orderedMoves.get(i);
                }
            }
            return bestMove;
        } catch (InterruptedException ex) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException("Параллельный поиск хода был прерван", ex);
        } catch (ExecutionException ex) {
            throw new IllegalStateException("Ошибка во время параллельного поиска хода", ex.getCause());
        }
    }

    @Override
    public String getName() {
        return "ParallelMinimaxBot (depth=" + depth + ", threads=" + threads + ", seed=" + seed + ")";
    }
}
