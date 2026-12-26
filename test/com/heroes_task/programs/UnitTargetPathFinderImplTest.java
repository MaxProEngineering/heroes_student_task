package com.heroes_task.programs; // Объявление пакета для модульных и нагрузочных тестов

import com.battle.heroes.army.Unit; // Импорт класса юнита из игровой библиотеки
import com.battle.heroes.army.programs.Edge; // Импорт класса координаты клетки пути из игровой библиотеки
import org.junit.jupiter.api.BeforeEach; // Импорт аннотации инициализации перед каждым тестом
import org.junit.jupiter.api.DisplayName; // Импорт аннотации для читаемого названия теста
import org.junit.jupiter.api.Test; // Импорт аннотации тестового метода JUnit 5

import java.util.ArrayList; // Импорт реализации динамического списка
import java.util.Arrays; // Импорт утилиты для быстрого создания списков
import java.util.Collections; // Импорт утилиты для создания пустых и одноэлементных списков
import java.util.HashMap; // Импорт реализации карты бонусов юнита
import java.util.List; // Импорт интерфейса списка

import static org.junit.jupiter.api.Assertions.assertEquals; // Импорт проверки равенства значений
import static org.junit.jupiter.api.Assertions.assertFalse; // Импорт проверки ложности условия
import static org.junit.jupiter.api.Assertions.assertTrue; // Импорт проверки истинности условия

// Класс модульного и нагрузочного тестирования алгоритма поиска пути A* UnitTargetPathFinderImpl
@DisplayName("3. Поиск кратчайшего пути A* (UnitTargetPathFinderImpl)")
public class UnitTargetPathFinderImplTest {

    // Поле тестируемого экземпляра алгоритма поиска пути
    private UnitTargetPathFinderImpl pathFinder;

    // Метод подготовки свежего экземпляра алгоритма перед каждым тестом
    @BeforeEach
    // Инициализация тестируемого объекта перед запуском очередного тестового сценария
    void setUp() {
        // Создание нового экземпляра UnitTargetPathFinderImpl
        pathFinder = new UnitTargetPathFinderImpl();
    }

    // Вспомогательный метод создания юнита с заданными координатами и статусом жизни
    private Unit createUnit(String name, int x, int y, boolean isAlive) {
        // Создание экземпляра юнита с базовыми характеристиками и указанными координатами
        Unit unit = new Unit(name, "Warrior", 100, 20, 50, "melee", new HashMap<>(), new HashMap<>(), x, y);
        // Установка флага жизни юнита (жив или погиб)
        unit.setAlive(isAlive);
        // Возврат подготовленного экземпляра юнита
        return unit;
    }

    // Тест проверки кратчайшего диагонального пути на свободном поле без препятствий
    @Test
    // Установка развёрнутого человекочитаемого описания теста для отчёта
    @DisplayName("При отсутствии препятствий между атакующим юнитом и целью алгоритм выбирает кратчайший диагональный маршрут минимальной длины. Возвращаемая последовательность координат строго начинается с позиции атакующего и завершается в клетке цели.")
    // Проверка совпадения примера из ТЗ: от (1, 2) до (0, 0) за 3 точки
    void testShortestDiagonalPathOnEmptyField() {
        // Создание атакующего юнита в точке (1, 2)
        Unit attacker = createUnit("Attacker", 1, 2, true);
        // Создание целевого юнита в точке (0, 0)
        Unit target = createUnit("Target", 0, 0, true);

        // Запуск поиска кратчайшего пути при отсутствии посторонних препятствий
        List<Edge> path = pathFinder.getTargetPath(attacker, target, Arrays.asList(attacker, target));

        // Проверка точной длины маршрута: [(1, 2), (0, 1), (0, 0)] -> 3 точки
        assertEquals(3, path.size());
        // Проверка совпадения первой точки пути со стартовой координатой атакующего (1, 2)
        assertTrue(path.get(0).getX() == 1 && path.get(0).getY() == 2);
        // Проверка совпадения последней точки пути с координатой цели (0, 0)
        assertTrue(path.get(2).getX() == 0 && path.get(2).getY() == 0);
    }

