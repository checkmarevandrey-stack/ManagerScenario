package ru.course.scenariomanager.model;

/**
 * Шаг сценария – одна элементарная проверка, входящая в состав сценария.
 *
 * <p>Шаг описывает действие, которое необходимо выполнить, ожидаемый результат
 * этого действия и длительность выполнения в секундах. Класс реализован как
 * <b>запись (record)</b> – иммутабельный объект-значение, который появился
 * в языке Java начиная с версии 16: компилятор сам создаёт конструктор,
 * методы доступа {@code action()}, {@code expectedResult()},
 * {@code durationSec()}, а также {@code equals()}, {@code hashCode()}
 * и {@code toString()}.</p>
 *
 * <p>Запись выбрана намеренно: шаг сценария после создания никогда не изменяется,
 * поэтому состояние объекта делать изменяемым не нужно.</p>
 *
 * @param action описание действия, которое нужно выполнить
 * @param expectedResult ожидаемый результат выполнения действия
 * @param durationSec длительность шага в секундах (неотрицательное число)
 */
public record Step(String action, String expectedResult, int durationSec) {

    /**
     * Компактный конструктор записи: проверяет корректность данных шага.
     *
     * <p>Выполняется всегда перед созданием объекта, поэтому создать
     * некорректный шаг через конструктор невозможно.</p>
     *
     * @param action описание действия, не пустое
     * @param expectedResult ожидаемый результат, не пустой
     * @param durationSec длительность шага в секундах, неотрицательная
     * @throws ru.course.scenariomanager.exception.ScenarioValidationException
     * если действие или ожидаемый результат пусты либо длительность отрицательна
     */
    public Step {
        if (action == null || action.isBlank()) {
            throw new ru.course.scenariomanager.exception.ScenarioValidationException(
                    "Описание действия шага не может быть пустым");
        }
        if (expectedResult == null || expectedResult.isBlank()) {
            throw new ru.course.scenariomanager.exception.ScenarioValidationException(
                    "Ожидаемый результат шага не может быть пустым");
        }
        if (durationSec < 0) {
            throw new ru.course.scenariomanager.exception.ScenarioValidationException(
                    "Длительность шага не может быть отрицательной");
        }
    }

    /**
     * Возвращает текстовое представление шага для вывода в таблице и логах.
     *
     * @return строка вида «действие (ожидается: результат)»
     */
    @Override
    public String toString() {
        return action + " (ожидается: " + expectedResult + ")";
    }
}
