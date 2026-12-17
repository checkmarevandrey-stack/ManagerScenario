package ru.course.scenariomanager.model;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import ru.course.scenariomanager.exception.ScenarioValidationException;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

/**
 * Unit-тесты записи {@link Step}: проверка доступа к полям
 * и валидации в компактном конструкторе.
 */
class StepTest {

    /**
     * Проверяет, что методы записи возвращают значения из конструктора.
     */
    @Test
    @DisplayName("Создание шага: методы доступа возвращают значения конструктора")
    void createStep_returnsValues() {
        Step step = new Step("Открыть страницу", "Страница загрузилась", 5);

        assertEquals("Открыть страницу", step.action());
        assertEquals("Страница загрузилась", step.expectedResult());
        assertEquals(5, step.durationSec());
    }

    /**
     * Проверяет, что шаг с пустым действием не создаётся.
     */
    @Test
    @DisplayName("Пустое действие шага вызывает ошибку валидации")
    void blankAction_throwsValidation() {
        ScenarioValidationException exception = assertThrows(
                ScenarioValidationException.class,
                () -> new Step("   ", "Результат", 5));

        assertEquals("Описание действия шага не может быть пустым", exception.getMessage());
    }

    /**
     * Проверяет, что шаг без ожидаемого результата не создаётся.
     */
    @Test
    @DisplayName("Пустой ожидаемый результат вызывает ошибку валидации")
    void blankExpectedResult_throwsValidation() {
        assertThrows(ScenarioValidationException.class,
                () -> new Step("Действие", null, 5));
    }

    /**
     * Проверяет, что отрицательная длительность запрещена.
     */
    @Test
    @DisplayName("Отрицательная длительность вызывает ошибку валидации")
    void negativeDuration_throwsValidation() {
        assertThrows(ScenarioValidationException.class,
                () -> new Step("Действие", "Результат", -1));
    }
}
