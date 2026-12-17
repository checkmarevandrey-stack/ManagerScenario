package ru.course.scenariomanager.gui;

import javafx.application.Application;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonBar;
import javafx.scene.control.ButtonType;
import javafx.scene.control.ChoiceDialog;
import javafx.scene.control.Dialog;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.TextArea;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.stage.Stage;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import ru.course.scenariomanager.exception.ScenarioValidationException;
import ru.course.scenariomanager.exception.StorageException;
import ru.course.scenariomanager.model.Scenario;
import ru.course.scenariomanager.model.ScenarioStatistics;
import ru.course.scenariomanager.model.ScenarioStatus;
import ru.course.scenariomanager.model.Step;
import ru.course.scenariomanager.service.ScenarioManager;
import ru.course.scenariomanager.service.ScenarioRunner;
import ru.course.scenariomanager.storage.XmlScenarioStorage;

import java.nio.file.Path;
import java.util.List;
import java.util.Optional;

/**
 * Графический интерфейс приложения «Менеджер сценариев» на JavaFX.
 *
 * <p>Реализован минимально необходимый набор элементов: таблица всех
 * сценариев, строка поиска, кнопки добавления, изменения статуса,
 * удаления, прогона, статистики и работы с файлом. Диалоги создаются
 * стандартными средствами пакета {@code javafx.scene.control},
 * поэтому внешний вид приложения одинаков на любой платформе.</p>
 */
public class GuiApp extends Application {

    private static final Logger log = LogManager.getLogger(GuiApp.class);

    private final ScenarioManager manager = new ScenarioManager();
    private final ScenarioRunner runner = new ScenarioRunner();
    private final XmlScenarioStorage storage = new XmlScenarioStorage();
    private final Path dataFile = Path.of("scenarios.xml");

    private final ObservableList<Scenario> tableData = FXCollections.observableArrayList();
    private TableView<Scenario> table;
    private TextField searchField;

    /**
     * Точка входа JavaFX: строит главное окно из таблицы,
     * строки поиска и панели кнопок.
     *
     * @param stage главное окно приложения
     */
    @Override
    public void start(Stage stage) {
        BorderPane root = new BorderPane();
        root.setTop(createSearchPane());
        root.setCenter(createTable());
        root.setBottom(createButtonPane());
        BorderPane.setMargin(root.getCenter(), new Insets(10));

        stage.setTitle("Менеджер сценариев");
        stage.setMinWidth(820);
        stage.setScene(new Scene(root, 900, 500));
        stage.show();

        loadOnStartup();
        refreshTable();
        log.info("Графический интерфейс запущен");
    }

    /**
     * Автоматически загружает сценарии при запуске, если рядом с приложением
     * уже существует файл сохранения {@code scenarios.xml}. Это делает данные
     * «переживающими» перезапуск приложения. Ошибки не прерывают запуск:
     * приложение откроется с пустым списком.
     */
    private void loadOnStartup() {
        if (!java.nio.file.Files.exists(dataFile)) {
            return;
        }
        try {
            manager.addAll(storage.load(dataFile));
            log.info("При запуске загружено сценариев из {}: {}",
                    dataFile, manager.getAll().size());
        } catch (StorageException e) {
            log.warn("Не удалось загрузить данные при запуске: {}", e.getMessage());
        }
    }

    /**
     * Создаёт верхнюю панель: поле поиска, кнопки «Найти» и «Сброс».
     *
     * @return панель поиска
     */
    private HBox createSearchPane() {
        searchField = new TextField();
        searchField.setPromptText("Поиск по названию, описанию или категории…");
        searchField.setPrefWidth(400);

        Button findButton = new Button("Найти");
        findButton.setOnAction(event -> onSearch());

        Button resetButton = new Button("Сбросить");
        resetButton.setOnAction(event -> {
            searchField.clear();
            refreshTable();
        });

        HBox pane = new HBox(8, searchField, findButton, resetButton);
        pane.setPadding(new Insets(10));
        return pane;
    }

