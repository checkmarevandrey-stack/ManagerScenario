package ru.course.scenariomanager.exception;

/**
 * Проверяемое исключение, возникающее при ошибках работы с файлом
 * хранилища: файл не найден, повреждён XML-документ, нет прав на запись.
 *
 * <p>Проверяемое (наследует {@code Exception}), потому что работа с диском
 * зависит от внешней среды и вызывающий код обязан обработать возможную
 * ошибку — это требование критерия 2.4 обработки исключений.</p>
 */
public class StorageException extends Exception {

    /**
     * Создаёт исключение с текстом ошибки для пользователя.
     *
     * @param message описание ошибки, например «Файл scenarios.xml не найден»
     */
    public StorageException(String message) {
        super(message);
    }

    /**
     * Создаёт исключение с текстом и исходной причиной.
     *
     * @param message описание ошибки для пользователя
     * @param cause   исходное исключение (ошибка парсинга, ввода-вывода)
     */
    public StorageException(String message, Throwable cause) {
        super(message, cause);
    }
}
