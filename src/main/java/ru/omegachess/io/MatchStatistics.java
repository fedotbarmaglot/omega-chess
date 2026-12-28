package ru.omegachess.io;

import ru.omegachess.model.Color;
import ru.omegachess.model.GameStatus;
import ru.omegachess.model.Move;
import ru.omegachess.model.OmegaChessGame;
import ru.omegachess.player.MinimaxBot;
import ru.omegachess.player.MoveStrategy;
import ru.omegachess.player.ParallelMinimaxBot;

import java.util.ArrayList;
import java.util.IntSummaryStatistics;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.function.LongFunction;
import java.util.stream.Collectors;

/**
 * Проведение серий партий между ботами, агрегация статистики через Stream API
 * и сравнение времени однопоточного и параллельного перебора.
 */
public final class MatchStatistics {

    /**
     * Результат одной партии турнира.
     *
     * @param seed       зерно партии
     * @param status     итоговый статус партии
     * @param totalPlies общее число сделанных полуходов
     * @param durationMs длительность партии в миллисекундах
     */
    public record MatchResult(long seed, GameStatus status, int totalPlies, long durationMs) {
    }

    /**
     * Сводная статистика по серии партий, вычисленная через Stream API.
     *
     * @param totalGames   всего сыграно партий
     * @param statusCounts распределение исходов по статусам
     * @param averagePlies среднее число полуходов
     * @param minPlies     минимальное число полуходов
     * @param maxPlies     максимальное число полуходов
     * @param totalMs      суммарное время расчёта в миллисекундах
     */
    public record TournamentSummary(
            int totalGames,
            Map<GameStatus, Long> statusCounts,
            double averagePlies,
            int minPlies,
            int maxPlies,
            long totalMs
    ) {
    }

    /**
     * Результат сравнения однопоточного и многопоточного минимакс-ботов на одной позиции.
     *
     * @param sequentialMove ход, выбранный {@link MinimaxBot}
     * @param sequentialMs   время работы однопоточного бота (мс)
     * @param parallelMove   ход, выбранный {@link ParallelMinimaxBot}
     * @param parallelMs     время работы многопоточного бота (мс)
     * @param movesIdentical {@code true}, если оба бота выбрали один и тот же ход
     * @param threads        число потоков пула
     */
    public record BenchmarkResult(
            Move sequentialMove,
            long sequentialMs,
            Move parallelMove,
            long parallelMs,
            boolean movesIdentical,
            int threads
    ) {
    }

    private MatchStatistics() {
    }

    /**
     * Запускает серию воспроизводимых партий между двумя фабриками стратегий.
     *
     * @param games        количество партий
     * @param baseSeed     базовое зерно серии
     * @param maxPlies     ограничение длины одной партии в полуходах
     * @param whiteFactory фабрика стратегии белых от зерна партии
     * @param blackFactory фабрика стратегии чёрных от зерна партии
     * @return список результатов сыгранных партий
     */
    public static List<MatchResult> runTournament(
            int games,
            long baseSeed,
            int maxPlies,
            LongFunction<MoveStrategy> whiteFactory,
            LongFunction<MoveStrategy> blackFactory
    ) {
        if (games < 1) {
            throw new IllegalArgumentException("Число партий должно быть >= 1");
        }
        if (maxPlies < 1) {
            throw new IllegalArgumentException("Лимит полуходов должен быть >= 1");
        }
        Objects.requireNonNull(whiteFactory, "whiteFactory не должен быть null");
        Objects.requireNonNull(blackFactory, "blackFactory не должен быть null");

        List<MatchResult> results = new ArrayList<>(games);
        for (int i = 0; i < games; i++) {
            long matchSeed = baseSeed + i;
            MoveStrategy white = whiteFactory.apply(matchSeed);
            MoveStrategy black = blackFactory.apply(matchSeed + 10_000L);
            results.add(playSingleGame(matchSeed, maxPlies, white, black));
        }
        return results;
    }

    /**
     * Проводит одну полную партию между двумя стратегиями до окончания или достижения лимита полуходов.
     *
     * @param seed     зерно партии для записи в результат
     * @param maxPlies максимальное число полуходов
     * @param white    стратегия белых
     * @param black    стратегия чёрных
     * @return результат партии
     */
    public static MatchResult playSingleGame(long seed, int maxPlies, MoveStrategy white, MoveStrategy black) {
        long startNs = System.nanoTime();
        OmegaChessGame game = new OmegaChessGame();
        int plies = 0;

        while (!game.getStatus().isFinished() && plies < maxPlies) {
            MoveStrategy active = game.getCurrentTurn() == Color.WHITE ? white : black;
            Move move = active.chooseMove(game);
            game.makeMove(move);
            plies++;
        }

        long durationMs = (System.nanoTime() - startNs) / 1_000_000L;
        return new MatchResult(seed, game.getStatus(), plies, durationMs);
    }

    /**
     * Вычисляет агрегированную статистику по списку результатов с использованием Stream API.
     *
     * @param results список результатов партий
     * @return сводка {@link TournamentSummary}
     */
    public static TournamentSummary summarize(List<MatchResult> results) {
        Objects.requireNonNull(results, "results не должен быть null");
        if (results.isEmpty()) {
            return new TournamentSummary(0, Map.of(), 0.0, 0, 0, 0L);
        }

        Map<GameStatus, Long> statusCounts = results.stream()
                .collect(Collectors.groupingBy(MatchResult::status, Collectors.counting()));

        IntSummaryStatistics plyStats = results.stream()
                .collect(Collectors.summarizingInt(MatchResult::totalPlies));

        long totalMs = results.stream()
                .mapToLong(MatchResult::durationMs)
                .sum();

        return new TournamentSummary(
                results.size(),
                statusCounts,
                plyStats.getAverage(),
                plyStats.getMin(),
                plyStats.getMax(),
                totalMs
        );
    }

    /**
     * Сравнивает время работы и выбранные ходы {@link MinimaxBot} и {@link ParallelMinimaxBot} на одной позиции.
     *
     * @param position исходная позиция (не изменяется)
     * @param depth    глубина поиска
     * @param seed     зерно сортировки ходов
     * @param threads  число потоков параллельного бота
     * @return объект {@link BenchmarkResult}
     */
    public static BenchmarkResult benchmarkParallelSearch(
            OmegaChessGame position,
            int depth,
            long seed,
            int threads
    ) {
        Objects.requireNonNull(position, "position не должен быть null");

        MinimaxBot sequential = new MinimaxBot(depth, seed);
        long seqStart = System.nanoTime();
        Move seqMove = sequential.chooseMove(position);
        long seqMs = (System.nanoTime() - seqStart) / 1_000_000L;

        ParallelMinimaxBot parallel = new ParallelMinimaxBot(depth, seed, threads);
        long parStart = System.nanoTime();
        Move parMove = parallel.chooseMove(position);
        long parMs = (System.nanoTime() - parStart) / 1_000_000L;

        return new BenchmarkResult(seqMove, seqMs, parMove, parMs, seqMove.equals(parMove), threads);
    }
}
