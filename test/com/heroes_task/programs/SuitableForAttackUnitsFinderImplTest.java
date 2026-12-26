package com.heroes_task.programs; // Объявление пакета для модульных и нагрузочных тестов

import com.battle.heroes.army.Unit; // Импорт класса юнита из игровой библиотеки
import org.junit.jupiter.api.BeforeEach; // Импорт аннотации инициализации перед каждым тестом
import org.junit.jupiter.api.DisplayName; // Импорт аннотации для читаемого названия теста
import org.junit.jupiter.api.Test; // Импорт аннотации тестового метода JUnit 5

import java.util.ArrayList; // Импорт реализации динамического списка
import java.util.Arrays; // Импорт утилиты для быстрого создания списков
import java.util.Collections; // Импорт утилиты для создания списков из одного элемента
import java.util.HashMap; // Импорт реализации карты бонусов юнита
import java.util.List; // Импорт интерфейса списка

import static org.junit.jupiter.api.Assertions.assertEquals; // Импорт проверки равенства значений
import static org.junit.jupiter.api.Assertions.assertFalse; // Импорт проверки ложности условия
import static org.junit.jupiter.api.Assertions.assertTrue; // Импорт проверки истинности условия

// Класс модульного и нагрузочного тестирования поиска целей SuitableForAttackUnitsFinderImpl
@DisplayName("2. Поиск доступных для атаки целей (SuitableForAttackUnitsFinderImpl)")
public class SuitableForAttackUnitsFinderImplTest {

    // Поле тестируемого экземпляра поисковика доступных целей
    private SuitableForAttackUnitsFinderImpl finder;

