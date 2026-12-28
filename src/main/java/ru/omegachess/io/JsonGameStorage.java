package ru.omegachess.io;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonSyntaxException;
import ru.omegachess.model.Board;
import ru.omegachess.model.CastlingRights;
import ru.omegachess.model.Color;
import ru.omegachess.model.GameState;
import ru.omegachess.model.GameStatus;
import ru.omegachess.model.Move;
import ru.omegachess.model.OmegaChessGame;
import ru.omegachess.model.PieceType;
import ru.omegachess.model.Position;
import ru.omegachess.model.piece.Piece;
import ru.omegachess.model.piece.PieceFactory;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.TreeMap;

/**
 * Сохранение и загрузка полного состояния партии Омега-шахмат в формате JSON (библиотека Gson).
 */
public final class JsonGameStorage {

    private static final Gson GSON = new GsonBuilder()
            .setPrettyPrinting()
            .create();

    private JsonGameStorage() {
    }

    /**
     * Сохраняет партию в указанный JSON-файл в кодировке UTF-8.
     *
     * @param game партия для сохранения
     * @param path путь к файлу
     * @throws IOException при ошибке создания директории или записи файла
     */
    public static void save(OmegaChessGame game, Path path) throws IOException {
        Objects.requireNonNull(game, "game не должен быть null");
        Objects.requireNonNull(path, "path не должен быть null");
        Path parent = path.getParent();
        if (parent != null) {
            Files.createDirectories(parent);
        }
        Files.writeString(path, toJson(game), StandardCharsets.UTF_8);
    }

    /**
     * Загружает и восстанавливает партию из JSON-файла в кодировке UTF-8.
     *
     * @param path путь к файлу сохранения
     * @return восстановленный экземпляр {@link OmegaChessGame}
     * @throws IOException              при ошибке чтения файла
     * @throws IllegalArgumentException если содержимое JSON повреждено или некорректно
     */
    public static OmegaChessGame load(Path path) throws IOException {
        Objects.requireNonNull(path, "path не должен быть null");
        String json = Files.readString(path, StandardCharsets.UTF_8);
        return fromJson(json);
    }

    /**
     * Сериализует текущее состояние партии в отформатированную JSON-строку.
     *
     * @param game партия
     * @return JSON-строка
     */
    public static String toJson(OmegaChessGame game) {
        Objects.requireNonNull(game, "game не должен быть null");
        return GSON.toJson(toSnapshot(game.getState()));
    }

    /**
     * Десериализует партию из JSON-строки с валидацией обязательных полей.
     *
     * @param json строка в формате JSON
     * @return восстановленная партия
     * @throws IllegalArgumentException если JSON синтаксически неверен или содержит недопустимые значения
     */
    public static OmegaChessGame fromJson(String json) {
        if (json == null || json.isBlank()) {
            throw new IllegalArgumentException("JSON-строка пуста");
        }
        GameSnapshot snapshot;
        try {
            snapshot = GSON.fromJson(json, GameSnapshot.class);
        } catch (JsonSyntaxException ex) {
            throw new IllegalArgumentException("Повреждённый JSON: " + ex.getMessage(), ex);
        }
        if (snapshot == null) {
            throw new IllegalArgumentException("Не удалось разобрать JSON-снимок партии");
        }
        return new OmegaChessGame(fromSnapshot(snapshot));
    }