    /**
     * Создаёт таблицу сценариев со всеми столбцами.
     *
     * @return таблицу с привязанными столбцами
     */
    private TableView<Scenario> createTable() {
        table = new TableView<>(tableData);

        TableColumn<Scenario, Integer> idColumn = new TableColumn<>("ID");
        idColumn.setCellValueFactory(cell ->
                new javafx.beans.property.SimpleObjectProperty<>(cell.getValue().getId()));
        idColumn.setPrefWidth(50);

        TableColumn<Scenario, String> nameColumn = new TableColumn<>("Название");
        nameColumn.setCellValueFactory(cell ->
                new javafx.beans.property.SimpleStringProperty(cell.getValue().getName()));
        nameColumn.setPrefWidth(220);

        TableColumn<Scenario, String> categoryColumn = new TableColumn<>("Категория");
        categoryColumn.setCellValueFactory(cell ->
                new javafx.beans.property.SimpleStringProperty(cell.getValue().getCategory()));
        categoryColumn.setPrefWidth(140);

        TableColumn<Scenario, String> statusColumn = new TableColumn<>("Статус");
        statusColumn.setCellValueFactory(cell ->
                new javafx.beans.property.SimpleStringProperty(
                        cell.getValue().getStatus().getDisplayName()));
        statusColumn.setPrefWidth(130);

        TableColumn<Scenario, Number> stepsColumn = new TableColumn<>("Шагов");
        stepsColumn.setCellValueFactory(cell ->
                new javafx.beans.property.SimpleIntegerProperty(
                        cell.getValue().getSteps().size()));
        stepsColumn.setPrefWidth(70);

        TableColumn<Scenario, Number> durationColumn = new TableColumn<>("Длит., с");
        durationColumn.setCellValueFactory(cell ->
                new javafx.beans.property.SimpleIntegerProperty(
                        cell.getValue().getTotalDurationSec()));
        durationColumn.setPrefWidth(80);

        TableColumn<Scenario, String> dateColumn = new TableColumn<>("Создан");
        dateColumn.setCellValueFactory(cell ->
                new javafx.beans.property.SimpleStringProperty(
                        cell.getValue().getCreatedDate().toString()));
        dateColumn.setPrefWidth(110);

        table.getColumns().setAll(List.of(idColumn, nameColumn, categoryColumn,
                statusColumn, stepsColumn, durationColumn, dateColumn));
        return table;
    }

    /**
     * Создаёт нижнюю панель с кнопками всех действий.
     *
     * @return панель кнопок
     */
    private HBox createButtonPane() {
        Button addButton = new Button("Добавить сценарий");
        addButton.setOnAction(event -> onAdd());

        Button statusButton = new Button("Изменить статус");
        statusButton.setOnAction(event -> onChangeStatus());

        Button runButton = new Button("Запустить прогон");
        runButton.setOnAction(event -> onRun());

        Button deleteButton = new Button("Удалить");
        deleteButton.setOnAction(event -> onDelete());

        Button statisticsButton = new Button("Статистика");
        statisticsButton.setOnAction(event -> onStatistics());

        Button saveButton = new Button("Сохранить");
        saveButton.setOnAction(event -> onSave());

        Button loadButton = new Button("Загрузить");
        loadButton.setOnAction(event -> onLoad());

        HBox pane = new HBox(8, addButton, statusButton, runButton, deleteButton,
                statisticsButton, saveButton, loadButton);
        pane.setPadding(new Insets(10));
        return pane;
    }

    /**
     * Обновляет таблицу: показывает сценарии из менеджера без поиска.
     */
    private void refreshTable() {
        tableData.setAll(manager.sortByName());
    }

    /**
     * Выполняет поиск по тексту из поля и показывает результаты.
     */
    private void onSearch() {
        String text = searchField.getText();
        List<Scenario> found = manager.findByText(text);
        tableData.setAll(found);
        log.info("Поиск в GUI по тексту «{}»: найдено {}", text, found.size());
    }

