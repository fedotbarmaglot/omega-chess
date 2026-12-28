package ru.omegachess.io;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import ru.omegachess.cli.BoardRenderer;
import ru.omegachess.model.Board;
import ru.omegachess.model.CastlingRights;
import ru.omegachess.model.Color;
import ru.omegachess.model.GameState;
import ru.omegachess.model.IllegalMoveException;
import ru.omegachess.model.OmegaChessGame;
import ru.omegachess.model.PieceType;
import ru.omegachess.model.Position;
import ru.omegachess.model.piece.PieceFactory;

import java.io.IOException;
import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class PersistenceAndReplayTest {

    @TempDir
    Path tempDir;

    @Test
    void jsonSaveAndLoadPreservesCompleteGameState() throws IOException {
        OmegaChessGame original = new OmegaChessGame();
        original.makeMove("w1a2");
        original.makeMove("e8e5");
        original.makeMove("d1d4"); // 3 клетки: создаёт 2 цели взятия на проходе (d2, d3)

        Path file = tempDir.resolve("game.json");
        JsonGameStorage.save(original, file);
        OmegaChessGame loaded = JsonGameStorage.load(file);

        assertEquals(original.getState().toPositionKey(), loaded.getState().toPositionKey());
        assertEquals(original.getCurrentTurn(), loaded.getCurrentTurn());
        assertEquals(original.getState().getCastlingRights(), loaded.getState().getCastlingRights());
        assertEquals(original.getState().getEnPassantTargets(), loaded.getState().getEnPassantTargets());
        assertEquals(original.getState().getEnPassantPawnPosition(), loaded.getState().getEnPassantPawnPosition());
        assertEquals(original.getState().getHalfMoveClock(), loaded.getState().getHalfMoveClock());
        assertEquals(original.getState().getFullMoveNumber(), loaded.getState().getFullMoveNumber());
        assertEquals(original.getStatus(), loaded.getStatus());
        assertEquals(original.getState().getPositionCounts(), loaded.getState().getPositionCounts());
        assertEquals(original.getLegalMoves(), loaded.getLegalMoves());
    }

    @Test
    void jsonSaveAndLoadPreservesCastlingAndPromotionFlags() throws IOException {
        Board board = new Board();
        board.setPiece(Position.fromNotation("f0"), PieceFactory.create(PieceType.KING, Color.WHITE));
        board.setPiece(Position.fromNotation("i0"), PieceFactory.create(PieceType.ROOK, Color.WHITE));
        board.setPiece(Position.fromNotation("f9"), PieceFactory.create(PieceType.KING, Color.BLACK));
        board.setPiece(Position.fromNotation("a8"), PieceFactory.create(PieceType.PAWN, Color.WHITE));
        OmegaChessGame original = new OmegaChessGame(GameState.fromBoard(board, Color.WHITE, CastlingRights.ALL));

        original.makeMove("f0h0");
        original.makeMove("f9e9");
        original.makeMove("a8a9W");

        Path file = tempDir.resolve("special.json");
        JsonGameStorage.save(original, file);
        OmegaChessGame loaded = JsonGameStorage.load(file);

        assertEquals(original.getState().getMoveHistory(), loaded.getState().getMoveHistory());
        assertEquals(original.getState().toPositionKey(), loaded.getState().toPositionKey());
    }

    @Test
    void corruptedJsonThrowsIllegalArgumentException() {
        assertThrows(IllegalArgumentException.class, () -> JsonGameStorage.fromJson(""));
        assertThrows(IllegalArgumentException.class, () -> JsonGameStorage.fromJson("{not valid json"));
        assertThrows(IllegalArgumentException.class, () -> JsonGameStorage.fromJson("{\"currentTurn\":\"WHITE\"}"));
        assertThrows(IllegalArgumentException.class, () -> JsonGameStorage.fromJson(
                "{\"pieces\":{},\"currentTurn\":\"WHITE\",\"status\":\"IN_PROGRESS\",\"halfMoveClock\":-1,\"fullMoveNumber\":1}"
        ));
    }

    @Test
    void moveLogSaveAndReplayProducesIdenticalPosition() throws IOException {
        OmegaChessGame original = new OmegaChessGame();
        original.makeMove("e1e4");
        original.makeMove("e8e5");
        original.makeMove("w1a2");
        original.makeMove("w4a7");
        original.makeMove("a0c2");
        original.makeMove("c9b7");

        Path logFile = tempDir.resolve("match.log");
        GameNotationIO.saveMoveLog(original, logFile);
        OmegaChessGame replayed = GameNotationIO.replayFromFile(logFile);

        assertEquals(original.getState().toPositionKey(), replayed.getState().toPositionKey());
        assertEquals(original.getState().getMoveHistory(), replayed.getState().getMoveHistory());
        assertEquals(original.getState().getCastlingRights(), replayed.getState().getCastlingRights());
        assertEquals(original.getState().getHalfMoveClock(), replayed.getState().getHalfMoveClock());
        assertEquals(original.getState().getFullMoveNumber(), replayed.getState().getFullMoveNumber());
        assertEquals(original.getStatus(), replayed.getStatus());
    }

    @Test
    void replayRejectsIllegalMoveSequence() {
        assertThrows(IllegalMoveException.class,
                () -> GameNotationIO.replayMoves(List.of("e1e4", "e8e4")));
    }

    @Test
    void boardRendererDisplaysAll104SquaresIncludingWizardCorners() {
        String rendered = BoardRenderer.render(Board.createInitialBoard());

        assertTrue(rendered.contains("w1 [W]"));
        assertTrue(rendered.contains("[W] w2"));
        assertTrue(rendered.contains("w4 [w]"));
        assertTrue(rendered.contains("[w] w3"));
        assertTrue(rendered.contains("a  b  c  d  e  f  g  h  i  j"));
        assertTrue(rendered.contains("C  R  N  B  Q  K  B  N  R  C"));
        assertTrue(rendered.contains("c  r  n  b  q  k  b  n  r  c"));
    }
}
