package ru.omegachess.player;

import ru.omegachess.model.Move;
import ru.omegachess.model.OmegaChessGame;

import java.util.List;
import java.util.Random;

/**
 * Воспроизводимый случайный бот, использующий один экземпляр {@link Random} с заданным зерном (seed).
 */
public class RandomBot implements MoveStrategy {

    private final long seed;
    private final Random random;

    /**
     * Создаёт случайного бота с фиксированным зерном генератора.
     *
     * @param seed зерно генератора случайных чисел
     */
    public RandomBot(long seed) {
        this.seed = seed;
        this.random = new Random(seed);
    }

    /**
     * Возвращает зерно генератора случайных чисел.
     *
     * @return значение зерна
     */
    public long getSeed() {
        return seed;
    }

    @Override
    public Move chooseMove(OmegaChessGame game) {
        List<Move> legalMoves = game.getLegalMoves();
        if (legalMoves.isEmpty()) {
            throw new IllegalStateException("Нет доступных ходов для выбора");
        }
        return legalMoves.get(random.nextInt(legalMoves.size()));
    }

    @Override
    public String getName() {
        return "RandomBot (seed=" + seed + ")";
    }
}
