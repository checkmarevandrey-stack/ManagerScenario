package ru.course.scenariomanager.console;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import ru.course.scenariomanager.exception.ScenarioNotFoundException;
import ru.course.scenariomanager.exception.ScenarioValidationException;
import ru.course.scenariomanager.exception.StorageException;
import ru.course.scenariomanager.model.Scenario;
import ru.course.scenariomanager.model.RunResult;
import ru.course.scenariomanager.model.ScenarioStatistics;
import ru.course.scenariomanager.model.ScenarioStatus;
import ru.course.scenariomanager.model.Step;
import ru.course.scenariomanager.service.ScenarioManager;
import ru.course.scenariomanager.service.ScenarioRunner;
import ru.course.scenariomanager.service.StepChecker;
import ru.course.scenariomanager.storage.XmlScenarioStorage;

import java.nio.file.Path;
import java.util.List;
import java.util.Scanner;

/**
 * Консольный интерфейс приложения «Менеджер сценариев».
 *
 * <p>Отображает текстовое меню, читает команды пользователя из стандартного
 * ввода и вызывает методы менеджера {@link ScenarioManager}. Каждое действие
 * пользователя и все ошибки протоколируются через Log4j2 в консоль и файл
 * {@code logs/scenario-manager.log}.</p>
 */
public class ConsoleUi {

    private static final Logger log = LogManager.getLogger(ConsoleUi.class);

    private final ScenarioManager manager = new ScenarioManager();
    private final ScenarioRunner runner = new ScenarioRunner();
    private final XmlScenarioStorage storage = new XmlScenarioStorage();
    private final Scanner scanner = new Scanner(System.in);
    private final Path dataFile = Path.of("scenarios.xml");

    /**
     * Запускает главный цикл меню: печать меню, чтение команды,
     * выполнение действия — пока пользователь не выберет выход.
     */
    public void start() {
        log.info("Приложение запущено в консольном режиме");
        printWelcome();
        while (true) {
            printMenu();
            String choice = scanner.nextLine().trim();
            try {
                if ("0".equals(choice)) {
                    log.info("Пользователь завершил работу");
                    System.out.println("Работа завершена. До встречи!");
                    return;
                }
                handleChoice(choice);
            } catch (ScenarioValidationException | ScenarioNotFoundException e) {
                log.warn("Ошибка пользователя: {}", e.getMessage());
                System.out.println("ОШИБКА: " + e.getMessage());
            }
            System.out.println();
        }
    }

    /**
     * Выполняет действие меню по выбранной команде.
     *
     * @param choice команда, введённая пользователем
     */
    private void handleChoice(String choice) {
        switch (choice) {
            case "1" -> showAll();
            case "2" -> findScenarios();
            case "3" -> addScenario();
            case "4" -> changeStatus();
            case "5" -> removeScenario();
            case "6" -> runScenario();
            case "7" -> showStatistics();
            case "8" -> saveToFile();
            case "9" -> loadFromFile();
            default -> System.out.println("Неизвестная команда: " + choice);
        }
    }

    /**
     * Печатает приветствие при запуске приложения.
     */
    private void printWelcome() {
        System.out.println("==============================================");
        System.out.println("   МЕНЕДЖЕР СЦЕНАРИЕВ (консольный режим)");
        System.out.println("==============================================");
    }

    /**
     * Печатает пункты главного меню.
     */
    private void printMenu() {
        System.out.println("--- ГЛАВНОЕ МЕНЮ ---");
        System.out.println("1 - показать все сценарии");
        System.out.println("2 - найти сценарии по тексту");
        System.out.println("3 - добавить сценарий");
        System.out.println("4 - изменить статус сценария");
        System.out.println("5 - удалить сценарий");
        System.out.println("6 - запустить сценарий (прогон)");
        System.out.println("7 - показать статистику");
        System.out.println("8 - сохранить в XML-файл");
        System.out.println("9 - загрузить из XML-файла");
        System.out.println("0 - выход");
        System.out.print("Введите команду: ");
    }

