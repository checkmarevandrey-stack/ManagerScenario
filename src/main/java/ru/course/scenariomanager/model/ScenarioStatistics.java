package ru.course.scenariomanager.model;

import java.util.Map;

/**
 * Сводная статистика по всем сценариям в приложении.
 *
 * <p>Результат агрегирования вычисляется за один проход по коллекции
 * с помощью Stream API и затем отображается пользователю.</p>
 *
 * @param scenarioCount          общее количество сценариев
 * @param stepCount              общее количество шагов во всех сценариях
 * @param averageStepsPerScenario среднее число шагов на один сценарий
 * @param byCategory             количество сценариев по категориям
 * @param totalDurationSec       суммарная длительность всех шагов, в секундах
 */
public record ScenarioStatistics(int scenarioCount,
                                 int stepCount,
                                 double averageStepsPerScenario,
                                 Map<String, Long> byCategory,
                                 int totalDurationSec) {

    /**
     * Формирует текстовый отчёт по статистике для вывода пользователю.
     *
     * @return многострочная строка со всеми показателями
     */
    public String asText() {
        StringBuilder text = new StringBuilder();
        text.append("Всего сценариев: ").append(scenarioCount).append(System.lineSeparator());
        text.append("Всего шагов: ").append(stepCount).append(System.lineSeparator());
        text.append(String.format("Среднее число шагов на сценарий: %.1f%s",
                averageStepsPerScenario, System.lineSeparator()));
        text.append("Сценариев по категориям:").append(System.lineSeparator());
        byCategory.forEach((category, count) ->
                text.append("  - ").append(category).append(": ").append(count)
                        .append(System.lineSeparator()));
        text.append("Суммарная длительность всех шагов: ")
                .append(totalDurationSec).append(" c");
        return text.toString();
    }
}
