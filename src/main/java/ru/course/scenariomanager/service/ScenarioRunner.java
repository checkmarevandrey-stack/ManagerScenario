package ru.course.scenariomanager.service;

import ru.course.scenariomanager.exception.ScenarioValidationException;
import ru.course.scenariomanager.model.RunResult;
import ru.course.scenariomanager.model.Scenario;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * Исполнитель прогонов: проводит все шаги сценария через проверяющего
 * {@link StepChecker} и собирает итоговый результат {@link RunResult}.
 *
 * <p>Класс переиспользуется консольным и графическим интерфейсами:
 * сам он не общается с пользователем, а получает готовую функцию
 * проверки шага.</p>
 */
public class ScenarioRunner {

    /**
     * Прогоняет сценарий: каждый шаг передаётся проверяющему, после чего
     * шаги автоматически распределяются на пройденные и проваленные
     * с помощью сборщика {@code Collectors.partitioningBy}.
     *
     * @param scenario сценарий для прогона
     * @param checker  функция проверки одного шага
     * @return результат прогона с количеством пройденных шагов
     * @throws ScenarioValidationException если у сценария нет шагов —
     *         прогонять пустой сценарий бессмысленно
     */
    public RunResult run(Scenario scenario, StepChecker checker) {
        if (scenario == null) {
            throw new ScenarioValidationException("Сценарий не выбран");
        }
        if (scenario.getSteps().isEmpty()) {
            throw new ScenarioValidationException(
                    "Сценарий «" + scenario.getName() + "» не содержит шагов");
        }

        Map<Boolean, List<ru.course.scenariomanager.model.Step>> partitioned =
                scenario.getSteps().stream()
                        .collect(Collectors.partitioningBy(checker::isPassed));

        return new RunResult(scenario.getId(), scenario.getName(),
                partitioned.get(true).size(), partitioned.get(false));
    }
}