    /**
     * Печатает все сценарии в виде таблицы. Строки формируются
     * конвейером Stream API.
     */
    private void showAll() {
        List<Scenario> scenarios = manager.getAll();
        if (scenarios.isEmpty()) {
            System.out.println("Сценариев пока нет. Добавьте первый (команда 3).");
            return;
        }
        System.out.println("ВСЕ СЦЕНАРИИ:");
        scenarios.forEach(this::printScenarioRow);
        log.info("Показан список всех сценариев ({})", scenarios.size());
    }

    /**
     * Печатает одну строку таблицы со сведениями о сценарии.
     *
     * @param scenario выводимый сценарий
     */
    private void printScenarioRow(Scenario scenario) {
        System.out.printf("%-4d | %-22s | %-14s | %-16s | %5d | %4d c | %s%n",
                scenario.getId(),
                shorten(scenario.getName(), 22),
                shorten(scenario.getCategory(), 14),
                scenario.getStatus().getDisplayName(),
                scenario.getSteps().size(),
                scenario.getTotalDurationSec(),
                scenario.getCreatedDate());
    }

    /**
     * Обрезает строку до заданной длины, чтобы таблица не разъезжалась.
     *
     * @param value      исходная строка
     * @param maxLength  максимальная длина
     * @return строка не длиннее maxLength символов
     */
    private String shorten(String value, int maxLength) {
        return value.length() <= maxLength ? value
                : value.substring(0, maxLength - 1) + "…";
    }

    /**
     * Ищет сценарии по тексту, введённому пользователем,
     * и печатает найденные сценарии.
     */
    private void findScenarios() {
        String text = readNonEmpty("Введите текст для поиска: ");
        List<Scenario> found = manager.findByText(text);
        if (found.isEmpty()) {
            System.out.println("По запросу «" + text + "» ничего не найдено.");
        } else {
            System.out.println("НАЙДЕНО (" + found.size() + "):");
            found.forEach(this::printScenarioRow);
        }
        log.info("Поиск по тексту «{}»: найдено {}", text, found.size());
    }

    /**
     * Добавляет новый сценарий: запрашивает название, описание,
     * категорию и шаги в цикле, пока пользователь не введёт пустую строку.
     */
    private void addScenario() {
        String name = readNonEmpty("Название сценария: ");
        System.out.print("Описание (можно пропустить): ");
        String description = scanner.nextLine().trim();
        String category = readNonEmpty("Категория (например, Регистрация): ");

        Scenario scenario = manager.addScenario(name, description, category);
        System.out.println("Сценарий создан: " + scenario);
        log.info("Создан сценарий {}", scenario);

        addStepsTo(scenario);
    }

    /**
     * В цикле запрашивает шаги сценария до пустой строки.
     *
     * @param scenario сценарий, в который добавляются шаги
     */
    private void addStepsTo(Scenario scenario) {
        System.out.println("Ввод шагов (пустая строка — закончить):");
        int number = 1;
        while (true) {
            System.out.printf("Шаг %d. Действие: ", number);
            String action = scanner.nextLine().trim();
            if (action.isEmpty()) {
                break;
            }
            String expected = readNonEmpty("Шаг " + number + ". Ожидаемый результат: ");
            int duration = readPositiveInt("Шаг " + number + ". Длительность в секундах: ");

            scenario.addStep(new Step(action, expected, duration));
            System.out.println("Шаг добавлен.");
            number++;
        }
    }

    /**
     * Изменяет статус сценария по его идентификатору.
     */
    private void changeStatus() {
        int id = readPositiveInt("Идентификатор сценария: ");
        System.out.println("Доступные статусы: 1 - Черновик, 2 - Готов к прогону, 3 - Завершён");
        int statusNumber = readPositiveInt("Новый статус (1-3): ");
        ScenarioStatus status = switch (statusNumber) {
            case 1 -> ScenarioStatus.DRAFT;
            case 2 -> ScenarioStatus.READY;
            case 3 -> ScenarioStatus.COMPLETED;
            default -> throw new ScenarioValidationException("Статус должен быть от 1 до 3");
        };
        manager.changeStatus(id, status);
        System.out.println("Статус сценария №" + id + " изменён на «"
                + status.getDisplayName() + "»");
        log.info("Сценарию №{} установлен статус {}", id, status);
    }

