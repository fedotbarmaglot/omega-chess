package ru.omegachess.io;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

/**
 * Простой объект переноса данных (DTO) для сериализации и загрузки полного состояния партии в JSON.
 */
public class GameSnapshot {

    /**
     * Запись одного выполненного хода с сохранением специальных признаков.
     */
    public static class MoveEntry {
        private String from;
        private String to;
        private String promotion;
        private boolean castling;
        private boolean enPassant;

        /** Создаёт пустую запись хода для Gson. */
        public MoveEntry() {
        }

        /**
         * Создаёт запись хода с заданными полями.
         *
         * @param from      исходная клетка
         * @param to        целевая клетка
         * @param promotion имя типа превращения или {@code null}
         * @param castling  признак рокировки
         * @param enPassant признак взятия на проходе
         */
        public MoveEntry(String from, String to, String promotion, boolean castling, boolean enPassant) {
            this.from = from;
            this.to = to;
            this.promotion = promotion;
            this.castling = castling;
            this.enPassant = enPassant;
        }

        /** @return обозначение исходной клетки */
        public String getFrom() {
            return from;
        }

        /** @param from обозначение исходной клетки */
        public void setFrom(String from) {
            this.from = from;
        }

        /** @return обозначение целевой клетки */
        public String getTo() {
            return to;
        }

        /** @param to обозначение целевой клетки */
        public void setTo(String to) {
            this.to = to;
        }

        /** @return имя типа превращения или {@code null} */
        public String getPromotion() {
            return promotion;
        }

        /** @param promotion имя типа превращения или {@code null} */
        public void setPromotion(String promotion) {
            this.promotion = promotion;
        }

        /** @return {@code true}, если ход — рокировка */
        public boolean isCastling() {
            return castling;
        }

        /** @param castling признак рокировки */
        public void setCastling(boolean castling) {
            this.castling = castling;
        }

        /** @return {@code true}, если ход — взятие на проходе */
        public boolean isEnPassant() {
            return enPassant;
        }

        /** @param enPassant признак взятия на проходе */
        public void setEnPassant(boolean enPassant) {
            this.enPassant = enPassant;
        }
    }

    private Map<String, String> pieces = new TreeMap<>();
    private String currentTurn;
    private boolean whiteKingside;
    private boolean whiteQueenside;
    private boolean blackKingside;
    private boolean blackQueenside;
    private List<String> enPassantTargets = new ArrayList<>();
    private String enPassantPawnPosition;
    private int halfMoveClock;
    private int fullMoveNumber;
    private String status;
    private Map<String, Integer> positionCounts = new HashMap<>();
    private List<MoveEntry> moveHistory = new ArrayList<>();

    /** Создаёт пустой снимок состояния для десериализации. */
    public GameSnapshot() {
    }

    /** @return карта {@code клетка -> символ фигуры} */
    public Map<String, String> getPieces() {
        return pieces;
    }

    /** @param pieces карта фигур на доске */
    public void setPieces(Map<String, String> pieces) {
        this.pieces = pieces;
    }

    /** @return имя цвета активной стороны */
    public String getCurrentTurn() {
        return currentTurn;
    }

    /** @param currentTurn имя цвета активной стороны */
    public void setCurrentTurn(String currentTurn) {
        this.currentTurn = currentTurn;
    }

    /** @return право белых на короткую рокировку */
    public boolean isWhiteKingside() {
        return whiteKingside;
    }

    /** @param whiteKingside право белых на короткую рокировку */
    public void setWhiteKingside(boolean whiteKingside) {
        this.whiteKingside = whiteKingside;
    }

    /** @return право белых на длинную рокировку */
    public boolean isWhiteQueenside() {
        return whiteQueenside;
    }

    /** @param whiteQueenside право белых на длинную рокировку */
    public void setWhiteQueenside(boolean whiteQueenside) {
        this.whiteQueenside = whiteQueenside;
    }

    /** @return право чёрных на короткую рокировку */
    public boolean isBlackKingside() {
        return blackKingside;
    }

    /** @param blackKingside право чёрных на короткую рокировку */
    public void setBlackKingside(boolean blackKingside) {
        this.blackKingside = blackKingside;
    }

    /** @return право чёрных на длинную рокировку */
    public boolean isBlackQueenside() {
        return blackQueenside;
    }

    /** @param blackQueenside право чёрных на длинную рокировку */
    public void setBlackQueenside(boolean blackQueenside) {
        this.blackQueenside = blackQueenside;
    }

    /** @return список клеток взятия на проходе */
    public List<String> getEnPassantTargets() {
        return enPassantTargets;
    }

    /** @param enPassantTargets список клеток взятия на проходе */
    public void setEnPassantTargets(List<String> enPassantTargets) {
        this.enPassantTargets = enPassantTargets;
    }

    /** @return клетка пешки для взятия на проходе или {@code null} */
    public String getEnPassantPawnPosition() {
        return enPassantPawnPosition;
    }

    /** @param enPassantPawnPosition клетка пешки для взятия на проходе */
    public void setEnPassantPawnPosition(String enPassantPawnPosition) {
        this.enPassantPawnPosition = enPassantPawnPosition;
    }

    /** @return счётчик полуходов без взятия и хода пешкой */
    public int getHalfMoveClock() {
        return halfMoveClock;
    }

    /** @param halfMoveClock счётчик полуходов */
    public void setHalfMoveClock(int halfMoveClock) {
        this.halfMoveClock = halfMoveClock;
    }

    /** @return номер полного хода */
    public int getFullMoveNumber() {
        return fullMoveNumber;
    }

    /** @param fullMoveNumber номер полного хода */
    public void setFullMoveNumber(int fullMoveNumber) {
        this.fullMoveNumber = fullMoveNumber;
    }

    /** @return имя статуса партии */
    public String getStatus() {
        return status;
    }

    /** @param status имя статуса партии */
    public void setStatus(String status) {
        this.status = status;
    }

    /** @return карта количества повторений ключей позиций */
    public Map<String, Integer> getPositionCounts() {
        return positionCounts;
    }

    /** @param positionCounts карта количества повторений позиций */
    public void setPositionCounts(Map<String, Integer> positionCounts) {
        this.positionCounts = positionCounts;
    }

    /** @return список записей выполненных ходов */
    public List<MoveEntry> getMoveHistory() {
        return moveHistory;
    }

    /** @param moveHistory список записей выполненных ходов */
    public void setMoveHistory(List<MoveEntry> moveHistory) {
        this.moveHistory = moveHistory;
    }
}
