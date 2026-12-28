package ru.omegachess.io;

import ru.omegachess.model.Move;
import ru.omegachess.model.OmegaChessGame;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * Запись и чтение журнала ходов партии в текстовом формате,
 * а также повторное воспроизведение партии с проверкой всех правил.
 */
public final class GameNotationIO {

    private GameNotationIO() {
    }

    /**
     * Сохраняет историю ходов партии в текстовый файл (формат: {@code 1. e1e4 e8e5}).
     *
     * @param game партия, историю которой нужно сохранить
     * @param path путь к выходному файлу
     * @throws IOException при ошибке записи файла
     */
    public static void saveMoveLog(OmegaChessGame game, Path path) throws IOException {
        Objects.requireNonNull(game, "game не должен быть null");
        Objects.requireNonNull(path, "path не должен быть null");

        Path parent = path.getParent();
        if (parent != null) {
            Files.createDirectories(parent);
        }

        StringBuilder sb = new StringBuilder();
        sb.append("# Omega Chess Move Log\n");
        sb.append("# Status: ").append(game.getStatus().name()).append('\n');

        List<Move> moves = game.getState().getMoveHistory();
        for (int i = 0; i < moves.size(); i += 2) {
            int moveNumber = (i / 2) + 1;
            sb.append(moveNumber).append(". ").append(moves.get(i).toNotation());
            if (i + 1 < moves.size()) {
                sb.append(' ').append(moves.get(i + 1).toNotation());
            }
            sb.append('\n');
        }

        Files.writeString(path, sb.toString(), StandardCharsets.UTF_8);
    }

    /**
     * Считывает список координатных нотаций ходов из текстового журнала,
     * игнорируя комментарии (строки с {@code #}) и номера ходов (например, {@code 1.}).
     *
     * @param path путь к файлу журнала
     * @return список строковых нотаций ходов
     * @throws IOException при ошибке чтения файла
     */
    public static List<String> loadMoveNotations(Path path) throws IOException {
        Objects.requireNonNull(path, "path не должен быть null");
        List<String> lines = Files.readAllLines(path, StandardCharsets.UTF_8);
        List<String> notations = new ArrayList<>();

        for (String line : lines) {
            String trimmed = line.trim();
            if (trimmed.isEmpty() || trimmed.startsWith("#")) {
                continue;
            }
            for (String token : trimmed.split("\\s+")) {
                if (token.matches("\\d+\\.?")) {
                    continue;
                }
                notations.add(token);
            }
        }
        return notations;
    }

    /**
     * Воспроизводит партию с начальной позиции по файлу журнала ходов.
     *
     * @param path путь к файлу журнала
     * @return восстановленная партия в итоговой позиции
     * @throws IOException при ошибке чтения файла
     */
    public static OmegaChessGame replayFromFile(Path path) throws IOException {
        return replayMoves(loadMoveNotations(path));
    }

    /**
     * Воспроизводит партию с начальной позиции по списку нотаций ходов.
     *
     * @param notations последовательность ходов (например, {@code ["e1e4", "e8e5"]})
     * @return партия, прошедшая через все указанные ходы
     */
    public static OmegaChessGame replayMoves(List<String> notations) {
        Objects.requireNonNull(notations, "notations не должен быть null");
        OmegaChessGame game = new OmegaChessGame();
        for (String notation : notations) {
            game.makeMove(notation);
        }
        return game;
    }
}
