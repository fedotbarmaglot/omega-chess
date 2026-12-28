package ru.omegachess.model;

import org.junit.jupiter.api.Test;
import ru.omegachess.model.piece.PieceFactory;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class GameRulesAndEdgeCasesTest {

    @Test
    void initialPositionHas40LegalMovesForWhite() {
        OmegaChessGame game = new OmegaChessGame();
        assertEquals(40, game.getLegalMoves().size());
    }

    @Test
    void enPassantWorksOnBothSkippedSquaresAfterThreeSquarePush() {
        // Проверка взятия на первую пропущенную клетку (e2)
        Board board1 = new Board();
        board1.setPiece(Position.fromNotation("f0"), PieceFactory.create(PieceType.KING, Color.WHITE));
        board1.setPiece(Position.fromNotation("f9"), PieceFactory.create(PieceType.KING, Color.BLACK));
        board1.setPiece(Position.fromNotation("e1"), PieceFactory.create(PieceType.PAWN, Color.WHITE));
        board1.setPiece(Position.fromNotation("d3"), PieceFactory.create(PieceType.PAWN, Color.BLACK));
        OmegaChessGame game1 = new OmegaChessGame(GameState.fromBoard(board1, Color.WHITE, CastlingRights.NONE));

        game1.makeMove("e1e4");
        List<GameEvent> ep1 = game1.makeMove("d3e2");
        assertTrue(ep1.stream().anyMatch(e -> e instanceof GameEvent.MoveExecuted me && me.move().enPassant()));
        assertTrue(game1.getBoard().isEmpty(Position.fromNotation("e4")));
        assertEquals(PieceType.PAWN, game1.getBoard().getPiece(Position.fromNotation("e2")).orElseThrow().getType());

        // Проверка взятия на вторую пропущенную клетку (e3)
        Board board2 = new Board();
        board2.setPiece(Position.fromNotation("f0"), PieceFactory.create(PieceType.KING, Color.WHITE));
        board2.setPiece(Position.fromNotation("f9"), PieceFactory.create(PieceType.KING, Color.BLACK));
        board2.setPiece(Position.fromNotation("e1"), PieceFactory.create(PieceType.PAWN, Color.WHITE));
        board2.setPiece(Position.fromNotation("d4"), PieceFactory.create(PieceType.PAWN, Color.BLACK));
        OmegaChessGame game2 = new OmegaChessGame(GameState.fromBoard(board2, Color.WHITE, CastlingRights.NONE));

        game2.makeMove("e1e4");
        game2.makeMove("d4e3");
        assertTrue(game2.getBoard().isEmpty(Position.fromNotation("e4")));
        assertEquals(PieceType.PAWN, game2.getBoard().getPiece(Position.fromNotation("e3")).orElseThrow().getType());
    }

    @Test
    void enPassantExpiresAfterOneTurn() {
        Board board = new Board();
        board.setPiece(Position.fromNotation("f0"), PieceFactory.create(PieceType.KING, Color.WHITE));
        board.setPiece(Position.fromNotation("f9"), PieceFactory.create(PieceType.KING, Color.BLACK));
        board.setPiece(Position.fromNotation("e1"), PieceFactory.create(PieceType.PAWN, Color.WHITE));
        board.setPiece(Position.fromNotation("d3"), PieceFactory.create(PieceType.PAWN, Color.BLACK));
        OmegaChessGame game = new OmegaChessGame(GameState.fromBoard(board, Color.WHITE, CastlingRights.NONE));

        game.makeMove("e1e4");
        game.makeMove("f9e9");
        game.makeMove("f0e0");
        assertThrows(IllegalMoveException.class, () -> game.makeMove("d3e2"));
    }

    @Test
    void castlingMovesKingAndRookOnBothFlanks() {
        Board kingsideBoard = new Board();
        kingsideBoard.setPiece(Position.fromNotation("f0"), PieceFactory.create(PieceType.KING, Color.WHITE));
        kingsideBoard.setPiece(Position.fromNotation("i0"), PieceFactory.create(PieceType.ROOK, Color.WHITE));
        kingsideBoard.setPiece(Position.fromNotation("b0"), PieceFactory.create(PieceType.ROOK, Color.WHITE));
        kingsideBoard.setPiece(Position.fromNotation("f9"), PieceFactory.create(PieceType.KING, Color.BLACK));
        OmegaChessGame ksGame = new OmegaChessGame(GameState.fromBoard(kingsideBoard, Color.WHITE, CastlingRights.ALL));

        ksGame.makeMove("f0h0");
        assertEquals(PieceType.KING, ksGame.getBoard().getPiece(Position.fromNotation("h0")).orElseThrow().getType());
        assertEquals(PieceType.ROOK, ksGame.getBoard().getPiece(Position.fromNotation("g0")).orElseThrow().getType());
        assertFalse(ksGame.getState().getCastlingRights().whiteKingside());
        assertFalse(ksGame.getState().getCastlingRights().whiteQueenside());

        OmegaChessGame qsGame = new OmegaChessGame(GameState.fromBoard(kingsideBoard, Color.WHITE, CastlingRights.ALL));
        qsGame.makeMove("f0d0");
        assertEquals(PieceType.KING, qsGame.getBoard().getPiece(Position.fromNotation("d0")).orElseThrow().getType());
        assertEquals(PieceType.ROOK, qsGame.getBoard().getPiece(Position.fromNotation("e0")).orElseThrow().getType());
    }

    @Test
    void castlingDisallowedThroughAttackedSquareOrWhenInCheck() {
        Board board = new Board();
        board.setPiece(Position.fromNotation("f0"), PieceFactory.create(PieceType.KING, Color.WHITE));
        board.setPiece(Position.fromNotation("i0"), PieceFactory.create(PieceType.ROOK, Color.WHITE));
        board.setPiece(Position.fromNotation("f9"), PieceFactory.create(PieceType.KING, Color.BLACK));
        board.setPiece(Position.fromNotation("g5"), PieceFactory.create(PieceType.ROOK, Color.BLACK));

        OmegaChessGame game = new OmegaChessGame(GameState.fromBoard(board, Color.WHITE, CastlingRights.ALL));
        assertThrows(IllegalMoveException.class, () -> game.makeMove("f0h0"));

        board.removePiece(Position.fromNotation("g5"));
        board.setPiece(Position.fromNotation("f5"), PieceFactory.create(PieceType.ROOK, Color.BLACK));
        OmegaChessGame checkedGame = new OmegaChessGame(GameState.fromBoard(board, Color.WHITE, CastlingRights.ALL));
        assertThrows(IllegalMoveException.class, () -> checkedGame.makeMove("f0h0"));
    }

    @Test
    void illegalMovesThrowExceptionAndDoNotCorruptState() {
        OmegaChessGame game = new OmegaChessGame();
        String keyBefore = game.getState().toPositionKey();

        assertThrows(IllegalMoveException.class, () -> game.makeMove("e8e6")); // чужая фигура
        assertThrows(IllegalMoveException.class, () -> game.makeMove("e1e5")); // 4 клетки вперёд
        assertThrows(IllegalMoveException.class, () -> game.makeMove("a0b0")); // занято своей ладьёй
        assertEquals(keyBefore, game.getState().toPositionKey());
    }

    @Test
    void detectsCheckmateAndStalemateCorrectly() {
        // Мат белых чёрному королю на a9 (с угловой клеткой w4, перекрытой слоном/ферзём)
        Board mateBoard = new Board();
        mateBoard.setPiece(Position.fromNotation("a9"), PieceFactory.create(PieceType.KING, Color.BLACK));
        mateBoard.setPiece(Position.fromNotation("c7"), PieceFactory.create(PieceType.KING, Color.WHITE));
        mateBoard.setPiece(Position.fromNotation("b7"), PieceFactory.create(PieceType.QUEEN, Color.WHITE));
        OmegaChessGame mateGame = new OmegaChessGame(GameState.fromBoard(mateBoard, Color.WHITE, CastlingRights.NONE));

        List<GameEvent> events = mateGame.makeMove("b7b8");
        assertEquals(GameStatus.WHITE_WINS, mateGame.getStatus());
        assertTrue(events.stream().anyMatch(e -> e instanceof GameEvent.GameFinished gf && gf.status() == GameStatus.WHITE_WINS));
        assertThrows(IllegalMoveException.class, () -> mateGame.makeMove("a9a8"));

        // Пат: чёрный король на j9, w3 контролирует белый волшебник на j7 (прыжок верблюда +1,+3)
        Board staleBoard = new Board();
        staleBoard.setPiece(Position.fromNotation("j9"), PieceFactory.create(PieceType.KING, Color.BLACK));
        staleBoard.setPiece(Position.fromNotation("h7"), PieceFactory.create(PieceType.KING, Color.WHITE));
        staleBoard.setPiece(Position.fromNotation("j7"), PieceFactory.create(PieceType.WIZARD, Color.WHITE));
        staleBoard.setPiece(Position.fromNotation("i6"), PieceFactory.create(PieceType.QUEEN, Color.WHITE));
        OmegaChessGame staleGame = new OmegaChessGame(GameState.fromBoard(staleBoard, Color.WHITE, CastlingRights.NONE));

        staleGame.makeMove("i6i7");
        assertEquals(GameStatus.DRAW_STALEMATE, staleGame.getStatus());
    }

    @Test
    void detectsFiftyMoveRepetitionAndOmegaInsufficientMaterialRules() {
        // 50 ходов
        Board simple = new Board();
        simple.setPiece(Position.fromNotation("e4"), PieceFactory.create(PieceType.KING, Color.WHITE));
        simple.setPiece(Position.fromNotation("e8"), PieceFactory.create(PieceType.KING, Color.BLACK));
        simple.setPiece(Position.fromNotation("a0"), PieceFactory.create(PieceType.ROOK, Color.WHITE));
        GameState state = GameState.fromBoard(simple, Color.WHITE, CastlingRights.NONE);
        state.setHalfMoveClock(99);
        OmegaChessGame fiftyGame = new OmegaChessGame(state);
        fiftyGame.makeMove("a0a1");
        assertEquals(GameStatus.DRAW_FIFTY_MOVE, fiftyGame.getStatus());

        // Троекратное повторение
        OmegaChessGame repGame = new OmegaChessGame(GameState.fromBoard(simple, Color.WHITE, CastlingRights.NONE));
        for (int i = 0; i < 2; i++) {
            repGame.makeMove("e4d4");
            repGame.makeMove("e8d8");
            repGame.makeMove("d4e4");
            repGame.makeMove("d8e8");
        }
        assertEquals(GameStatus.DRAW_REPETITION, repGame.getStatus());

        // K+W vs K -> ничья, K+2N vs K -> НЕ ничья в Омега-шахматах
        Board kwBoard = new Board();
        kwBoard.setPiece(Position.fromNotation("e4"), PieceFactory.create(PieceType.KING, Color.WHITE));
        kwBoard.setPiece(Position.fromNotation("e8"), PieceFactory.create(PieceType.KING, Color.BLACK));
        kwBoard.setPiece(Position.fromNotation("d4"), PieceFactory.create(PieceType.WIZARD, Color.WHITE));
        assertTrue(new OmegaChessGame(GameState.fromBoard(kwBoard, Color.WHITE, CastlingRights.NONE)).isInsufficientMaterial());

        Board k2nBoard = new Board();
        k2nBoard.setPiece(Position.fromNotation("e4"), PieceFactory.create(PieceType.KING, Color.WHITE));
        k2nBoard.setPiece(Position.fromNotation("e8"), PieceFactory.create(PieceType.KING, Color.BLACK));
        k2nBoard.setPiece(Position.fromNotation("d4"), PieceFactory.create(PieceType.KNIGHT, Color.WHITE));
        k2nBoard.setPiece(Position.fromNotation("f4"), PieceFactory.create(PieceType.KNIGHT, Color.WHITE));
        assertFalse(new OmegaChessGame(GameState.fromBoard(k2nBoard, Color.WHITE, CastlingRights.NONE)).isInsufficientMaterial());
    }
}
