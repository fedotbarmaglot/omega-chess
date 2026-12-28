package ru.omegachess.cli;

import ru.omegachess.io.GameNotationIO;
import ru.omegachess.io.JsonGameStorage;
import ru.omegachess.io.MatchStatistics;
import ru.omegachess.model.Color;
import ru.omegachess.model.GameEvent;
import ru.omegachess.model.IllegalMoveException;
import ru.omegachess.model.Move;
import ru.omegachess.model.OmegaChessGame;
import ru.omegachess.player.MinimaxBot;
import ru.omegachess.player.MoveStrategy;
import ru.omegachess.player.ParallelMinimaxBot;
import ru.omegachess.player.RandomBot;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;
import java.util.List;
import java.util.Scanner;
import java.util.stream.Collectors;

/**
 * Консольное приложение Омега-шахмат с поддержкой игры против человека или бота,
 * симуляции партий, турнирной статистики, сравнения параллельного поиска,
 * сохранения в JSON и повтора партии из журнала.
 */
public class ConsoleApp {

    private final Scanner scanner;

    /**
     * Создаёт консольное приложение поверх указанного потока ввода.
     *
     * @param scanner источник пользовательских команд
     */
    public ConsoleApp(Scanner scanner) {
        this.scanner = scanner;
    }

    /**
     * Точка входа в приложение.
     *
     * @param args аргументы командной строки (не используются)
     */
    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in, StandardCharsets.UTF_8);
        new ConsoleApp(scanner).run();
    }

    /**
     * Запускает главное меню приложения.
     */
    public void run() {
        System.out.println("=== Омега-шахматы (доска 10x10 + угловые клетки w1..w4) ===");
        while (true) {
            System.out.println();
            System.out.println("Выберите режим:");
            System.out.println("  1. Человек против Человека");
            System.out.println("  2. Человек против Бота");
            System.out.println("  3. Симуляция Бот против Бота");
            System.out.println("  4. Турнир и статистика (Stream API)");
            System.out.println("  5. Сравнение MinimaxBot и ParallelMinimaxBot");
            System.out.println("  6. Загрузить партию из JSON");
            System.out.println("  7. Повторить партию из файла журнала");
            System.out.println("  0. Выход");
            System.out.print("> ");

            String choice = readLineOrNull();
            if (choice == null || choice.equals("0")) {
                System.out.println("До свидания!");
                return;
            }

            switch (choice) {
                case "1" -> playInteractive(new OmegaChessGame(), null, null);
                case "2" -> startHumanVsBot();
                case "3" -> startBotVsBot();
                case "4" -> runTournamentMenu();
                case "5" -> runBenchmarkMenu();
                case "6" -> loadJsonAndPlay();
                case "7" -> replayFileAndPlay();
                default -> System.out.println("Неизвестный пункт меню: " + choice);
            }
        }
    }

    private void startHumanVsBot() {
        System.out.print("Играть за белых (w) или чёрных (b)? [w]: ");
        String sideInput = readLineOrDefault("w");
        boolean humanWhite = !sideInput.equalsIgnoreCase("b");
        MoveStrategy bot = promptBotConfig("Выбор бота");
        if (bot == null) {
            return;
        }
        if (humanWhite) {
            playInteractive(new OmegaChessGame(), null, bot);
        } else {
            playInteractive(new OmegaChessGame(), bot, null);
        }
    }

    private void startBotVsBot() {
        MoveStrategy white = promptBotConfig("Бот для белых");
        MoveStrategy black = promptBotConfig("Бот для чёрных");
        if (white == null || black == null) {
            return;
        }
        int maxPlies = promptInt("Максимум полуходов", 60, 1, 500);
        OmegaChessGame game = new OmegaChessGame();
        game.addListener(event -> System.out.println("  >> " + BoardRenderer.formatEvent(event)));

        int plies = 0;
        while (!game.getStatus().isFinished() && plies < maxPlies) {
            MoveStrategy active = game.getCurrentTurn() == Color.WHITE ? white : black;
            Move move = active.chooseMove(game);
            game.makeMove(move);
            plies++;
        }

        System.out.println();
        System.out.print(BoardRenderer.render(game.getBoard()));
        System.out.println("Завершено за " + plies + " полуходов. Статус: " + game.getStatus().description());
    }

    private void runTournamentMenu() {
        int games = promptInt("Количество партий", 10, 1, 500);
        int maxPlies = promptInt("Максимум полуходов на партию", 40, 1, 300);
        long baseSeed = promptLong("Базовое зерно (seed)", 42L);

        List<MatchStatistics.MatchResult> results = MatchStatistics.runTournament(
                games,
                baseSeed,
                maxPlies,
                RandomBot::new,
                RandomBot::new
        );
        MatchStatistics.TournamentSummary summary = MatchStatistics.summarize(results);

        System.out.println();
        System.out.println("--- Сводка турнира (RandomBot vs RandomBot) ---");
        System.out.println("Партий сыграно: " + summary.totalGames());
        System.out.printf("Полуходы (мин / среднее / макс): %d / %.2f / %d%n",
                summary.minPlies(), summary.averagePlies(), summary.maxPlies());
        System.out.println("Общее время: " + summary.totalMs() + " мс");
        System.out.println("Распределение статусов:");
        summary.statusCounts().forEach((status, count) ->
                System.out.println("  - " + status.description() + ": " + count));
    }

    private void runBenchmarkMenu() {
        int depth = promptInt("Глубина поиска (рекомендуется 2)", 2, 1, 3);
        int threads = promptInt("Количество потоков", Math.max(2, Runtime.getRuntime().availableProcessors()), 1, 16);
        long seed = promptLong("Зерно сортировки (seed)", 123L);

        System.out.println("Запуск сравнения на начальной позиции...");
        MatchStatistics.BenchmarkResult result = MatchStatistics.benchmarkParallelSearch(
                new OmegaChessGame(), depth, seed, threads
        );

        System.out.println("--- Результат сравнения ---");
        System.out.println("Однопоточный MinimaxBot:      ход = " + result.sequentialMove()
                + ", время = " + result.sequentialMs() + " мс");
        System.out.println("Параллельный (" + result.threads() + " потоков): ход = " + result.parallelMove()
                + ", время = " + result.parallelMs() + " мс");
        System.out.println("Ходы совпадают: " + (result.movesIdentical() ? "ДА" : "НЕТ"));
    }

    private void loadJsonAndPlay() {
        System.out.print("Путь к JSON-файлу: ");
        String pathInput = readLineOrNull();
        if (pathInput == null || pathInput.isBlank()) {
            return;
        }
        try {
            OmegaChessGame game = JsonGameStorage.load(Path.of(pathInput));
            System.out.println("Партия загружена. Ход: " + game.getCurrentTurn().displayName());
            playInteractive(game, null, null);
        } catch (IOException | IllegalArgumentException ex) {
            System.out.println("Ошибка загрузки JSON: " + ex.getMessage());
        }
    }

    private void replayFileAndPlay() {
        System.out.print("Путь к файлу журнала ходов: ");
        String pathInput = readLineOrNull();
        if (pathInput == null || pathInput.isBlank()) {
            return;
        }
        try {
            OmegaChessGame game = GameNotationIO.replayFromFile(Path.of(pathInput));
            System.out.println("Повтор выполнен (" + game.getState().getMoveHistory().size() + " полуходов).");
            playInteractive(game, null, null);
        } catch (IOException | IllegalMoveException | IllegalArgumentException ex) {
            System.out.println("Ошибка повтора партии: " + ex.getMessage());
        }
    }

    private void playInteractive(OmegaChessGame game, MoveStrategy whiteBot, MoveStrategy blackBot) {
        game.addListener(event -> System.out.println("  >> " + BoardRenderer.formatEvent(event)));
        System.out.println("Команды: <ход> (e1e4, w1a0, f0h0, e8e9Q), moves, undo, redo, save <file.json>, export <file.txt>, quit");

        while (!game.getStatus().isFinished()) {
            System.out.println();
            System.out.print(BoardRenderer.render(game.getBoard()));

            MoveStrategy bot = game.getCurrentTurn() == Color.WHITE ? whiteBot : blackBot;
            if (bot != null) {
                Move move = bot.chooseMove(game);
                System.out.println(bot.getName() + " выбирает ход: " + move.toNotation());
                game.makeMove(move);
                continue;
            }

            System.out.print("Ход " + game.getState().getFullMoveNumber()
                    + " (" + game.getCurrentTurn().displayName() + ") > ");
            String input = readLineOrNull();
            if (input == null || input.equalsIgnoreCase("quit") || input.equalsIgnoreCase("exit")) {
                System.out.println("Возврат в меню.");
                return;
            }
            if (input.isEmpty()) {
                continue;
            }
            if (handleInGameCommand(game, input)) {
                continue;
            }

            try {
                game.makeMove(input);
            } catch (IllegalMoveException | IllegalArgumentException ex) {
                System.out.println("Ошибка: " + ex.getMessage());
            }
        }

        System.out.println();
        System.out.print(BoardRenderer.render(game.getBoard()));
        System.out.println("Итог: " + game.getStatus().description());
    }

    private boolean handleInGameCommand(OmegaChessGame game, String input) {
        if (input.equalsIgnoreCase("moves")) {
            List<Move> moves = game.getLegalMoves();
            String list = moves.stream().map(Move::toNotation).collect(Collectors.joining(" "));
            System.out.println("Доступные ходы (" + moves.size() + "): " + list);
            return true;
        }
        if (input.equalsIgnoreCase("undo")) {
            List<GameEvent> events = game.undo();
            if (events.isEmpty()) {
                System.out.println("Нечего отменять.");
            }
            return true;
        }
        if (input.equalsIgnoreCase("redo")) {
            List<GameEvent> events = game.redo();
            if (events.isEmpty()) {
                System.out.println("Нечего повторять.");
            }
            return true;
        }
        if (input.startsWith("save ")) {
            String target = input.substring(5).trim();
            try {
                JsonGameStorage.save(game, Path.of(target));
                System.out.println("Партия сохранена в JSON: " + target);
            } catch (IOException ex) {
                System.out.println("Ошибка сохранения JSON: " + ex.getMessage());
            }
            return true;
        }
        if (input.startsWith("export ")) {
            String target = input.substring(7).trim();
            try {
                GameNotationIO.saveMoveLog(game, Path.of(target));
                System.out.println("Журнал ходов сохранён: " + target);
            } catch (IOException ex) {
                System.out.println("Ошибка экспорта журнала: " + ex.getMessage());
            }
            return true;
        }
        return false;
    }

    private MoveStrategy promptBotConfig(String title) {
        System.out.println(title + ": 1 — RandomBot, 2 — MinimaxBot, 3 — ParallelMinimaxBot");
        System.out.print("Тип [1]: ");
        String type = readLineOrDefault("1");
        long seed = promptLong("Зерно (seed)", 42L);
        return switch (type) {
            case "1" -> new RandomBot(seed);
            case "2" -> new MinimaxBot(promptInt("Глубина", 2, 1, 3), seed);
            case "3" -> new ParallelMinimaxBot(
                    promptInt("Глубина", 2, 1, 3),
                    seed,
                    promptInt("Потоки", 4, 1, 16)
            );
            default -> {
                System.out.println("Неизвестный тип бота.");
                yield null;
            }
        };
    }

    private String readLineOrNull() {
        return scanner.hasNextLine() ? scanner.nextLine().trim() : null;
    }

    private String readLineOrDefault(String defaultValue) {
        String line = readLineOrNull();
        return (line == null || line.isEmpty()) ? defaultValue : line;
    }

    private int promptInt(String label, int defaultValue, int min, int max) {
        System.out.print(label + " [" + defaultValue + "]: ");
        String raw = readLineOrNull();
        if (raw == null || raw.isEmpty()) {
            return defaultValue;
        }
        try {
            int parsed = Integer.parseInt(raw);
            return Math.max(min, Math.min(max, parsed));
        } catch (NumberFormatException ex) {
            System.out.println("Неверное число, используется значение по умолчанию: " + defaultValue);
            return defaultValue;
        }
    }

    private long promptLong(String label, long defaultValue) {
        System.out.print(label + " [" + defaultValue + "]: ");
        String raw = readLineOrNull();
        if (raw == null || raw.isEmpty()) {
            return defaultValue;
        }
        try {
            return Long.parseLong(raw);
        } catch (NumberFormatException ex) {
            System.out.println("Неверное число, используется значение по умолчанию: " + defaultValue);
            return defaultValue;
        }
    }
}
