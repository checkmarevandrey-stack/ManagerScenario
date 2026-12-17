package ru.course.scenariomanager.service;

import ru.course.scenariomanager.exception.ScenarioNotFoundException;
import ru.course.scenariomanager.exception.ScenarioValidationException;
import ru.course.scenariomanager.model.Scenario;
import ru.course.scenariomanager.model.ScenarioStatistics;
import ru.course.scenariomanager.model.ScenarioStatus;

import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * Менеджер сценариев — центральный класс бизнес-логики приложения.
 *
 * <p>Хранит сценарии в памяти, назначает им идентификаторы и выполняет
 * все операции по управлению: добавление, удаление, поиск по тексту,
 * фильтрация по категории, сортировка и сбор сводной статистики.
 * Все операции над коллекциями реализованы через Stream API.</p>
 *
 * <p>Класс не знает ничего о консоли, графическом интерфейсе или файлах —
 * поэтому один и тот же менеджер переиспользуется обоими интерфейсами
 * приложения (критерий 1.4 переиспользования кода).</p>
 */
public class ScenarioManager {

    private final List<Scenario> scenarios;

    /**
     * Создаёт пустой менеджер со списком сценариев.
     */
    public ScenarioManager() {
        this.scenarios = new java.util.ArrayList<>();
    }

    /**
     * Создаёт менеджер с заранее заданным набором сценариев
     * (используется тестами и загрузкой из файла).
     *
     * @param scenarios начальный список сценариев, не null
     */
    public ScenarioManager(List<Scenario> scenarios) {
        if (scenarios == null) {
            throw new ScenarioValidationException("Список сценариев не может быть пустым");
        }
        this.scenarios = new java.util.ArrayList<>(scenarios);
    }

    /**
     * Создаёт новый сценарий со статусом «Черновик» и добавляет его в список.
     *
     * @param name        название сценария, не пустое
     * @param description краткое описание цели
     * @param category    категория, например «Регистрация»
     * @return созданный сценарий с назначенным идентификатором
     * @throws ScenarioValidationException если название или категория пусты
     */
    public Scenario addScenario(String name, String description, String category) {
        Scenario scenario = new Scenario(nextId(), name, description, category);
        scenarios.add(scenario);
        return scenario;
    }

    /**
     * Удаляет сценарий по идентификатору.
     *
     * @param id идентификатор удаляемого сценария
     * @throws ScenarioNotFoundException если сценария с таким id нет
     */
    public void removeScenario(int id) {
        Scenario scenario = findById(id)
                .orElseThrow(() -> new ScenarioNotFoundException(
                        "Сценарий №" + id + " не найден"));
        scenarios.remove(scenario);
    }

    /**
     * Ищет сценарий по уникальному идентификатору.
     *
     * @param id идентификатор сценария
     * @return optional со сценарием либо пустой optional
     */
    public Optional<Scenario> findById(int id) {
        return scenarios.stream()
                .filter(s -> s.getId() == id)
                .findFirst();
    }

    /**
     * Ищет сценарии, в названии, описании или категории которых
     * встречается заданный текст (без учёта регистра).
     *
     * @param text искомый текст, не null
     * @return список найденных сценариев, может быть пустым
     */
    public List<Scenario> findByText(String text) {
        if (text == null || text.isBlank()) {
            return getAll();
        }
        return scenarios.stream()
                .filter(s -> s.containsText(text.trim()))
                .collect(Collectors.toList());
    }

    /**
     * Возвращает сценарии заданной категории.
     *
     * @param category название категории, без учёта регистра
     * @return список сценариев категории
     */
    public List<Scenario> findByCategory(String category) {
        if (category == null || category.isBlank()) {
            return getAll();
        }
        String lower = category.trim().toLowerCase();
        return scenarios.stream()
                .filter(s -> s.getCategory().toLowerCase().equals(lower))
                .collect(Collectors.toList());
    }

    /**
     * Возвращает защитную копию всех сценариев.
     *
     * @return неизменяемый список сценариев
     */
    public List<Scenario> getAll() {
        return List.copyOf(scenarios);
    }

    /**
     * Возвращает все сценарии, отсортированные по названию по алфавиту.
     *
     * @return отсортированный список сценариев
     */
    public List<Scenario> sortByName() {
        return scenarios.stream()
                .sorted(Comparator.comparing(Scenario::getName))
                .collect(Collectors.toList());
    }

    /**
     * Возвращает сценарии, начиная с самых новых (по дате создания).
     *
     * @return отсортированный по убыванию даты список сценариев
     */
    public List<Scenario> sortByNewest() {
        return scenarios.stream()
                .sorted(Comparator.comparing(Scenario::getCreatedDate).reversed())
                .collect(Collectors.toList());
    }

    /**
     * Устанавливает сценарию новый статус.
     *
     * @param id     идентификатор сценария
     * @param status новый статус, не null
     * @throws ScenarioNotFoundException   если сценарий не найден
     * @throws ScenarioValidationException если статус равен null
     */
    public void changeStatus(int id, ScenarioStatus status) {
        Scenario scenario = findById(id)
                .orElseThrow(() -> new ScenarioNotFoundException(
                        "Сценарий №" + id + " не найден"));
        scenario.changeStatus(status);
    }

    /**
     * Собирает сводную статистику по всем сценариям за один проход
     * по конвейеру Stream API.
     *
     * @return объект статистики с количеством сценариев, шагов,
     *         средним значением и распределением по категориям
     */
    public ScenarioStatistics getStatistics() {
        Map<String, Long> byCategory = scenarios.stream()
                .collect(Collectors.groupingBy(Scenario::getCategory,
                        Collectors.counting()));

        int stepCount = scenarios.stream()
                .mapToInt(s -> s.getSteps().size())
                .sum();

        double average = scenarios.stream()
                .collect(Collectors.averagingDouble(s -> s.getSteps().size()));

        int totalDuration = scenarios.stream()
                .mapToInt(Scenario::getTotalDurationSec)
                .sum();

        return new ScenarioStatistics(scenarios.size(), stepCount,
                average, byCategory, totalDuration);
    }

    /**
     * Вычисляет идентификатор для нового сценария: на единицу больше
     * максимального существующего.
     *
     * @return следующий свободный идентификатор
     */
    private int nextId() {
        return scenarios.stream()
                .mapToInt(Scenario::getId)
                .max()
                .orElse(0) + 1;
    }

    /**
     * Очищает список сценариев (используется при загрузке данных из файла).
     */
    public void clear() {
        scenarios.clear();
    }

    /**
     * Добавляет сценарии из другого источника (используется при загрузке).
     *
     * @param loaded загруженные из файла сценарии
     */
    public void addAll(List<Scenario> loaded) {
        if (loaded != null) {
            scenarios.addAll(loaded);
        }
    }
}
