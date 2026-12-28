package ru.omegachess.player;

import ru.omegachess.model.Move;
import ru.omegachess.model.OmegaChessGame;

/**
 * Стратегия выбора хода (паттерн «Стратегия»).
 */
public interface MoveStrategy {

    /**
     * Выбирает следующий легальный ход для текущей позиции партии.
     *
     * @param game текущая партия
     * @return выбранный легальный ход
     * @throws IllegalStateException если в позиции нет доступных ходов
     */
    Move chooseMove(OmegaChessGame game);

    /**
     * Возвращает отображаемое название стратегии.
     *
     * @return имя бота или стратегии
     */
    String getName();
}
