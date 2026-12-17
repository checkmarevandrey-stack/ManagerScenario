package ru.course.scenariomanager.service;

import ru.course.scenariomanager.model.Step;

/**
 * Функциональный интерфейс «проверяющий»: решает, пройден ли шаг сценария.
 *
 * <p>Благодаря интерфейсу исполнитель прогона {@code ScenarioRunner}
 * не зависит от способа проверки шага:</p>
 * <ul>
 *   <li>консольный интерфейс спрашивает пользователя в терминале;</li>
 *   <li>графический интерфейс показывает диалоговое окно;</li>
 *   <li>unit-тесты подставляют лямбда-выражения с готовым ответом.</li>
 * </ul>
 */
@FunctionalInterface
public interface StepChecker {

    /**
     * Проверяет один шаг сценария.
     *
     * @param step шаг, который выполняет пользователь
     * @return true, если шаг пройден успешно; false — если провален
     */
    boolean isPassed(Step step);
}