    // Тест проверки обхода живого препятствия и прохождения сквозь мёртвого юнита
    @Test
    // Установка развёрнутого человекочитаемого описания теста для отчёта
    @DisplayName("Проверка корректной фильтрации препятствий при расчёте траектории движения: живые отряды блокируют прямой путь и заставляют юнита обойти их по соседним клеткам. Погибшие юниты больше не занимают пространство на поле и не мешают выбору наиболее короткого маршрута.")
    // Проверка обхода живых юнитов и игнорирования погибших юнитов
    void testPathAroundLiveObstacleAndThroughDeadUnit() {
        // Создание атакующего юнита в точке (0, 0)
        Unit attacker = createUnit("Attacker", 0, 0, true);
        // Создание живого юнита-препятствия в клетке (1, 0) на прямом пути
        Unit liveObstacle = createUnit("Wall", 1, 0, true);
        // Создание погибшего юнита в клетке (1, 1) (через него можно проходить)
        Unit deadUnit = createUnit("Corpse", 1, 1, false);
        // Создание целевого юнита в точке (2, 0)
        Unit target = createUnit("Target", 2, 0, true);

        // Запуск поиска пути с учётом всех юнитов на поле
        List<Edge> path = pathFinder.getTargetPath(
                // Передача атакующего юнита
                attacker,
                // Передача целевого юнита
                target,
                // Передача списка всех юнитов на игровом поле
                Arrays.asList(attacker, liveObstacle, deadUnit, target)
        );

        // Проверка того, что маршрут найден и состоит из 3 точек: (0,0) -> (1,1) -> (2,0)
        assertEquals(3, path.size());
        // Проверка того, что ни одна точка маршрута не проходит через живое препятствие (1, 0)
        assertFalse(path.stream().anyMatch(e -> e.getX() == 1 && e.getY() == 0));
        // Проверка того, что путь прошёл через клетку погибшего юнита (1, 1)
        assertTrue(path.stream().anyMatch(e -> e.getX() == 1 && e.getY() == 1));
    }
    // Тест проверки возврата пустого списка при полном окружении цели препятствиями
    @Test
    // Установка развёрнутого человекочитаемого описания теста для отчёта
    @DisplayName("Проверка сценария полной изоляции выбранной цели: когда все прилегающие к противнику клетки заняты живыми бойцами и свободного прохода нет, маршрут построить нельзя. В этом случае метод возвращает пустую последовательность координат, сигнализируя движку боя об отсутствии пути.")
    // Проверка ситуации, когда цель полностью заблокирована со всех 8 сторон
    void testUnreachableTargetReturnsEmptyList() {
        // Создание атакующего юнита в точке (0, 0)
        Unit attacker = createUnit("Attacker", 0, 0, true);
        // Создание целевого юнита в угловой клетке (26, 20)
        Unit target = createUnit("Target", 26, 20, true);

        // Создание трёх живых препятствий, полностью запирающих цель в углу (26, 20)
        Unit block1 = createUnit("B1", 25, 20, true);
        // Создание второго блокирующего юнита по диагонали от угла
        Unit block2 = createUnit("B2", 25, 19, true);
        // Создание третьего блокирующего юнита сверху от угла
        Unit block3 = createUnit("B3", 26, 19, true);

        // Формирование полного списка юнитов на поле
        List<Unit> allUnits = Arrays.asList(attacker, target, block1, block2, block3);
        // Запуск поиска пути до полностью заблокированной цели
        List<Edge> path = pathFinder.getTargetPath(attacker, target, allUnits);

        // Проверка того, что возвращён пустой список, так как подойти к цели невозможно
        assertTrue(path.isEmpty());
    }

