package ru.course.scenariomanager.model;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Сценарий — именованный набор шагов {@link Step}, объединённых общей целью.
 *
 * <p>Например: сценарий «Авторизация на сайте» состоит из шагов
 * «Открыть страницу входа», «Ввести логин и пароль», «Нажать кнопку входа».
 * Сценарий относится к какой-либо категории («Регистрация», «Оплата»),
 * имеет статус жизненного цикла и дату создания.</p>
 *
 * <p>В отличие от шага, сценарий — изменяемый объект: пользователь может
 * переименовать его, поменять статус или добавить шаги, поэтому он описан
 * обычным классом, а не записью.</p>
 */
public class Scenario {

    private final int id;
    private String name;
    private String description;
    private String category;
    private ScenarioStatus status;
    private final LocalDate createdDate;
    private final List<Step> steps = new ArrayList<>();

    /**
     * Создаёт новый сценарий со статусом «Черновик» и текущей датой.
     *
     * @param id          уникальный идентификатор, назначается менеджером
     * @param name        название сценария, не пустое
     * @param description краткое описание цели сценария
     * @param category    категория, например «Регистрация»
     * @throws ru.course.scenariomanager.exception.ScenarioValidationException
     *         если название или категория пусты
     */
    public Scenario(int id, String name, String description, String category) {
        this.id = id;
        this.name = requireNonBlank(name, "Название сценария не может быть пустым");
        this.description = description == null ? "" : description.trim();
        this.category = requireNonBlank(category, "Категория сценария не может быть пустой");
        this.status = ScenarioStatus.DRAFT;
        this.createdDate = LocalDate.now();
    }

    /**
     * Создаёт сценарий с явно заданными статусом, датой и шагами.
     * Используется при загрузке данных из XML-файла, где все поля уже известны.
     *
     * @param id          уникальный идентификатор
     * @param name        название сценария, не пустое
     * @param description краткое описание цели сценария
     * @param category    категория сценария
     * @param status      статус жизненного цикла
     * @param createdDate дата создания
     * @param steps       список шагов (может быть пустым)
     */
    public Scenario(int id, String name, String description, String category,
                    ScenarioStatus status, LocalDate createdDate, List<Step> steps) {
        this.id = id;
        this.name = requireNonBlank(name, "Название сценария не может быть пустым");
        this.description = description == null ? "" : description.trim();
        this.category = requireNonBlank(category, "Категория сценария не может быть пустой");
        this.status = status;
        this.createdDate = createdDate;
        if (steps != null) {
            this.steps.addAll(steps);
        }
    }

    /**
     * Проверяет, что строка не равна null и не состоит из пробелов.
     *
     * @param value   проверяемая строка
     * @param message текст ошибки, если строка пуста
     * @return исходную строку без начальных и конечных пробелов
     * @throws ru.course.scenariomanager.exception.ScenarioValidationException
     *         если строка пуста
     */
    private static String requireNonBlank(String value, String message) {
        if (value == null || value.isBlank()) {
            throw new ru.course.scenariomanager.exception.ScenarioValidationException(message);
        }
        return value.trim();
    }

    /**
     * Возвращает уникальный идентификатор сценария.
     *
     * @return идентификатор сценария
     */
    public int getId() {
        return id;
    }

    /**
     * Возвращает название сценария.
     *
     * @return название сценария
     */
    public String getName() {
        return name;
    }

    /**
     * Устанавливает новое название сценария.
     *
     * @param name новое название, не пустое
     */
    public void setName(String name) {
        this.name = requireNonBlank(name, "Название сценария не может быть пустым");
    }

    /**
     * Возвращает описание сценария.
     *
     * @return описание сценария или пустая строка
     */
    public String getDescription() {
        return description;
    }

    /**
     * Возвращает категорию сценария.
     *
     * @return категория сценария
     */
    public String getCategory() {
        return category;
    }

    /**
     * Возвращает текущий статус сценария.
     *
     * @return статус сценария
     */
    public ScenarioStatus getStatus() {
        return status;
    }

    /**
     * Устанавливает новый статус сценария (например, после успешного прогона).
     *
     * @param status новый статус, не null
     */
    public void changeStatus(ScenarioStatus status) {
        if (status == null) {
            throw new ru.course.scenariomanager.exception.ScenarioValidationException(
                    "Статус сценария не может быть пустым");
        }
        this.status = status;
    }

    /**
     * Возвращает дату создания сценария.
     *
     * @return дата создания
     */
    public LocalDate getCreatedDate() {
        return createdDate;
    }

    /**
     * Возвращает защитную копию списка шагов: внешние изменения списка
     * не влияют на сценарий (принцип инкапсуляции).
     *
     * @return неизменяемый список шагов сценария
     */
    public List<Step> getSteps() {
        return Collections.unmodifiableList(steps);
    }

    /**
     * Добавляет шаг в конец сценария.
     *
     * @param step новый шаг, не null
     */
    public void addStep(Step step) {
        if (step == null) {
            throw new ru.course.scenariomanager.exception.ScenarioValidationException(
                    "Шаг не может быть пустым");
        }
        steps.add(step);
    }

    /**
     * Удаляет шаг по порядковому номеру (нумерация с единицы).
     *
     * @param number порядковый номер шага
     * @throws ru.course.scenariomanager.exception.ScenarioValidationException
     *         если номер вне диапазона
     */
    public void removeStep(int number) {
        if (number < 1 || number > steps.size()) {
            throw new ru.course.scenariomanager.exception.ScenarioValidationException(
                    "Шага с номером " + number + " не существует");
        }
        steps.remove(number - 1);
    }

    /**
     * Вычисляет суммарную длительность всех шагов сценария в секундах.
     *
     * @return суммарная длительность в секундах
     */
    public int getTotalDurationSec() {
        return steps.stream()
                .mapToInt(Step::durationSec)
                .sum();
    }

    /**
     * Проверяет, содержится ли текст (без учёта регистра) в названии,
     * описании или категории сценария. Используется при поиске.
     *
     * @param text искомый текст, не null
     * @return true, если текст найден хотя бы в одном поле
     */
    public boolean containsText(String text) {
        String lowerText = text.toLowerCase();
        return name.toLowerCase().contains(lowerText)
                || description.toLowerCase().contains(lowerText)
                || category.toLowerCase().contains(lowerText);
    }

    /**
     * Сравнивает сценарии по идентификатору: два сценария равны,
     * только если их id совпадают.
     *
     * @param o объект для сравнения
     * @return true, если объекты равны
     */
    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof Scenario other)) {
            return false;
        }
        return id == other.id;
    }

    /**
     * Возвращает хеш-код, согласованный с {@link #equals(Object)}.
     *
     * @return хеш-код идентификатора
     */
    @Override
    public int hashCode() {
        return Integer.hashCode(id);
    }

    /**
     * Возвращает краткое описание сценария для вывода в консоль.
     *
     * @return строка вида «#1 Авторизация (Регистрация, Черновик, шагов: 3)»
     */
    @Override
    public String toString() {
        return "#" + id + " " + name + " (" + category + ", "
                + status.getDisplayName() + ", шагов: " + steps.size() + ")";
    }
}

