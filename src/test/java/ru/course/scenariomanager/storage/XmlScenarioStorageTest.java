package ru.course.scenariomanager.storage;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import ru.course.scenariomanager.exception.StorageException;
import ru.course.scenariomanager.model.Scenario;
import ru.course.scenariomanager.model.ScenarioStatus;
import ru.course.scenariomanager.model.Step;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Unit-тесты XML-хранилища {@link XmlScenarioStorage}:
 * сохранение и загрузка, обработка ошибок.
 *
 * <p>Аннотация {@code @TempDir} заставляет JUnit создать временную папку
 * и удалить её после теста, поэтому тест не оставляет файлов на диске.</p>
 */
class XmlScenarioStorageTest {

    @TempDir
    Path tempDir;

    /**
     * Собирает тестовый сценарий с двумя шагами.
     *
     * @return сценарий для сохранения
     */
    private Scenario sampleScenario() {
        Scenario scenario = new Scenario(7, "Оплата заказа",
                "Проверка оплаты", "Оплата",
                ScenarioStatus.READY,
                java.time.LocalDate.of(2026, 12, 13),
                List.of(
                        new Step("Открыть корзину", "Корзина открыта", 5),
                        new Step("Нажать «Оплатить»", "Появилось подтверждение", 10)));
        return scenario;
    }

    /**
     * Проверяет полный цикл «сохранить — загрузить»: данные
     * восстанавливаются без потерь.
     */
    @Test
    @DisplayName("Сохранение и загрузка восстанавливают сценарий полностью")
    void saveAndLoad_roundTripRestoresData() throws StorageException {
        XmlScenarioStorage storage = new XmlScenarioStorage();
        Path file = tempDir.resolve("test-scenarios.xml");

        storage.save(file, List.of(sampleScenario()));
        List<Scenario> loaded = storage.load(file);

        assertEquals(1, loaded.size());
        Scenario restored = loaded.get(0);
        assertEquals(7, restored.getId());
        assertEquals("Оплата заказа", restored.getName());
        assertEquals("Оплата", restored.getCategory());
        assertEquals(ScenarioStatus.READY, restored.getStatus());
        assertEquals(2, restored.getSteps().size());
        assertEquals("Открыть корзину", restored.getSteps().get(0).action());
        assertEquals(15, restored.getTotalDurationSec());
    }

    /**
     * Проверяет загрузку несуществующего файла.
     */
    @Test
    @DisplayName("Загрузка отсутствующего файла вызывает StorageException")
    void load_missingFile_throwsStorageException() {
        XmlScenarioStorage storage = new XmlScenarioStorage();
        Path missing = tempDir.resolve("no-such-file.xml");

        StorageException exception = assertThrows(StorageException.class,
                () -> storage.load(missing));

        assertTrue(exception.getMessage().contains("не найден"));
    }

    /**
     * Проверяет загрузку повреждённого XML-файла.
     */
    @Test
    @DisplayName("Загрузка повреждённого файла вызывает StorageException")
    void load_brokenXml_throwsStorageException() throws Exception {
        XmlScenarioStorage storage = new XmlScenarioStorage();
        Path broken = tempDir.resolve("broken.xml");
        Files.writeString(broken, "это не XML >>>");

        assertThrows(StorageException.class, () -> storage.load(broken));
    }

    /**
     * Проверяет сохранение в папку без прав записи: ошибка упаковывается
     * в StorageException, а не «роняет» приложение.
     */
    @Test
    @DisplayName("Сохранение в несуществующую папку вызывает StorageException")
    void save_missingDirectory_throwsStorageException() {
        XmlScenarioStorage storage = new XmlScenarioStorage();
        Path badPath = tempDir.resolve("нет-такой-папки").resolve("file.xml");

        assertThrows(StorageException.class,
                () -> storage.save(badPath, List.of(sampleScenario())));
    }
}
