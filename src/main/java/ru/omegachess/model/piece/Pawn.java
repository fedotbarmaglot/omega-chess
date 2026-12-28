package ru.omegachess.model.piece;

import ru.omegachess.model.Board;
import ru.omegachess.model.Color;
import ru.omegachess.model.Move;
import ru.omegachess.model.PieceType;
import ru.omegachess.model.Position;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Пешка Омега-шахмат.
 * <p>
 * Особенности правил:
 * </p>
 * <ul>
 *     <li>С начальной горизонтали ({@code 1} у белых, {@code 8} у чёрных) может пойти на 1, 2 или 3 клетки вперёд.</li>
 *     <li>Взятие на проходе возможно на любую из пропущенных клеток после хода пешки на 2 или 3 клетки.</li>
 *     <li>При достижении последней горизонтали ({@code 9} у белых, {@code 0} у чёрных) превращается в ферзя,
 *         чемпиона, волшебника, ладью, слона или коня.</li>
 * </ul>
 */
public final class Pawn extends Piece {

    private static final int[] CAPTURE_FILE_OFFSETS = {-1, 1};

    /**
     * Создаёт пешку заданного цвета.
     *
     * @param color цвет стороны
     */
    public Pawn(Color color) {
        super(color, PieceType.PAWN);
    }

    @Override
    public List<Move> generatePseudoLegalMoves(Board board, Position from, List<Position> enPassantTargets) {
        List<Move> moves = new ArrayList<>();
        int direction = getColor().pawnDirection();
        int maxSteps = from.row() == getColor().pawnStartRow() ? 3 : 1;

        for (int step = 1; step <= maxSteps; step++) {
            Optional<Position> targetOpt = from.offset(0, direction * step);
            if (targetOpt.isEmpty()) {
                break;
            }
            Position target = targetOpt.get();
            if (!board.isEmpty(target)) {
                break;
            }
            addMoveWithPromotion(moves, from, target, false);
        }

        for (int dCol : CAPTURE_FILE_OFFSETS) {
            Optional<Position> targetOpt = from.offset(dCol, direction);
            if (targetOpt.isEmpty()) {
                continue;
            }
            Position target = targetOpt.get();
            // Пешка не может входить в угловые клетки волшебников.
            if (target.isWizardCorner()) {
                continue;
            }
            Optional<Piece> occupant = board.getPiece(target);
            if (occupant.isPresent() && occupant.get().getColor() != getColor()) {
                addMoveWithPromotion(moves, from, target, false);
            } else if (occupant.isEmpty() && enPassantTargets.contains(target)) {
                moves.add(Move.enPassant(from, target));
            }
        }

        return moves;
    }

    private void addMoveWithPromotion(List<Move> moves, Position from, Position to, boolean enPassant) {
        if (to.row() == getColor().promotionRow()) {
            for (PieceType promo : PieceType.promotableTypes()) {
                moves.add(new Move(from, to, promo, false, enPassant));
            }
        } else {
            moves.add(new Move(from, to, null, false, enPassant));
        }
    }
}