    // Тест проверки граничных случаев: null-юниты, выход за границы 27x21 и старт == цель
    @Test
    // Установка развёрнутого человекочитаемого описания теста для отчёта
    @DisplayName("Алгоритм надёжно защищён от неинициализированных ссылок (null) и выхода координат за границы карты 27×21, предотвращая ошибки выхода за пределы массива. При совпадении позиций атакующего и цели: поиск завершается мгновенно и возвращает список из одной исходной координаты.")
    // Проверка защитных условий валидации координат и входных ссылок
    void testGetTargetPathBoundaryAndNullCases() {
        // Создание валидного юнита в точке (5, 5)
        Unit validUnit = createUnit("Valid", 5, 5, true);
        // Создание юнита с координатами за пределами игрового поля 27x21
        Unit outOfBoundsUnit = createUnit("Out", 30, 25, true);

        // Проверка возврата пустого пути при передаче null вместо атакующего или цели
        assertTrue(pathFinder.getTargetPath(null, validUnit, Collections.emptyList()).isEmpty());
        // Проверка возврата пустого пути при передаче null вместо цели
        assertTrue(pathFinder.getTargetPath(validUnit, null, Collections.emptyList()).isEmpty());
        // Проверка возврата пустого пути при выходе координат за пределы поля 27x21
        assertTrue(pathFinder.getTargetPath(validUnit, outOfBoundsUnit, Collections.emptyList()).isEmpty());

        // Проверка вырожденного случая, когда атакующий и цель находятся в одной клетке (5, 5)
        List<Edge> sameCellPath = pathFinder.getTargetPath(validUnit, validUnit, Collections.singletonList(validUnit));
        // Проверка того, что путь состоит из единственной стартовой клетки
        assertEquals(1, sameCellPath.size());
        // Проверка совпадения координат единственной точки пути с позицией юнита (5, 5)
        assertTrue(sameCellPath.get(0).getX() == 5 && sameCellPath.get(0).getY() == 5);
    }
    // Нагрузочный тест для оценки производительности алгоритма A* на 1 000 вызовах
    @Test
    // Установка развёрнутого человекочитаемого описания теста для отчёта
    @DisplayName("Проверка производительности и отсутствия деградации при многократном поиске обходного пути на всю ширину боевой сетки (1 000 вызовов подряд). Алгоритм стабильно находит оптимальную траекторию в обход преграды и укладывается в жёсткий лимит времени менее 500 мс.")
    // Проверка времени выполнения 1 000 поисков пути через всё поле с препятствиями
    void testGetTargetPathLoadPerformance() {
        // Создание атакующего юнита в левом нижнем углу поля (0, 0)
        Unit attacker = createUnit("Attacker", 0, 0, true);
        // Создание целевого юнита в правом верхнем углу поля (26, 20)
        Unit target = createUnit("Target", 26, 20, true);

        // Формирование списка юнитов, включающего вертикальную стену препятствий по центру поля (X=13, Y=0..18)
        List<Unit> fieldUnits = new ArrayList<>();
        // Добавление атакующего юнита в общий список
        fieldUnits.add(attacker);
        // Добавление целевого юнита в общий список
        fieldUnits.add(target);
        // Добавление 19 живых юнитов-препятствий по столбцу X=13 (оставляя проход только внизу на Y=19..20)
        for (int y = 0; y < 19; y++) {
            // Добавление очередного препятствия в стену
            fieldUnits.add(createUnit("Wall_" + y, 13, y, true));
        }

        // Фиксация времени начала серии из 1 000 поисков пути в наносекундах
        long startTime = System.nanoTime();
        // Выполнение 1 000 последовательных вызовов алгоритма A* через всё поле с препятствием
        for (int i = 0; i < 1_000; i++) {
            // Вычисление обходного пути от (0, 0) до (26, 20)
            List<Edge> path = pathFinder.getTargetPath(attacker, target, fieldUnits);
            // Проверка того, что маршрут успешно найден на каждой итерации
            assertFalse(path.isEmpty());
        }
        // Вычисление суммарного затраченного времени в миллисекундах
        long elapsedMs = (System.nanoTime() - startTime) / 1_000_000;

        // Проверка соблюдения порога времени выполнения менее 500 мс для 1 000 поисков пути
        assertTrue(elapsedMs < 500, "Слишком долгое выполнение 1000 поисков пути: " + elapsedMs + " мс");
    }
}