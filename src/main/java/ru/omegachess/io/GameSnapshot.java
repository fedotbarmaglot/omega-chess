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

        /**
         * Возвращает исходную клетку хода.
         *
         * @return обозначение исходной клетки
         */
        public String getFrom() {
            return from;
        }

        /**
         * Задаёт исходную клетку хода.
         *
         * @param from обозначение исходной клетки
         */
        public void setFrom(String from) {
            this.from = from;
        }

        /**
         * Возвращает целевую клетку хода.
         *
         * @return обозначение целевой клетки
         */
        public String getTo() {
            return to;
        }

        /**
         * Задаёт целевую клетку хода.
         *
         * @param to обозначение целевой клетки
         */
        public void setTo(String to) {
            this.to = to;
        }

        /**
         * Возвращает имя типа превращения пешки.
         *
         * @return имя типа превращения или {@code null}
         */
        public String getPromotion() {
            return promotion;
        }

        /**
         * Задаёт имя типа превращения пешки.
         *
         * @param promotion имя типа превращения или {@code null}
         */
        public void setPromotion(String promotion) {
            this.promotion = promotion;
        }

        /**
         * Проверяет, является ли ход рокировкой.
         *
         * @return {@code true}, если ход — рокировка
         */
        public boolean isCastling() {
            return castling;
        }

        /**
         * Устанавливает признак рокировки.
         *
         * @param castling признак рокировки
         */
        public void setCastling(boolean castling) {
            this.castling = castling;
        }

        /**
         * Проверяет, является ли ход взятием на проходе.
         *
         * @return {@code true}, если ход — взятие на проходе
         */
        public boolean isEnPassant() {
            return enPassant;
        }

        /**
         * Устанавливает признак взятия на проходе.
         *
         * @param enPassant признак взятия на проходе
         */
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

    /**
     * Возвращает карту фигур на доске.
     *
     * @return карта {@code клетка -> символ фигуры}
     */
    public Map<String, String> getPieces() {
        return pieces;
    }

    /**
     * Задаёт карту фигур на доске.
     *
     * @param pieces карта фигур на доске
     */
    public void setPieces(Map<String, String> pieces) {
        this.pieces = pieces;
    }

    /**
     * Возвращает цвет стороны, делающей следующий ход.
     *
     * @return имя цвета активной стороны
     */
    public String getCurrentTurn() {
        return currentTurn;
    }

    /**
     * Задаёт цвет активной стороны.
     *
     * @param currentTurn имя цвета активной стороны
     */
    public void setCurrentTurn(String currentTurn) {
        this.currentTurn = currentTurn;
    }

    /**
     * Возвращает право белых на короткую рокировку.
     *
     * @return право белых на короткую рокировку
     */
    public boolean isWhiteKingside() {
        return whiteKingside;
    }

    /**
     * Задаёт право белых на короткую рокировку.
     *
     * @param whiteKingside право белых на короткую рокировку
     */
    public void setWhiteKingside(boolean whiteKingside) {
        this.whiteKingside = whiteKingside;
    }

    /**
     * Возвращает право белых на длинную рокировку.
     *
     * @return право белых на длинную рокировку
     */
    public boolean isWhiteQueenside() {
        return whiteQueenside;
    }

    /**
     * Задаёт право белых на длинную рокировку.
     *
     * @param whiteQueenside право белых на длинную рокировку
     */
    public void setWhiteQueenside(boolean whiteQueenside) {
        this.whiteQueenside = whiteQueenside;
    }

    /**
     * Возвращает право чёрных на короткую рокировку.
     *
     * @return право чёрных на короткую рокировку
     */
    public boolean isBlackKingside() {
        return blackKingside;
    }

    /**
     * Задаёт право чёрных на короткую рокировку.
     *
     * @param blackKingside право чёрных на короткую рокировку
     */
    public void setBlackKingside(boolean blackKingside) {
        this.blackKingside = blackKingside;
    }

    /**
     * Возвращает право чёрных на длинную рокировку.
     *
     * @return право чёрных на длинную рокировку
     */
    public boolean isBlackQueenside() {
        return blackQueenside;
    }

    /**
     * Задаёт право чёрных на длинную рокировку.
     *
     * @param blackQueenside право чёрных на длинную рокировку
     */
    public void setBlackQueenside(boolean blackQueenside) {
        this.blackQueenside = blackQueenside;
    }

    /**
     * Возвращает список клеток, доступных для взятия на проходе.
     *
     * @return список клеток взятия на проходе
     */
    public List<String> getEnPassantTargets() {
        return enPassantTargets;
    }

    /**
     * Задаёт список клеток для взятия на проходе.
     *
     * @param enPassantTargets список клеток взятия на проходе
     */
    public void setEnPassantTargets(List<String> enPassantTargets) {
        this.enPassantTargets = enPassantTargets;
    }

    /**
     * Возвращает клетку пешки, доступной для взятия на проходе.
     *
     * @return клетка пешки для взятия на проходе или {@code null}
     */
    public String getEnPassantPawnPosition() {
        return enPassantPawnPosition;
    }

    /**
     * Задаёт клетку пешки для взятия на проходе.
     *
     * @param enPassantPawnPosition клетка пешки для взятия на проходе
     */
    public void setEnPassantPawnPosition(String enPassantPawnPosition) {
        this.enPassantPawnPosition = enPassantPawnPosition;
    }

    /**
     * Возвращает счётчик полуходов без взятия и хода пешкой.
     *
     * @return счётчик полуходов без взятия и хода пешкой
     */
    public int getHalfMoveClock() {
        return halfMoveClock;
    }

    /**
     * Задаёт счётчик полуходов.
     *
     * @param halfMoveClock счётчик полуходов
     */
    public void setHalfMoveClock(int halfMoveClock) {
        this.halfMoveClock = halfMoveClock;
    }

    /**
     * Возвращает номер текущего полного хода.
     *
     * @return номер полного хода
     */
    public int getFullMoveNumber() {
        return fullMoveNumber;
    }

    /**
     * Задаёт номер текущего полного хода.
     *
     * @param fullMoveNumber номер полного хода
     */
    public void setFullMoveNumber(int fullMoveNumber) {
        this.fullMoveNumber = fullMoveNumber;
    }

    /**
     * Возвращает строковое имя статуса партии.
     *
     * @return имя статуса партии
     */
    public String getStatus() {
        return status;
    }

    /**
     * Задаёт строковое имя статуса партии.
     *
     * @param status имя статуса партии
     */
    public void setStatus(String status) {
        this.status = status;
    }

    /**
     * Возвращает карту количества повторений ключей позиций.
     *
     * @return карта количества повторений ключей позиций
     */
    public Map<String, Integer> getPositionCounts() {
        return positionCounts;
    }

    /**
     * Задаёт карту количества повторений позиций.
     *
     * @param positionCounts карта количества повторений позиций
     */
    public void setPositionCounts(Map<String, Integer> positionCounts) {
        this.positionCounts = positionCounts;
    }

    /**
     * Возвращает список записей выполненных ходов.
     *
     * @return список записей выполненных ходов
     */
    public List<MoveEntry> getMoveHistory() {
        return moveHistory;
    }

    /**
     * Задаёт список записей выполненных ходов.
     *
     * @param moveHistory список записей выполненных ходов
     */
    public void setMoveHistory(List<MoveEntry> moveHistory) {
        this.moveHistory = moveHistory;
    }
}
