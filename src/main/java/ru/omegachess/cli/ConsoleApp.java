package ru.omegachess.cli;

import ru.omegachess.model.GameEvent;
import ru.omegachess.model.IllegalMoveException;
import ru.omegachess.model.Move;
import ru.omegachess.model.OmegaChessGame;

import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Scanner;
import java.util.stream.Collectors;

/**
 * Консольное приложение для игры в Омега-шахматы (ввод и вывод полностью отделены от модели).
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
     * Точка входа в консольное приложение Омега-шахмат.
     *
     * @param args аргументы командной строки (не используются)
     */
    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in, StandardCharsets.UTF_8);
        new ConsoleApp(scanner).run();
    }

    /**
     * Запускает интерактивную партию двух игроков за консолью.
     */
    public void run() {
        OmegaChessGame game = new OmegaChessGame();
        game.addListener(event -> System.out.println("  >> " + BoardRenderer.formatEvent(event)));

        System.out.println("=== Омега-шахматы (10x10 + w1..w4) ===");
        System.out.println("Команды: <ход> (например e1e4, w1a0, f0h0, e8e9Q), moves, undo, redo, quit");

        while (!game.getStatus().isFinished()) {
            System.out.println();
            System.out.print(BoardRenderer.render(game.getBoard()));
            System.out.print("Ход " + game.getState().getFullMoveNumber()
                    + " (" + game.getCurrentTurn().displayName() + ") > ");

            if (!scanner.hasNextLine()) {
                break;
            }
            String input = scanner.nextLine().trim();
            if (input.isEmpty()) {
                continue;
            }
            if (input.equalsIgnoreCase("quit") || input.equalsIgnoreCase("exit")) {
                System.out.println("Выход из партии.");
                return;
            }
            if (input.equalsIgnoreCase("moves")) {
                List<Move> moves = game.getLegalMoves();
                String list = moves.stream().map(Move::toNotation).collect(Collectors.joining(" "));
                System.out.println("Доступные ходы (" + moves.size() + "): " + list);
                continue;
            }
            if (input.equalsIgnoreCase("undo")) {
                List<GameEvent> events = game.undo();
                if (events.isEmpty()) {
                    System.out.println("Нечего отменять.");
                }
                continue;
            }
            if (input.equalsIgnoreCase("redo")) {
                List<GameEvent> events = game.redo();
                if (events.isEmpty()) {
                    System.out.println("Нечего повторять.");
                }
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
}
