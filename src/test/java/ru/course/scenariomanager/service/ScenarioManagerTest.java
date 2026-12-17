package ru.course.scenariomanager.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import ru.course.scenariomanager.exception.ScenarioNotFoundException;
import ru.course.scenariomanager.exception.ScenarioValidationException;
import ru.course.scenariomanager.model.Scenario;
import ru.course.scenariomanager.model.ScenarioStatistics;
import ru.course.scenariomanager.model.ScenarioStatus;
import ru.course.scenariomanager.model.Step;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Unit-тесты класса {@link ScenarioManager}: добавление, поиск,
 * фильтрация, сортировка, статусы и статистика.
 */
class ScenarioManagerTest {

    private ScenarioManager manager;

    /**
     * Перед каждым тестом создаётся новый пустой менеджер.
     */
    @BeforeEach
    void setUp() {
        manager = new ScenarioManager();
    }

    /**
     * Проверяет последовательное назначение идентификаторов.
     */
    @Test
    @DisplayName("Добавление сценариев назначает идентификаторы 1, 2, 3")
    void addScenario_assignsSequentialIds() {
        manager.addScenario("Авторизация", "Вход на сайт", "Регистрация");
        manager.addScenario("Оплата заказа", "Оплата картой", "Оплата");
        manager.addScenario("Поиск товара", "Поиск в каталоге", "Каталог");

        assertEquals(3, manager.getAll().size());
        assertEquals(1, manager.getAll().get(0).getId());
        assertEquals(2, manager.getAll().get(1).getId());
        assertEquals(3, manager.getAll().get(2).getId());
    }

    /**
     * Проверяет, что пустое название сценария запрещено.
     */
    @Test
    @DisplayName("Пустое название сценария вызывает ошибку валидации")
    void addScenario_blankName_throwsValidation() {
        assertThrows(ScenarioValidationException.class,
                () -> manager.addScenario("  ", "Описание", "Категория"));
    }

    /**
     * Проверяет поиск по тексту без учёта регистра.
     */
    @Test
    @DisplayName("Поиск находит сценарий по фрагменту названия без учёта регистра")
    void findByText_ignoresCase() {
        manager.addScenario("Авторизация", "Вход на сайт", "Регистрация");
        manager.addScenario("Оплата заказа", "Оплата картой", "Оплата");

        List<Scenario> found = manager.findByText("АВТОР");

        assertEquals(1, found.size());
        assertEquals("Авторизация", found.get(0).getName());
    }

    /**
     * Проверяет поиск по описанию и пустой результат поиска.
     */
    @Test
    @DisplayName("Поиск по описанию работает, при отсутствии совпадений список пуст")
    void findByText_descriptionAndEmptyResult() {
        manager.addScenario("Авторизация", "Вход на сайт", "Регистрация");

        assertEquals(1, manager.findByText("вход").size());
        assertTrue(manager.findByText("корзина").isEmpty());
    }

    /**
     * Проверяет фильтрацию по категории.
     */
    @Test
    @DisplayName("Фильтрация по категории возвращает сценарии нужной категории")
    void findByCategory_filtersCorrectly() {
        manager.addScenario("Авторизация", "Вход", "Регистрация");
        manager.addScenario("Регистрация", "Создание аккаунта", "Регистрация");
        manager.addScenario("Оплата", "Оплата картой", "Оплата");

        List<Scenario> registration = manager.findByCategory("регистрация");

        assertEquals(2, registration.size());
        registration.forEach(s -> assertEquals("Регистрация", s.getCategory()));
    }

    /**
     * Проверяет удаление сценария и ошибку при удалении несуществующего.
     */
    @Test
    @DisplayName("Удаление работает, при неверном id — ошибка ScenarioNotFoundException")
    void removeScenario_andUnknownId() {
        manager.addScenario("Авторизация", "Вход", "Регистрация");

        manager.removeScenario(1);
        assertEquals(0, manager.getAll().size());

        ScenarioNotFoundException exception = assertThrows(
                ScenarioNotFoundException.class, () -> manager.removeScenario(99));
        assertEquals("Сценарий №99 не найден", exception.getMessage());
    }

    /**
     * Проверяет смену статуса сценария.
     */
    @Test
    @DisplayName("Смена статуса сохраняется в сценарии")
    void changeStatus_updatesScenario() {
        manager.addScenario("Авторизация", "Вход", "Регистрация");

        manager.changeStatus(1, ScenarioStatus.READY);

        assertEquals(ScenarioStatus.READY, manager.findById(1).orElseThrow().getStatus());
    }

    /**
     * Проверяет вычисление статистики через Stream API.
     */
    @Test
    @DisplayName("Статистика: количество, шаги, среднее, распределение по категориям")
    void getStatistics_aggregatesCorrectly() {
        Scenario first = manager.addScenario("Авторизация", "Вход", "Регистрация");
        first.addStep(new Step("Открыть страницу", "Форма загрузилась", 5));
        first.addStep(new Step("Ввести логин", "Поле заполнено", 3));

        Scenario second = manager.addScenario("Оплата", "Оплата картой", "Оплата");
        second.addStep(new Step("Открыть корзину", "Корзина открыта", 2));

        ScenarioStatistics statistics = manager.getStatistics();

        assertEquals(2, statistics.scenarioCount());
        assertEquals(3, statistics.stepCount());
        assertEquals(1.5, statistics.averageStepsPerScenario(), 0.001);
        assertEquals(10, statistics.totalDurationSec());
        assertEquals(1L, statistics.byCategory().get("Регистрация"));
        assertEquals(1L, statistics.byCategory().get("Оплата"));
    }

    /**
     * Проверяет сортировку по названию.
     */
    @Test
    @DisplayName("Сортировка по названию упорядочивает сценарии по алфавиту")
    void sortByName_ordersAlphabetically() {
        manager.addScenario("Оплата", "Оплата картой", "Оплата");
        manager.addScenario("Авторизация", "Вход", "Регистрация");

        List<Scenario> sorted = manager.sortByName();

        assertEquals("Авторизация", sorted.get(0).getName());
        assertEquals("Оплата", sorted.get(1).getName());
    }

    /**
     * Проверяет, что идентификатор нового сценария больше максимального
     * существующего и потому никогда не конфликтует с текущими сценариями.
     */
    @Test
    @DisplayName("Идентификатор нового сценария больше максимального существующего")
    void nextId_greaterThanMax() {
        manager.addScenario("Первый", "Описание", "Категория");
        manager.addScenario("Второй", "Описание", "Категория");
        manager.addScenario("Третий", "Описание", "Категория");
        manager.removeScenario(2);

        Scenario fourth = manager.addScenario("Четвёртый", "Описание", "Категория");

        assertEquals(4, fourth.getId());
    }
}
