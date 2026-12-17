package ru.course.scenariomanager.model;

import java.util.List;

/**
 * Результат прогона сценария — итог однократного выполнения всех его шагов.
 *
 * <p>Результат неизменяем, поэтому реализован записью: после завершения
 * прогона его уже нельзя поменять.</p>
 *
 * @param scenarioId   идентификатор прогонаемого сценария
 * @param scenarioName название прогонаемого сценария
 * @param passedSteps  количество успешно пройденных шагов
 * @param failedSteps  список проваленных шагов
 */
public record RunResult(int scenarioId, String scenarioName,
                        int passedSteps, List<Step> failedSteps) {

    /**
     * Вычисляет общее количество шагов в прогоне.
     *
     * @return сумма пройденных и проваленных шагов
     */
    public int totalSteps() {
        return passedSteps + failedSteps.size();
    }

    /**
     * Проверяет, пройден ли сценарий целиком.
     *
     * @return true, если ни один шаг не провален
     */
    public boolean isSuccessful() {
        return failedSteps.isEmpty();
    }

    /**
     * Формирует итоговую строку для вывода пользователю.
     *
     * @return строка вида «Пройдено 2 из 3 шагов. Сценарий провален.»
     */
    public String summary() {
        String verdict = isSuccessful()
                ? "Сценарий успешно пройден."
                : "Сценарий провален.";
        return "Пройдено " + passedSteps + " из " + totalSteps()
                + " шагов. " + verdict;
    }
}