    /**
     * Открывает диалог добавления сценария: название, описание, категория
     * и шаги (каждый шаг на отдельной строке в формате
     * «действие | ожидаемый результат | секунды»).
     *
     * <p>Проверка данных выполняется после закрытия диалога и обрабатывается
     * корректно: при некорректном вводе показывается предупреждение,
     * а приложение продолжает работу.</p>
     */
    private void onAdd() {
        Dialog<ButtonType> dialog = new Dialog<>();
        dialog.setTitle("Новый сценарий");
        dialog.setHeaderText("Заполните поля сценария");

        TextField nameField = new TextField();
        nameField.setPromptText("Название, например «Авторизация»");
        TextField categoryField = new TextField();
        categoryField.setPromptText("Категория, например «Регистрация»");
        TextArea descriptionArea = new TextArea();
        descriptionArea.setPromptText("Описание (необязательно)");
        descriptionArea.setPrefRowCount(2);
        TextArea stepsArea = new TextArea();
        stepsArea.setPromptText("Шаги, по одному в строке:\nдействие | ожидаемый результат | секунды");
        stepsArea.setPrefRowCount(5);

        javafx.scene.layout.VBox content = new javafx.scene.layout.VBox(8,
                new Label("Название:"), nameField,
                new Label("Категория:"), categoryField,
                new Label("Описание:"), descriptionArea,
                new Label("Шаги:"), stepsArea);
        content.setPadding(new Insets(10));
        dialog.getDialogPane().setContent(content);
        dialog.getDialogPane().getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);

