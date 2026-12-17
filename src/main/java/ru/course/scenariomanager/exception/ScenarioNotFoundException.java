package ru.course.scenariomanager.exception;

/**
 * Исключение, возникающее при обращении к несуществующему сценарию:
 * удаление или запуск сценария по неизвестному идентификатору.
 *
 * <p>Непроверяемое: перехватывается интерфейсами приложения и превращается
 * в понятное пользователю сообщение об ошибке.</p>
 */
public class ScenarioNotFoundException extends RuntimeException {

    /**
     * Создаёт исключение с текстом ошибки для пользователя.
     *
     * @param message описание ошибки, например «Сценарий №5 не найден»
     */
    public ScenarioNotFoundException(String message) {
        super(message);
    }
}
