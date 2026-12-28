package ru.omegachess.player;

import org.junit.jupiter.api.Test;
import ru.omegachess.io.MatchStatistics;
import ru.omegachess.model.Board;
import ru.omegachess.model.CastlingRights;
import ru.omegachess.model.Color;
import ru.omegachess.model.GameState;
import ru.omegachess.model.GameStatus;
import ru.omegachess.model.Move;
import ru.omegachess.model.OmegaChessGame;
import ru.omegachess.model.PieceType;
import ru.omegachess.model.Position;
import ru.omegachess.model.piece.PieceFactory;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class BotAndDeterminismTest {

    @Test
    void randomBotsWithSameSeedProduceIdenticalGame() {
        OmegaChessGame first = playRandomMatch(12345L, 67890L, 40);
        OmegaChessGame second = playRandomMatch(12345L, 67890L, 40);

        assertEquals(first.getState().getMoveHistory(), second.getState().getMoveHistory());
        assertEquals(first.getState().toPositionKey(), second.getState().toPositionKey());
        assertEquals(first.getStatus(), second.getStatus());
    }

    @Test
    void fullSimulatedGameProducesZeroConsoleOutput() {
        PrintStream originalOut = System.out;
        PrintStream originalErr = System.err;
        ByteArrayOutputStream capturedOut = new ByteArrayOutputStream();
        ByteArrayOutputStream capturedErr = new ByteArrayOutputStream();

        try {
            System.setOut(new PrintStream(capturedOut, true, StandardCharsets.UTF_8));
            System.setErr(new PrintStream(capturedErr, true, StandardCharsets.UTF_8));
            MatchStatistics.playSingleGame(99L, 50, new RandomBot(99L), new RandomBot(100L));
        } finally {
            System.setOut(originalOut);
            System.setErr(originalErr);
        }

        assertEquals("", capturedOut.toString(StandardCharsets.UTF_8));
        assertEquals("", capturedErr.toString(StandardCharsets.UTF_8));
    }

    @Test
    void minimaxBotFindsMateInOne() {
        Board board = new Board();
        board.setPiece(Position.fromNotation("a9"), PieceFactory.create(PieceType.KING, Color.BLACK));
        board.setPiece(Position.fromNotation("c7"), PieceFactory.create(PieceType.KING, Color.WHITE));
        board.setPiece(Position.fromNotation("b7"), PieceFactory.create(PieceType.QUEEN, Color.WHITE));
        OmegaChessGame game = new OmegaChessGame(GameState.fromBoard(board, Color.WHITE, CastlingRights.NONE));

        Move chosen = new MinimaxBot(1, 7L).chooseMove(game);
        assertEquals("b7b8", chosen.toNotation());

        game.makeMove(chosen);
        assertEquals(GameStatus.WHITE_WINS, game.getStatus());
    }

    @Test
    void minimaxBotCapturesHangingQueen() {
        Board board = new Board();
        board.setPiece(Position.fromNotation("f0"), PieceFactory.create(PieceType.KING, Color.WHITE));
        board.setPiece(Position.fromNotation("f9"), PieceFactory.create(PieceType.KING, Color.BLACK));
        board.setPiece(Position.fromNotation("e4"), PieceFactory.create(PieceType.ROOK, Color.WHITE));
        board.setPiece(Position.fromNotation("e7"), PieceFactory.create(PieceType.QUEEN, Color.BLACK));
        OmegaChessGame game = new OmegaChessGame(GameState.fromBoard(board, Color.WHITE, CastlingRights.NONE));

        Move chosen = new MinimaxBot(2, 11L).chooseMove(game);
        assertEquals("e4e7", chosen.toNotation());
    }

    @Test
    void parallelMinimaxMatchesSequentialOnOpeningPosition() {
        OmegaChessGame game = new OmegaChessGame();
        Move seq = new MinimaxBot(2, 77L).chooseMove(game);
        Move par = new ParallelMinimaxBot(2, 77L, 4).chooseMove(game);

        assertEquals(seq, par);
    }

    @Test
    void parallelMinimaxMatchesSequentialForBlackOnTacticalPosition() {
        OmegaChessGame game = new OmegaChessGame();
        game.makeMove("e1e4");
        game.makeMove("e8e5");
        game.makeMove("w1a2");

        MatchStatistics.BenchmarkResult result = MatchStatistics.benchmarkParallelSearch(game, 2, 314L, 4);
        assertTrue(result.movesIdentical());
        assertEquals(result.sequentialMove(), result.parallelMove());
    }

    @Test
    void minimaxBotDoesNotTriggerCallerListenersOrCorruptUndoStack() {
        OmegaChessGame game = new OmegaChessGame();
        game.makeMove("e1e4");
        String keyBefore = game.getState().toPositionKey();

        AtomicInteger listenerCalls = new AtomicInteger();
        game.addListener(event -> listenerCalls.incrementAndGet());

        new MinimaxBot(2, 5L).chooseMove(game);

        assertEquals(0, listenerCalls.get());
        assertEquals(keyBefore, game.getState().toPositionKey());
        assertTrue(game.canUndo());
    }

    @Test
    void matchStatisticsAggregatesTournamentWithStreamApi() {
        List<MatchStatistics.MatchResult> results = MatchStatistics.runTournament(
                6, 42L, 20, RandomBot::new, RandomBot::new
        );
        MatchStatistics.TournamentSummary summary = MatchStatistics.summarize(results);

        assertEquals(6, summary.totalGames());
        long counted = summary.statusCounts().values().stream().mapToLong(Long::longValue).sum();
        assertEquals(6L, counted);
        assertTrue(summary.minPlies() <= summary.averagePlies());
        assertTrue(summary.averagePlies() <= summary.maxPlies());
    }

    private OmegaChessGame playRandomMatch(long whiteSeed, long blackSeed, int maxPlies) {
        OmegaChessGame game = new OmegaChessGame();
        MoveStrategy white = new RandomBot(whiteSeed);
        MoveStrategy black = new RandomBot(blackSeed);
        for (int i = 0; i < maxPlies && !game.getStatus().isFinished(); i++) {
            MoveStrategy active = game.getCurrentTurn() == Color.WHITE ? white : black;
            game.makeMove(active.chooseMove(game));
        }
        return game;
    }
}
