package ru.course.scenariomanager.storage;

import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.Node;
import org.w3c.dom.NodeList;
import ru.course.scenariomanager.exception.StorageException;
import ru.course.scenariomanager.model.Scenario;
import ru.course.scenariomanager.model.ScenarioStatus;
import ru.course.scenariomanager.model.Step;

import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;
import javax.xml.parsers.ParserConfigurationException;
import javax.xml.transform.OutputKeys;
import javax.xml.transform.Transformer;
import javax.xml.transform.TransformerException;
import javax.xml.transform.TransformerFactory;
import javax.xml.transform.dom.DOMSource;
import javax.xml.transform.stream.StreamResult;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * XML-хранилище сценариев: сохраняет список сценариев в XML-файл
 * и загружает его обратно в память.
 *
 * <p>Используются только встроенные средства JDK (модуль {@code java.xml}:
 * DOM-парсер и трансформатор), поэтому дополнительные сторонние библиотеки
 * для хранения данных не требуются — приложение остаётся в рамках «базовой Java».</p>
 *
 * <p>Формат файла:</p>
 * <pre>{@code
 * <scenarios>
 *   <scenario id="1" name="..." description="..." category="..."
 *             status="DRAFT" created="2026-12-13">
 *     <step action="..." expected="..." duration="10"/>
 *   </scenario>
 * </scenarios>
 * }</pre>
 */
public class XmlScenarioStorage {

    /**
     * Сохраняет список сценариев в XML-файл.
     *
     * @param file      путь к файлу, например scenarios.xml
     * @param scenarios список сценариев для сохранения
     * @throws StorageException если файл недоступен для записи
     *                           или произошла ошибка сериализации
     */
    public void save(Path file, List<Scenario> scenarios) throws StorageException {
        try {
            Document document = createDocument();
            Element root = document.createElement("scenarios");
            document.appendChild(root);

            for (Scenario scenario : scenarios) {
                root.appendChild(createScenarioElement(document, scenario));
            }
            writeDocumentToFile(document, file);
        } catch (ParserConfigurationException | TransformerException e) {
            throw new StorageException(
                    "Не удалось сформировать XML-документ: " + e.getMessage(), e);
        } catch (IOException e) {
            throw new StorageException(
                    "Не удалось записать файл " + file + ": " + e.getMessage(), e);
        }
    }

    /**
     * Загружает список сценариев из XML-файла.
     *
     * @param file путь к файлу с сохранёнными данными
     * @return список сценариев из файла (возможно, пустой)
     * @throws StorageException если файл не найден, повреждён
     *                           или содержит недопустимые данные
     */
    public List<Scenario> load(Path file) throws StorageException {
        if (!Files.exists(file)) {
            throw new StorageException("Файл " + file + " не найден");
        }
        try {
            Document document = parseFile(file);
            Element root = document.getDocumentElement();

            List<Scenario> result = new ArrayList<>();
            NodeList scenarioNodes = root.getElementsByTagName("scenario");
            for (int i = 0; i < scenarioNodes.getLength(); i++) {
                Node node = scenarioNodes.item(i);
                if (node instanceof Element element) {
                    result.add(parseScenario(element));
                }
            }
            return result;
        } catch (IOException | org.xml.sax.SAXException e) {
            throw new StorageException(
                    "Не удалось прочитать файл " + file + ": " + e.getMessage(), e);
        } catch (IllegalArgumentException e) {
            throw new StorageException(
                    "Файл " + file + " содержит некорректные данные: " + e.getMessage(), e);
        } catch (ParserConfigurationException e) {
            throw new StorageException(
                    "Ошибка конфигурации XML-парсера: " + e.getMessage(), e);
        }
    }

    /**
     * Создаёт пустой XML-документ для записи.
     *
     * @return новый документ
     * @throws ParserConfigurationException если парсер недоступен
     */
    private Document createDocument() throws ParserConfigurationException {
        DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
        DocumentBuilder builder = factory.newDocumentBuilder();
        return builder.newDocument();
    }

    /**
     * Формирует XML-элемент одного сценария со всеми его шагами.
     *
     * @param document документ-владелец
     * @param scenario сохраняемый сценарий
     * @return готовый XML-элемент «scenario»
     */
    private Element createScenarioElement(Document document, Scenario scenario) {
        Element element = document.createElement("scenario");
        element.setAttribute("id", String.valueOf(scenario.getId()));
        element.setAttribute("name", scenario.getName());
        element.setAttribute("description", scenario.getDescription());
        element.setAttribute("category", scenario.getCategory());
        element.setAttribute("status", scenario.getStatus().name());
        element.setAttribute("created", scenario.getCreatedDate().toString());

        for (Step step : scenario.getSteps()) {
            Element stepElement = document.createElement("step");
            stepElement.setAttribute("action", step.action());
            stepElement.setAttribute("expected", step.expectedResult());
            stepElement.setAttribute("duration", String.valueOf(step.durationSec()));
            element.appendChild(stepElement);
        }
        return element;
    }

    /**
     * Записывает документ в файл с отступами и кодировкой UTF-8.
     *
     * @param document документ для записи
     * @param file     целевой файл
     * @throws TransformerException при ошибке сериализации
     * @throws IOException          при ошибке записи на диск
     */
    private void writeDocumentToFile(Document document, Path file)
            throws TransformerException, IOException {
        TransformerFactory factory = TransformerFactory.newInstance();
        Transformer transformer = factory.newTransformer();
        transformer.setOutputProperty(OutputKeys.INDENT, "yes");
        transformer.setOutputProperty(OutputKeys.ENCODING, "UTF-8");

        try (var out = Files.newBufferedWriter(file, StandardCharsets.UTF_8)) {
            transformer.transform(new DOMSource(document), new StreamResult(out));
        }
    }

    /**
     * Разбирает XML-файл в объект документа.
     *
     * @param file читаемый файл
     * @return разобранный документ
     * @throws ParserConfigurationException при ошибке конфигурации парсера
     * @throws IOException                  при ошибке чтения
     * @throws org.xml.sax.SAXException     при синтаксической ошибке XML
     */
    private Document parseFile(Path file)
            throws ParserConfigurationException, IOException, org.xml.sax.SAXException {
        DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
        DocumentBuilder builder = factory.newDocumentBuilder();
        return builder.parse(file.toFile());
    }

    /**
     * Восстанавливает сценарий из XML-элемента.
     *
     * @param element элемент «scenario»
     * @return сценарий с шагами
     */
    private Scenario parseScenario(Element element) {
        int id = Integer.parseInt(element.getAttribute("id"));
        String name = element.getAttribute("name");
        String description = element.getAttribute("description");
        String category = element.getAttribute("category");
        ScenarioStatus status = ScenarioStatus.valueOf(element.getAttribute("status"));
        LocalDate created = LocalDate.parse(element.getAttribute("created"));

        List<Step> steps = new ArrayList<>();
        NodeList stepNodes = element.getElementsByTagName("step");
        for (int i = 0; i < stepNodes.getLength(); i++) {
            if (stepNodes.item(i) instanceof Element stepElement) {
                steps.add(new Step(
                        stepElement.getAttribute("action"),
                        stepElement.getAttribute("expected"),
                        Integer.parseInt(stepElement.getAttribute("duration"))));
            }
        }
        return new Scenario(id, name, description, category, status, created, steps);
    }
}