        Optional<ButtonType> result = dialog.showAndWait();
        if (result.isPresent() && result.get() == ButtonType.OK) {
            try {
                Scenario scenario = manager.addScenario(nameField.getText(),
                        descriptionArea.getText(), categoryField.getText());
                addStepsFromText(scenario, stepsArea.getText());
                refreshTable();
                log.info("В GUI создан сценарий {}", scenario);
            } catch (ScenarioValidationException e) {
                log.warn("Ошибка добавления в GUI: {}", e.getMessage());
                showAlert(Alert.AlertType.WARNING, "Сценарий не создан",
                        "Исправьте поля и попробуйте ещё раз", e.getMessage());
            }
        }
    }

    /**
     * Разбирает многострочное поле шагов и добавляет шаги в сценарий.
     * Строка шага: «действие | ожидаемый результат | секунды».
     *
     * @param scenario сценарий для заполнения
     * @param text     текст из поля ввода шагов
     */
    private void addStepsFromText(Scenario scenario, String text) {
        if (text == null || text.isBlank()) {
            return;
        }
        text.lines()
                .map(String::trim)
                .filter(line -> !line.isEmpty())
                .forEach(line -> {
                    String[] parts = line.split("\\|");
                    if (parts.length < 3) {
                        throw new ScenarioValidationException(
                                "Неверный формат строки шага: «" + line
                                        + "». Нужно: действие | результат | секунды");
                    }
                    String action = parts[0].trim();
                    String expected = parts[1].trim();
                    int duration;
                    try {
                        duration = Integer.parseInt(parts[2].trim());
                    } catch (NumberFormatException e) {
                        throw new ScenarioValidationException(
                                "Длительность должна быть числом: «" + line + "»");
                    }
                    scenario.addStep(new Step(action, expected, duration));
                });
    }

    /**
     * Открывает диалог выбора нового статуса для выделенного сценария.
     */
    private void onChangeStatus() {
        Scenario selected = requireSelected();
        if (selected == null) {
            return;
        }
        ChoiceDialog<ScenarioStatus> dialog = new ChoiceDialog<>(
                selected.getStatus(), List.of(ScenarioStatus.values()));
        dialog.setTitle("Изменение статуса");
        dialog.setHeaderText("Сценарий: " + selected.getName());
        dialog.setContentText("Новый статус:");
        dialog.showAndWait().ifPresent(status -> {
            manager.changeStatus(selected.getId(), status);
            refreshTable();
            log.info("В GUI сценарию №{} установлен статус {}", selected.getId(), status);
        });
    }

    /**
     * Запускает пошаговый прогон выделенного сценария:
     * для каждого шага показывается диалог с кнопками
     * «Пройден» и «Провален», затем итоговый результат.
     */
    private void onRun() {
        Scenario selected = requireSelected();
        if (selected == null) {
            return;
        }
        try {
            ru.course.scenariomanager.model.RunResult result =
                    runner.run(selected, this::askStepResult);
            String failedText = result.failedSteps().isEmpty() ? ""
                    : System.lineSeparator() + "Проваленные шаги: "
                    + result.failedSteps();
            showAlert(Alert.AlertType.INFORMATION, "Результат прогона",
                    result.summary(), failedText);
            if (result.isSuccessful()) {
                selected.changeStatus(ScenarioStatus.COMPLETED);
                refreshTable();
            }
            log.info("В GUI выполнен прогон {}: {}", selected.getName(), result.summary());
        } catch (ScenarioValidationException e) {
            log.warn("Ошибка прогона в GUI: {}", e.getMessage());
            showAlert(Alert.AlertType.WARNING, "Прогон невозможен", e.getMessage(), "");
        }
    }

    /**
     * Спрашивает пользователя о результате одного шага в диалоговом окне.
     * «Пройден» — кнопка по умолчанию (срабатывает по Enter).
     *
     * @param step шаг сценария
     * @return true, если пользователь ответил «Пройден»
     */
    private boolean askStepResult(Step step) {
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setTitle("Прогон сценария");
        alert.setHeaderText("Шаг: " + step.action());
        alert.setContentText("Ожидаемый результат: " + step.expectedResult());

        ButtonType passedButton =
                new ButtonType("Пройден", ButtonBar.ButtonData.OK_DONE);
        ButtonType failedButton = new ButtonType("Провален");
        alert.getButtonTypes().setAll(passedButton, failedButton);

        Optional<ButtonType> answer = alert.showAndWait();
        return answer.isPresent() && answer.get() == passedButton;
    }

    /**
     * Спрашивает подтверждение и удаляет выделенный сценарий.
     */
    private void onDelete() {
        Scenario selected = requireSelected();
        if (selected == null) {
            return;
        }
        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
        confirm.setTitle("Подтверждение");
        confirm.setHeaderText("Удалить сценарий «" + selected.getName() + "»?");
        confirm.showAndWait().ifPresent(button -> {
            if (button == ButtonType.OK) {
                manager.removeScenario(selected.getId());
                refreshTable();
                log.info("В GUI удалён сценарий №{}", selected.getId());
            }
        });
    }

    /**
     * Показывает сводную статистику по всем сценариям.
     */
    private void onStatistics() {
        ScenarioStatistics statistics = manager.getStatistics();
        showAlert(Alert.AlertType.INFORMATION, "Статистика",
                "Сводка по всем сценариям", statistics.asText());
    }

    /**
     * Сохраняет сценарии в XML-файл.
     */
    private void onSave() {
        try {
            storage.save(dataFile, manager.getAll());
            showAlert(Alert.AlertType.INFORMATION, "Сохранение",
                    "Данные сохранены в файл " + dataFile, "");
            log.info("В GUI данные сохранены в {}", dataFile);
        } catch (StorageException e) {
            log.error("Ошибка сохранения в GUI: {}", e.getMessage());
            showAlert(Alert.AlertType.ERROR, "Ошибка сохранения", e.getMessage(), "");
        }
    }

    /**
     * Загружает сценарии из XML-файла.
     */
    private void onLoad() {
        try {
            List<Scenario> loaded = storage.load(dataFile);
            manager.clear();
            manager.addAll(loaded);
            refreshTable();
            log.info("В GUI загружено {} сценариев", loaded.size());
        } catch (StorageException e) {
            log.error("Ошибка загрузки в GUI: {}", e.getMessage());
            showAlert(Alert.AlertType.ERROR, "Ошибка загрузки", e.getMessage(), "");
        }
    }

    /**
     * Возвращает выделенный в таблице сценарий либо показывает
     * предупреждение, если ничего не выделено.
     *
     * @return выделенный сценарий или null
     */
    private Scenario requireSelected() {
        Scenario selected = table.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showAlert(Alert.AlertType.WARNING, "Сценарий не выбран",
                    "Сначала выделите сценарий в таблице", "");
        }
        return selected;
    }

    /**
     * Показывает стандартное диалоговое окно с сообщением.
     *
     * @param type    тип окна (информация, предупреждение, ошибка)
     * @param title   заголовок окна
     * @param header  текст заголовка сообщения
     * @param content текст сообщения
     */
    private void showAlert(Alert.AlertType type, String title,
                           String header, String content) {
        Alert alert = new Alert(type);
        alert.setTitle(title);
        alert.setHeaderText(header);
        alert.setContentText(content);
        alert.showAndWait();
    }
}