    private static GameSnapshot toSnapshot(GameState state) {
        GameSnapshot snapshot = new GameSnapshot();

        Map<String, String> piecesMap = new TreeMap<>();
        for (Map.Entry<Position, Piece> entry : state.getBoard().getAllEntries()) {
            piecesMap.put(entry.getKey().toNotation(), String.valueOf(entry.getValue().toSymbol()));
        }
        snapshot.setPieces(piecesMap);
        snapshot.setCurrentTurn(state.getCurrentTurn().name());

        CastlingRights rights = state.getCastlingRights();
        snapshot.setWhiteKingside(rights.whiteKingside());
        snapshot.setWhiteQueenside(rights.whiteQueenside());
        snapshot.setBlackKingside(rights.blackKingside());
        snapshot.setBlackQueenside(rights.blackQueenside());

        List<String> epTargets = state.getEnPassantTargets().stream()
                .map(Position::toNotation)
                .toList();
        snapshot.setEnPassantTargets(new ArrayList<>(epTargets));
        snapshot.setEnPassantPawnPosition(
                state.getEnPassantPawnPosition() == null ? null : state.getEnPassantPawnPosition().toNotation()
        );
        snapshot.setHalfMoveClock(state.getHalfMoveClock());
        snapshot.setFullMoveNumber(state.getFullMoveNumber());
        snapshot.setStatus(state.getStatus().name());
        snapshot.setPositionCounts(new TreeMap<>(state.getPositionCounts()));

        List<GameSnapshot.MoveEntry> history = state.getMoveHistory().stream()
                .map(move -> new GameSnapshot.MoveEntry(
                        move.from().toNotation(),
                        move.to().toNotation(),
                        move.promotion() == null ? null : move.promotion().name(),
                        move.castling(),
                        move.enPassant()
                ))
                .toList();
        snapshot.setMoveHistory(new ArrayList<>(history));
        return snapshot;
    }

    private static GameState fromSnapshot(GameSnapshot snapshot) {
        if (snapshot.getPieces() == null) {
            throw new IllegalArgumentException("В JSON отсутствует поле pieces");
        }
        if (snapshot.getCurrentTurn() == null) {
            throw new IllegalArgumentException("В JSON отсутствует поле currentTurn");
        }
        if (snapshot.getStatus() == null) {
            throw new IllegalArgumentException("В JSON отсутствует поле status");
        }
        if (snapshot.getHalfMoveClock() < 0) {
            throw new IllegalArgumentException("halfMoveClock не может быть отрицательным");
        }
        if (snapshot.getFullMoveNumber() < 1) {
            throw new IllegalArgumentException("fullMoveNumber должен быть >= 1");
        }

        Board board = new Board();
        for (Map.Entry<String, String> entry : snapshot.getPieces().entrySet()) {
            Position pos = Position.fromNotation(entry.getKey());
            String symbol = entry.getValue();
            if (symbol == null || symbol.length() != 1) {
                throw new IllegalArgumentException("Неверный символ фигуры на клетке " + entry.getKey() + ": " + symbol);
            }
            board.setPiece(pos, PieceFactory.fromSymbol(symbol.charAt(0)));
        }

        Color turn = Color.valueOf(snapshot.getCurrentTurn());
        GameStatus status = GameStatus.valueOf(snapshot.getStatus());
        CastlingRights rights = new CastlingRights(
                snapshot.isWhiteKingside(),
                snapshot.isWhiteQueenside(),
                snapshot.isBlackKingside(),
                snapshot.isBlackQueenside()
        );

        List<Position> epTargets = new ArrayList<>();
        if (snapshot.getEnPassantTargets() != null) {
            for (String notation : snapshot.getEnPassantTargets()) {
                epTargets.add(Position.fromNotation(notation));
            }
        }
        Position epPawnPos = snapshot.getEnPassantPawnPosition() == null
                ? null
                : Position.fromNotation(snapshot.getEnPassantPawnPosition());

        List<Move> moveHistory = new ArrayList<>();
        if (snapshot.getMoveHistory() != null) {
            for (GameSnapshot.MoveEntry entry : snapshot.getMoveHistory()) {
                Position from = Position.fromNotation(entry.getFrom());
                Position to = Position.fromNotation(entry.getTo());
                PieceType promo = entry.getPromotion() == null ? null : PieceType.valueOf(entry.getPromotion());
                moveHistory.add(new Move(from, to, promo, entry.isCastling(), entry.isEnPassant()));
            }
        }

        Map<String, Integer> counts = snapshot.getPositionCounts() == null
                ? Map.of()
                : snapshot.getPositionCounts();

        return new GameState(
                board,
                turn,
                rights,
                epTargets,
                epPawnPos,
                snapshot.getHalfMoveClock(),
                snapshot.getFullMoveNumber(),
                status,
                counts,
                moveHistory
        );
    }
}
