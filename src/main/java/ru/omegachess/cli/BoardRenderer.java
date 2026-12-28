package ru.omegachess.cli;

import ru.omegachess.model.Board;
import ru.omegachess.model.GameEvent;
import ru.omegachess.model.Position;
import ru.omegachess.model.piece.Piece;

/**
 * Текстовая отрисовка доски Омега-шахмат (10×10 и четыре угловые клетки {@code w1..w4})
 * и форматирование доменных событий в человекочитаемый вид.
 */
public final class BoardRenderer {

    private BoardRenderer() {
    }

    /**
     * Формирует текстовое представление доски со всеми 104 клетками.
     *
     * @param board доска для отрисовки
     * @return многострочная строка с изображением доски
     */
    public static String render(Board board) {
        StringBuilder sb = new StringBuilder();
        sb.append(String.format("w4 [%c]                             [%c] w3%n",
                symbolAt(board, Position.W4), symbolAt(board, Position.W3)));
        sb.append("       a  b  c  d  e  f  g  h  i  j\n");
        sb.append("     +------------------------------+\n");

        for (int row = 10; row >= 1; row--) {
            int rankLabel = row - 1;
            sb.append(String.format("  %d  |", rankLabel));
            for (int col = 1; col <= 10; col++) {
                sb.append(' ').append(symbolAt(board, Position.of(col, row))).append(' ');
            }
            sb.append(String.format("|  %d%n", rankLabel));
        }

        sb.append("     +------------------------------+\n");
        sb.append("       a  b  c  d  e  f  g  h  i  j\n");
        sb.append(String.format("w1 [%c]                             [%c] w2%n",
                symbolAt(board, Position.W1), symbolAt(board, Position.W2)));
        return sb.toString();
    }

    /**
     * Форматирует доменное событие в строку журнала для вывода в консоль.
     *
     * @param event событие партии
     * @return описание события на русском языке
     */
    public static String formatEvent(GameEvent event) {
        return switch (event) {
            case GameEvent.MoveExecuted e -> {
                String capturePart = e.capturedPiece() == null
                        ? ""
                        : " (взята фигура: " + e.capturedPiece().russianName() + ")";
                String specialPart = e.move().castling()
                        ? " [рокировка]"
                        : e.move().enPassant() ? " [взятие на проходе]" : "";
                String promoPart = e.move().promotion() == null
                        ? ""
                        : " -> " + e.move().promotion().russianName();
                yield e.actor().displayName() + ": " + e.movedPiece().russianName()
                        + " " + e.move().toNotation() + promoPart + capturePart + specialPart;
            }
            case GameEvent.CheckDeclared e -> "ШАХ королю стороны: " + e.checkedColor().displayName() + "!";
            case GameEvent.GameFinished e -> "Партия завершена: " + e.status().description();
            case GameEvent.MoveUndone e -> "Отменён ход: " + e.move().toNotation();
            case GameEvent.MoveRedone e -> "Повторён ход: " + e.move().toNotation();
        };
    }

    private static char symbolAt(Board board, Position pos) {
        return board.getPiece(pos).map(Piece::toSymbol).orElse('.');
    }
}