    // Метод подготовки свежего экземпляра поисковика перед каждым тестом
    @BeforeEach
    // Инициализация тестируемого объекта перед запуском очередного тестового сценария
    void setUp() {
        // Создание нового экземпляра SuitableForAttackUnitsFinderImpl
        finder = new SuitableForAttackUnitsFinderImpl();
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

    // Тест проверки отбора целей при атаке левой армии компьютера (isLeftArmyTarget = true)
    @Test
    // Установка развёрнутого человекочитаемого описания теста для отчёта
    @DisplayName("При атаке левой армии компьютера (X: 0..2) алгоритм отбирает только юнитов, перед которыми справа (X + 1) нет живого союзника. Бойцы в тылу, прикрытые впереди стоящими отрядами по горизонтали, исключаются из списка целей.")
    // Проверка фильтрации прикрытых и открытых целей в левой армии (координаты X: 0..2)
    void testGetSuitableUnitsForLeftArmyTarget() {
        // Создание тылового юнита в ряду 0 на X=0 (прикрыт справа юнитом на X=1)
        Unit blockedRow0 = createUnit("C_0_0", 0, 0, true);
        // Создание переднего юнита в ряду 0 на X=1 (открыт для атаки)
        Unit openRow0 = createUnit("C_1_0", 1, 0, true);

        // Создание изолированного тылового юнита в ряду 1 на X=0 (клетка X=1 пуста, поэтому открыт)
        Unit isolatedBackRow1 = createUnit("C_0_1", 0, 1, true);
        // Создание переднего юнита в ряду 1 на X=2 (открыт для атаки)
        Unit frontRow1 = createUnit("C_2_1", 2, 1, true);

        // Формирование двумерного списка рядов левой армии компьютера
        List<List<Unit>> unitsByRow = Arrays.asList(
                // Первый ряд с прикрытым и открытым юнитами
                Arrays.asList(blockedRow0, openRow0),
                // Второй ряд с разрывом в построении на X=1
                Arrays.asList(isolatedBackRow1, frontRow1),
                // Пустой третий ряд
                Collections.emptyList()
        );

        // Вызов метода поиска доступных целей для атаки на левую армию (isLeftArmyTarget = true)
        List<Unit> result = finder.getSuitableUnits(unitsByRow, true);

        // Проверка того, что найдены ровно 3 открытых юнита
        assertEquals(3, result.size());
        // Проверка наличия переднего юнита первого ряда в результате
        assertTrue(result.contains(openRow0));
        // Проверка наличия изолированного тылового юнита второго ряда (перед ним пустая клетка X=1)
        assertTrue(result.contains(isolatedBackRow1));
        // Проверка наличия переднего юнита второго ряда в результате
        assertTrue(result.contains(frontRow1));
        // Проверка того, что прикрытый юнит первого ряда не попал в список целей
        assertFalse(result.contains(blockedRow0));
    }

    // Тест проверки отбора целей при атаке правой армии игрока (isLeftArmyTarget = false)
    @Test
    // Установка развёрнутого человекочитаемого описания теста для отчёта
    @DisplayName("При атаке правой армии игрока (X: 24..26) алгоритм выбирает только бойцов, перед которыми слева (X - 1) отсутствует живой союзник. Прикрытые с левого фланга юниты второго и третьего эшелонов исключаются из списка целей.")
    // Проверка фильтрации прикрытых и открытых целей в правой армии (координаты X: 24..26)
    void testGetSuitableUnitsForRightArmyTarget() {
        // Создание переднего юнита правой армии на X=24 (открыт слева, так как X=23 пуста)
        Unit frontPlayer = createUnit("P_24_0", 24, 0, true);
        // Создание второго юнита правой армии на X=25 (прикрыт слева юнитом на X=24)
        Unit middlePlayer = createUnit("P_25_0", 25, 0, true);
        // Создание тылового юнита правой армии на X=26 (прикрыт слева юнитом на X=25)
        Unit backPlayer = createUnit("P_26_0", 26, 0, true);

        // Формирование списка из одного плотно заполненного ряда правой армии
        List<List<Unit>> unitsByRow = Collections.singletonList(
                // Ряд из трёх стоящих подряд юнитов (24, 25, 26)
                Arrays.asList(frontPlayer, middlePlayer, backPlayer)
        );

        // Вызов метода поиска доступных целей для атаки на правую армию (isLeftArmyTarget = false)
        List<Unit> result = finder.getSuitableUnits(unitsByRow, false);

        // Проверка того, что доступен для атаки только один самый левый юнит на X=24
        assertEquals(1, result.size());
        // Проверка того, что найденный юнит находится на координате X=24
        assertEquals(frontPlayer, result.get(0));
    }
    // Тест проверки того, что мёртвый союзник не прикрывает стоящего за ним юнита
    @Test
    // Установка развёрнутого человекочитаемого описания теста для отчёта
    @DisplayName("Погибший юнит (isAlive = false) перестаёт служить прикрытием для стоящего за ним в том же ряду живого союзника. Алгоритм игнорирует мёртвые отряды при проверке соседних клеток по горизонтали и открывает тылового бойца для атаки.")
    // Проверка игнорирования погибших юнитов при определении прикрытия
    void testDeadAllyDoesNotBlockTarget() {
        // Создание живого тылового юнита левой армии на X=0
        Unit aliveBack = createUnit("C_0_0", 0, 0, true);
        // Создание погибшего переднего юнита левой армии на X=1
        Unit deadFront = createUnit("C_1_0", 1, 0, false);

        // Формирование ряда из одного живого и одного погибшего юнита
        List<List<Unit>> unitsByRow = Collections.singletonList(Arrays.asList(aliveBack, deadFront));
        // Вызов метода поиска доступных целей для левой армии
        List<Unit> result = finder.getSuitableUnits(unitsByRow, true);

        // Проверка того, что найден ровно один живой открытый юнит
        assertEquals(1, result.size());
        // Проверка того, что живой тыловой юнит стал доступен для атаки после гибели переднего
        assertEquals(aliveBack, result.get(0));
    }

    // Тест проверки того, что соседи по вертикали и диагонали не защищают юнит от атаки
    @Test
    // Установка развёрнутого человекочитаемого описания теста для отчёта
    @DisplayName("Проверка строгой локализации правила прикрытия по строкам боевой сетки: наличие союзных отрядов сверху, снизу или по диагонали в соседних рядах не закрывает юнит от противника. Целевой боец признаётся доступным для атаки при условии, что перед ним в его собственном ряду нет живого союзника.")
    // Проверка отсутствия блокировки цели юнитами из соседних рядов по вертикали и диагонали
    void testVerticalAndDiagonalAlliesDoNotBlockTarget() {
        // Создание целевого юнита в ряду 0 на X=0
        Unit targetRow0 = createUnit("C_0_0", 0, 0, true);
        // Создание союзника строго по вертикали в ряду 1 на X=0 (не должен блокировать targetRow0)
        Unit verticalAllyRow1 = createUnit("C_0_1", 0, 1, true);
        // Создание союзника по диагонали в ряду 1 на X=1 (не должен блокировать targetRow0, но блокирует verticalAllyRow1)
        Unit diagonalAllyRow1 = createUnit("C_1_1", 1, 1, true);

        // Формирование двумерного списка из двух рядов левой армии
        List<List<Unit>> unitsByRow = Arrays.asList(
                // Первый ряд с целевым юнитом на X=0 (клетка X=1 в этом ряду пуста)
                Collections.singletonList(targetRow0),
                // Второй ряд с юнитами на X=0 и X=1
                Arrays.asList(verticalAllyRow1, diagonalAllyRow1)
        );

        // Вызов метода поиска доступных целей для левой армии (isLeftArmyTarget = true)
        List<Unit> result = finder.getSuitableUnits(unitsByRow, true);

        // Проверка того, что найдены ровно 2 открытые цели (targetRow0 и diagonalAllyRow1)
        assertEquals(2, result.size());
        // Проверка того, что targetRow0 не защищён ни вертикальным (0,1), ни диагональным (1,1) союзником
        assertTrue(result.contains(targetRow0));
        // Проверка того, что передний юнит второго ряда (1,1) также открыт для атаки
        assertTrue(result.contains(diagonalAllyRow1));
        // Проверка того, что только verticalAllyRow1 (0,1) защищён по горизонтали соседом (1,1) в том же ряду
        assertFalse(result.contains(verticalAllyRow1));
    }

    // Тест проверки граничных случаев: все ряды пусты или все юниты мертвы
    @Test
    // Установка развёрнутого человекочитаемого описания теста для отчёта
    @DisplayName("Если на поле не осталось ни одного живого противника или ряды противника изначально не заполнены, алгоритм безопасно возвращает пустой список. Выполнение проходит без ошибок и не требует дополнительных проверок со стороны вызывающего модуля боя.")
    // Проверка возврата пустого списка при отсутствии живых целей
    void testEmptyAndAllDeadScenarios() {
        // Проверка вызова метода для полностью пустого списка рядов
        assertTrue(finder.getSuitableUnits(Collections.emptyList(), true).isEmpty());

        // Создание списка рядов, в котором присутствуют только погибшие юниты
        List<List<Unit>> allDeadRows = Collections.singletonList(
                // Ряд из двух погибших юнитов
                Arrays.asList(createUnit("Dead1", 0, 0, false), createUnit("Dead2", 1, 0, false))
        );
        // Проверка того, что ни один погибший юнит не попал в итоговый список целей
        assertTrue(finder.getSuitableUnits(allDeadRows, false).isEmpty());
    }

        // Тест проверки защитной обработки null-списка рядов и null-элементов внутри рядов
    @Test
    // Установка развёрнутого человекочитаемого описания теста для отчёта
    @DisplayName("Проверка защитных механизмов при неполных или повреждённых входных данных: отсутствие списка рядов (null) и пустые ссылки вместо отдельных рядов корректно обрабатываются на входе. Алгоритм штатно завершает проверку без исключений и возвращает пустую коллекцию целей.")
    // Проверка отсутствия исключений при передаче null вместо списка или отдельного ряда
    void testGetSuitableUnitsNullProtection() {
        // Проверка вызова метода с null вместо двумерного списка рядов
        assertTrue(finder.getSuitableUnits(null, true).isEmpty());

        // Создание списка рядов, содержащего null-элемент вместо одного из рядов
        List<List<Unit>> rowsWithNull = Arrays.asList(null, Collections.emptyList());
        // Проверка безопасной обработки списка с внутренним null-рядом
        assertTrue(finder.getSuitableUnits(rowsWithNull, false).isEmpty());
    }

    // Нагрузочный тест для проверки линейной сложности O(n) на большом числе юнитов
    @Test
    // Установка развёрнутого человекочитаемого описания теста для отчёта
    @DisplayName("При масштабировании армии противника до 30 000 юнитов алгоритм безошибочно определяет все незащищённые цели за один линейный проход по каждому ряду. Время выполнения укладывается в порог 300 мс, что исключает задержки в расчётах боевого цикла.")
    // Проверка скорости обработки 30 000 юнитов в трёх рядах
    void testGetSuitableUnitsLoadPerformance() {
        // Создание списка из трёх больших рядов (по 10 000 юнитов в каждом ряду)
        List<List<Unit>> largeRows = new ArrayList<>(3);
        // Заполнение трёх рядов плотно стоящими юнитами
        for (int row = 0; row < 3; row++) {
            // Создание списка для одного ряда на 10 000 юнитов
            List<Unit> currentRow = new ArrayList<>(10_000);
            // Добавление 10 000 юнитов подряд по координате X от 0 до 9 999
            for (int x = 0; x < 10_000; x++) {
                // Добавление очередного живого юнита в ряд
                currentRow.add(createUnit("U_" + x + "_" + row, x, row, true));
            }
            // Добавление сформированного ряда в общий список
            largeRows.add(currentRow);
        }

        // Фиксация времени начала поиска целей в наносекундах
        long startTime = System.nanoTime();
        // Запуск поиска открытых целей для левой армии (открыты только последние юниты каждого ряда на X=9999)
        List<Unit> suitable = finder.getSuitableUnits(largeRows, true);
        // Вычисление затраченного времени в миллисекундах
        long elapsedMs = (System.nanoTime() - startTime) / 1_000_000;

        // Проверка того, что найдено ровно 3 открытых юнита (по одному крайнему в каждом ряду)
        assertEquals(3, suitable.size());
        // Проверка соблюдения порога времени выполнения менее 300 мс (асимптотика O(n))
        assertTrue(elapsedMs < 300, "Слишком долгое выполнение: " + elapsedMs + " мс");
    }
}