    /**
     * Удаляет сценарий по идентификатору.
     */
    private void removeScenario() {
        int id = readPositiveInt("Идентификатор сценария: ");
        manager.removeScenario(id);
        System.out.println("Сценарий №" + id + " удалён.");
        log.info("Удалён сценарий №{}", id);
    }

    /**
     * Запускает прогон сценария: по очереди выводит каждый шаг и спрашивает,
     * пройден ли он. Результат прогона печатается и протоколируется.
     */
    private void runScenario() {
        int id = readPositiveInt("Идентификатор сценария: ");
        Scenario scenario = manager.findById(id)
                .orElseThrow(() -> new ScenarioNotFoundException(
                        "Сценарий №" + id + " не найден"));

        StepChecker consoleChecker = step -> {
            System.out.println("  ШАГ: " + step.action());
            System.out.println("  Ожидается: " + step.expectedResult());
            System.out.print("  Шаг пройден? (да/нет): ");
            String answer = scanner.nextLine().trim().toLowerCase();
            return "да".equals(answer) || "д".equals(answer) || "y".equals(answer);
        };

        RunResult result = runner.run(scenario, consoleChecker);
        System.out.println();
        System.out.println("РЕЗУЛЬТАТ ПРОГОНА «" + scenario.getName() + "»: "
                + result.summary());
        result.failedSteps().forEach(step ->
                System.out.println("  ПРОВАЛЕН: " + step));

        if (result.isSuccessful()) {
            scenario.changeStatus(ScenarioStatus.COMPLETED);
        }
        log.info("Прогон сценария {}: {}", scenario.getName(), result.summary());
    }

    /**
     * Печатает сводную статистику по всем сценариям.
     */
    private void showStatistics() {
        ScenarioStatistics statistics = manager.getStatistics();
        System.out.println("СТАТИСТИКА:");
        System.out.println(statistics.asText());
        log.info("Показана статистика: сценариев {}", statistics.scenarioCount());
    }

    /**
     * Сохраняет все сценарии в XML-файл.
     */
    private void saveToFile() {
        try {
            storage.save(dataFile, manager.getAll());
            System.out.println("Сохранено сценариев: " + manager.getAll().size()
                    + " (файл " + dataFile + ")");
            log.info("Сценарии сохранены в файл {}", dataFile);
        } catch (StorageException e) {
            log.error("Ошибка сохранения: {}", e.getMessage());
            System.out.println("ОШИБКА СОХРАНЕНИЯ: " + e.getMessage());
        }
    }

    /**
     * Загружает сценарии из XML-файла.
     */
    private void loadFromFile() {
        try {
            List<Scenario> loaded = storage.load(dataFile);
            manager.clear();
            manager.addAll(loaded);
            System.out.println("Загружено сценариев: " + loaded.size()
                    + " (файл " + dataFile + ")");
            log.info("Из файла {} загружено {} сценариев", dataFile, loaded.size());
        } catch (StorageException e) {
            log.error("Ошибка загрузки: {}", e.getMessage());
            System.out.println("ОШИБКА ЗАГРУЗКИ: " + e.getMessage());
        }
    }

    /**
     * Читает строку, не допуская пустого ввода.
     *
     * @param prompt подсказка для пользователя
     * @return непустая строка
     */
    private String readNonEmpty(String prompt) {
        while (true) {
            System.out.print(prompt);
            String line = scanner.nextLine().trim();
            if (!line.isEmpty()) {
                return line;
            }
            System.out.println("Значение не может быть пустым, попробуйте ещё раз.");
        }
    }

    /**
     * Читает целое положительное число, повторяя запрос при ошибке ввода.
     *
     * @param prompt подсказка для пользователя
     * @return введённое положительное число
     */
    private int readPositiveInt(String prompt) {
        while (true) {
            System.out.print(prompt);
            String line = scanner.nextLine().trim();
            try {
                int value = Integer.parseInt(line);
                if (value > 0) {
                    return value;
                }
                System.out.println("Число должно быть больше нуля.");
            } catch (NumberFormatException e) {
                System.out.println("Введите целое число, например 5.");
            }
        }
    }
}
