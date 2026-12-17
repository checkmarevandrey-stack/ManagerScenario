package ru.course.scenariomanager.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import ru.course.scenariomanager.exception.ScenarioValidationException;
import ru.course.scenariomanager.model.RunResult;
import ru.course.scenariomanager.model.Scenario;
import ru.course.scenariomanager.model.Step;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Unit-тесты исполнителя прогонов {@link ScenarioRunner}.
 *
 * <p>Проверяющий {@code StepChecker} в тестах — лямбда-выражение,
 * возвращающее заранее заданный ответ. Это демонстрирует главный
 * приём тестируемого кода: зависимость от пользователя подменяется.</p>
 */
class ScenarioRunnerTest {

    private ScenarioRunner runner;

    /**
     * Перед каждым тестом создаётся новый исполнитель.
     */
    @BeforeEach
    void setUp() {
        runner = new ScenarioRunner();
    }

    /**
     * Собирает сценарий с тремя шагами для тестов прогона.
     *
     * @return готовый сценарий
     */
    private Scenario scenarioWithSteps() {
        Scenario scenario = new Scenario(1, "Авторизация", "Вход", "Регистрация");
        scenario.addStep(new Step("Открыть страницу", "Форма загрузилась", 5));
        scenario.addStep(new Step("Ввести логин", "Поле заполнено", 3));
        scenario.addStep(new Step("Нажать «Войти»", "Открылся профиль", 2));
        return scenario;
    }

    /**
     * Проверяет полностью успешный прогон.
     */
    @Test
    @DisplayName("Прогон с пройденными шагами завершается успехом")
    void run_allStepsPassed_isSuccessful() {
        RunResult result = runner.run(scenarioWithSteps(), step -> true);

        assertTrue(result.isSuccessful());
        assertEquals(3, result.passedSteps());
        assertEquals(0, result.failedSteps().size());
        assertEquals(3, result.totalSteps());
    }

    /**
     * Проверяет сбор проваленных шагов.
     */
    @Test
    @DisplayName("Проваленные шаги попадают в результат прогона")
    void run_failedSteps_collectedInResult() {
        RunResult result = runner.run(scenarioWithSteps(),
                step -> !"Ввести логин".equals(step.action()));

        assertFalse(result.isSuccessful());
        assertEquals(2, result.passedSteps());
        assertEquals(1, result.failedSteps().size());
        assertEquals("Ввести логин", result.failedSteps().get(0).action());
    }

    /**
     * Проверяет, что прогон сценария без шагов невозможен.
     */
    @Test
    @DisplayName("Прогон сценария без шагов вызывает ошибку валидации")
    void run_emptyScenario_throwsValidation() {
        Scenario empty = new Scenario(2, "Пустой", "Нет шагов", "Прочее");

        ScenarioValidationException exception = assertThrows(
                ScenarioValidationException.class,
                () -> runner.run(empty, step -> true));

        assertTrue(exception.getMessage().contains("не содержит шагов"));
    }

    /**
     * Проверяет текст итогового сообщения.
     */
    @Test
    @DisplayName("Итоговое сообщение содержит счёт пройденных шагов")
    void summary_containsCounts() {
        RunResult result = runner.run(scenarioWithSteps(), step -> false);

        assertEquals("Пройдено 0 из 3 шагов. Сценарий провален.", result.summary());
    }
}
