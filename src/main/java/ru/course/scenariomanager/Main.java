package ru.course.scenariomanager;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import ru.course.scenariomanager.console.ConsoleUi;
import ru.course.scenariomanager.gui.GuiApp;

/**
 * Главный класс приложения «Менеджер сценариев».
 *
 * <p>Выбирает режим запуска:</p>
 * <ul>
 *   <li>без параметров — консольный режим;</li>
 *   <li>с параметром {@code --gui} — графический интерфейс JavaFX.</li>
 * </ul>
 *
 * <p>Класс намеренно <b>не наследует</b> {@code javafx.application.Application}:
 * когда главный класс jar-файла наследует Application, запуск
 * {@code java -jar ScenarioManager.jar} в консоли завершается ошибкой
 * «JavaFX runtime components are missing». Отдельный класс-лаунчер —
 * стандартное решение этой проблемы.</p>
 */
public final class Main {

    private static final Logger log = LogManager.getLogger(Main.class);

    /**
     * Скрывает неявный конструктор по умолчанию для класса-лаунчера.
     */
    private Main() {
    }

    /**
     * Точка входа приложения.
     *
     * @param args аргументы командной строки: {@code --gui} — запуск GUI
     */
    public static void main(String[] args) {
        log.info("Приложение запущено, параметры: {}", (Object[]) args);
        if (args.length > 0 && "--gui".equals(args[0])) {
            GuiApp.launch(GuiApp.class, args);
        } else {
            new ConsoleUi().start();
        }
        log.info("Приложение завершено");
    }
}