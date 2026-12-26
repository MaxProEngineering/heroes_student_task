package com.heroes_task.programs; // Объявление пакета для модульных и нагрузочных тестов

import com.battle.heroes.army.Army; // Импорт класса армии из игровой библиотеки
import com.battle.heroes.army.Unit; // Импорт класса юнита из игровой библиотеки
import org.junit.jupiter.api.BeforeEach; // Импорт аннотации инициализации перед каждым тестом
import org.junit.jupiter.api.DisplayName; // Импорт аннотации для читаемого названия теста
import org.junit.jupiter.api.Test; // Импорт аннотации тестового метода JUnit 5

import java.util.ArrayList; // Импорт реализации динамического списка
import java.util.Arrays; // Импорт утилиты для быстрого создания списков
import java.util.Collections; // Импорт утилиты для создания пустых списков
import java.util.HashMap; // Импорт реализации карты бонусов юнита
import java.util.HashSet; // Импорт множества для проверки уникальности имён и координат
import java.util.List; // Импорт интерфейса списка
import java.util.Set; // Импорт интерфейса множества

import static org.junit.jupiter.api.Assertions.assertEquals; // Импорт проверки равенства значений
import static org.junit.jupiter.api.Assertions.assertNotNull; // Импорт проверки на ненулевую ссылку
import static org.junit.jupiter.api.Assertions.assertTrue; // Импорт проверки истинности условия

// Класс модульного и нагрузочного тестирования алгоритма GeneratePresetImpl
@DisplayName("1. Генерация армии компьютера (GeneratePresetImpl)")
public class GeneratePresetImplTest {

    // Поле тестируемого экземпляра генератора пресета армии
    private GeneratePresetImpl generator;

    // Метод подготовки свежего экземпляра генератора перед каждым тестом
    @BeforeEach
    // Инициализация тестируемого объекта перед запуском очередного тестового сценария
    void setUp() {
        // Создание нового экземпляра GeneratePresetImpl
        generator = new GeneratePresetImpl();
    }

    // Вспомогательный метод создания прототипа юнита с заданными характеристиками
    private Unit createPrototype(String name, String type, int health, int attack, int cost) {
        // Возврат нового объекта Unit с пустыми картами бонусов и начальными координатами
        return new Unit(name, type, health, attack, cost, "melee", new HashMap<>(), new HashMap<>(), 0, 0);
    }

    // Тест проверки соблюдения лимита в 11 юнитов одного типа и ограничения по очкам
    @Test
    // Установка развёрнутого человекочитаемого описания теста для отчёта
    @DisplayName("Проверка основных правил жадного подбора армии: первыми нанимаются отряды с наивысшим соотношением атаки и здоровья к цене, но не более 11 единиц одного типа, пока не исчерпан бюджет в 1500 очков. Каждый юнит получает индивидуальное имя формата «Тип Номер» без дубликатов и перерасхода средств.")
    // Проверка формирования оптимальной армии в рамках бюджета 1500 очков
    void testGenerateRespectsBudgetAndUnitTypeLimit() {
        // Формирование списка из четырёх стандартных прототипов юнитов
        List<Unit> prototypes = Arrays.asList(
                // Создание прототипа лучника (attack/cost = 0.50, health/cost = 1.25)
                createPrototype("Archer", "Archer", 50, 20, 40),
                // Создание прототипа мечника (attack/cost = 0.50, health/cost = 1.33)
                createPrototype("Swordsman", "Swordsman", 80, 30, 60),
                // Создание прототипа всадника (attack/cost = 0.45, health/cost = 1.20)
                createPrototype("Knight", "Knight", 120, 45, 100),
                // Создание прототипа копейщика (attack/cost = 0.40, health/cost = 1.40)
                createPrototype("Pikeman", "Pikeman", 70, 20, 50)
        );

        // Запуск генерации армии компьютера с максимальным бюджетом 1500 очков
        Army army = generator.generate(prototypes, 1500);

        // Проверка того, что возвращённый объект армии не равен null
        assertNotNull(army);
        // Проверка того, что суммарная стоимость армии не превышает лимит в 1500 очков
        assertTrue(army.getPoints() <= 1500);
        // Проверка точной ожидаемой стоимости: 11*60 (660) + 11*40 (440) + 4*100 (400) = 1500
        assertEquals(1500, army.getPoints());
        // Проверка общего количества нанятых юнитов (11 + 11 + 4 = 26)
        assertEquals(26, army.getUnits().size());

        // Множество для проверки уникальности сгенерированных имён всех юнитов
        Set<String> uniqueNames = new HashSet<>();
        // Счётчик количества мечников в итоговой армии
        int swordsmanCount = 0;
        // Счётчик количества лучников в итоговой армии
        int archerCount = 0;

        // Перебор всех юнитов в сформированной армии
        for (Unit unit : army.getUnits()) {
            // Проверка того, что имя каждого юнита уникально в пределах армии
            assertTrue(uniqueNames.add(unit.getName()));
            // Увеличение счётчика мечников при совпадении типа
            if ("Swordsman".equals(unit.getUnitType())) {
                // Инкремент счётчика мечников
                swordsmanCount++;
            }
            // Увеличение счётчика лучников при совпадении типа
            if ("Archer".equals(unit.getUnitType())) {
                // Инкремент счётчика лучников
                archerCount++;
            }
        }

        // Проверка строгого соблюдения ограничения максимум в 11 мечников
        assertEquals(11, swordsmanCount);
        // Проверка строгого соблюдения ограничения максимум в 11 лучников
        assertEquals(11, archerCount);
    }

    // Тест проверки сортировки по вторичному критерию health/cost при равном attack/cost
    @Test
    // Установка развёрнутого человекочитаемого описания теста для отчёта
    @DisplayName("При одинаковой удельной атаке (attack / cost) у нескольких типов войск генератор отдаёт приоритет более живучему юниту с наибольшим отношением здоровья к стоимости (health / cost). Бюджет армии расходуется на наиболее выносливые отряды при сохранении максимальной огневой мощи.")
    // Проверка выбора более живучего юнита при одинаковой эффективности атаки
    void testGenerateTieBreakerByHealthToCostRatio() {
        // Создание хрупкого юнита с атакой 10, ценой 10 (attack/cost = 1.0) и здоровьем 20 (health/cost = 2.0)
        Unit fragileUnit = createPrototype("Fragile", "Fragile", 20, 10, 10);
        // Создание живучего юнита с атакой 20, ценой 20 (attack/cost = 1.0) и здоровьем 100 (health/cost = 5.0)
        Unit tankUnit = createPrototype("Tank", "Tank", 100, 20, 20);

        // Запуск генерации армии на бюджет 220 очков (хватит ровно на 11 живучих юнитов)
        Army army = generator.generate(Arrays.asList(fragileUnit, tankUnit), 220);

        // Проверка того, что набрано ровно 11 юнитов
        assertEquals(11, army.getUnits().size());
        // Проверка того, что все 11 юнитов принадлежат к более живучему типу Tank
        assertTrue(army.getUnits().stream().allMatch(u -> "Tank".equals(u.getUnitType())));
        // Проверка того, что потрачены все 220 очков бюджета
        assertEquals(220, army.getPoints());
    }
    // Тест проверки граничных случаев: пустой список базовых типов юнитов и недостаточный бюджет
    @Test
    // Установка развёрнутого человекочитаемого описания теста для отчёта
    @DisplayName("Проверка граничных сценариев формирования армии: если доступных типов юнитов нет или очков недостаточно для найма хотя бы одного бойца, подбор не выполняется. Алгоритм штатно завершает работу без ошибок и возвращает армию с нулевой стоимостью.")
    // Проверка корректного возврата пустой армии при нехватке очков или пустом входе
    void testGenerateEdgeCasesEmptyAndLowBudget() {
        // Проверка вызова генератора с пустым списком базовых типов юнитов
        Army emptyInputArmy = generator.generate(Collections.emptyList(), 1500);
        // Проверка того, что список юнитов в возвращённой армии пуст
        assertTrue(emptyInputArmy.getUnits().isEmpty());
        // Проверка того, что стоимость пустой армии равна нулю
        assertEquals(0, emptyInputArmy.getPoints());

        // Создание дорогого прототипа юнита стоимостью 500 очков
        Unit expensiveUnit = createPrototype("Dragon", "Dragon", 300, 150, 500);
        // Проверка вызова генератора при бюджете 100 очков, которого не хватает ни на одного юнита
        Army lowBudgetArmy = generator.generate(Collections.singletonList(expensiveUnit), 100);
        // Проверка того, что ни один юнит не был добавлен при нехватке очков
        assertTrue(lowBudgetArmy.getUnits().isEmpty());
        // Проверка нулевой итоговой стоимости армии
        assertEquals(0, lowBudgetArmy.getPoints());
    }

    // Тест проверки защитных проверок на null-список и юнита с нулевой стоимостью
    @Test
    // Установка развёрнутого человекочитаемого описания теста для отчёта
    @DisplayName("Алгоритм корректно обрабатывает отсутствие входных данных (null), предотвращая аварийное завершение программы. Также исключаются сломанные юниты с нулевой ценой, чтобы не нарушать расчёт бюджета армии.")
    // Проверка игнорирования некорректной стоимости и обработки null-параметров
    void testGenerateNullAndInvalidCostProtection() {
        // Проверка вызова генератора с null вместо списка прототипов
        Army nullArmy = generator.generate(null, 1500);
        // Проверка того, что возвращённый объект армии не равен null и список юнитов пуст
        assertTrue(nullArmy.getUnits().isEmpty());
        // Проверка нулевой итоговой стоимости при передаче null
        assertEquals(0, nullArmy.getPoints());

        // Создание сломанного прототипа с нулевой стоимостью и корректного прототипа стоимостью 50
        Unit zeroCostUnit = createPrototype("Broken", "Broken", 100, 100, 0);
        // Создание валидного прототипа копейщика
        Unit validUnit = createPrototype("Pikeman", "Pikeman", 70, 20, 50);

        // Запуск генерации армии на бюджет 100 очков
        Army army = generator.generate(Arrays.asList(zeroCostUnit, validUnit), 100);
        // Проверка того, что сломанный юнит с ценой 0 был пропущен и наняты только 2 валидных копейщика
        assertEquals(2, army.getUnits().size());
        // Проверка точной стоимости двух валидных юнитов
        assertEquals(100, army.getPoints());
    }
    // Тест проверки расстановки сгенерированных юнитов в уникальные клетки левой зоны поля (X: 0..2, Y: 0..20)
    @Test
    // Установка развёрнутого человекочитаемого описания теста для отчёта
    @DisplayName("Проверка корректности автоматической расстановки армии компьютера на боевой сетке: все бойцы размещаются в пределах первых трёх столбцов поля (X: 0..2) по всей высоте карты (Y: 0..20). Ни одна клетка не используется повторно, что исключает отрисовку отрядов друг поверх друга или за пределами поля.")
    // Проверка валидности и уникальности координат всех сгенерированных юнитов противника
    void testGenerateAssignsUniqueValidCoordinatesInComputerZone() {
        // Формирование списка из четырёх стандартных прототипов юнитов
        List<Unit> prototypes = Arrays.asList(
                // Создание прототипа лучника
                createPrototype("Archer", "Archer", 50, 20, 40),
                // Создание прототипа мечника
                createPrototype("Swordsman", "Swordsman", 80, 30, 60),
                // Создание прототипа всадника
                createPrototype("Knight", "Knight", 120, 45, 100),
                // Создание прототипа копейщика
                createPrototype("Pikeman", "Pikeman", 70, 20, 50)
        );

        // Вызов генератора армии компьютера на стандартный бюджет 1500 очков
        Army army = generator.generate(prototypes, 1500);
        // Создание множества для проверки уникальности занятых клеток формата "x:y"
        Set<String> occupiedCells = new HashSet<>();

        // Перебор всех сгенерированных юнитов в армии компьютера
        for (Unit unit : army.getUnits()) {
            // Получение координаты X текущего юнита
            int x = unit.getxCoordinate();
            // Получение координаты Y текущего юнита
            int y = unit.getyCoordinate();
            // Проверка попадания координаты X в разрешённую зону армии компьютера (0..2)
            assertTrue(x >= 0 && x <= 2);
            // Проверка попадания координаты Y в границы высоты игрового поля (0..20)
            assertTrue(y >= 0 && y <= 20);
            // Проверка того, что ни один другой юнит не занимает ту же самую клетку
            assertTrue(occupiedCells.add(x + ":" + y));
        }
    }

    // Нагрузочный тест для проверки быстродействия при большом количестве типов юнитов
    @Test
    // Установка развёрнутого человекочитаемого описания теста для отчёта
    @DisplayName("Проверка масштабируемости и быстродействия генератора пресетов на экстремальном наборе из 10 000 родов войск. Алгоритм мгновенно отбирает наиболее эффективные отряды без квадратичного перебора и завершает работу быстрее 500 мс.")
    // Проверка времени работы генератора на 10 000 типах юнитов
    void testGenerateLoadPerformance() {
        // Создание списка для генерации 10 000 различных прототипов юнитов
        List<Unit> manyPrototypes = new ArrayList<>(10_000);
        // Заполнение списка 10 000 уникальными типами юнитов
        for (int i = 0; i < 10_000; i++) {
            // Добавление очередного прототипа с варьируемыми параметрами атаки и стоимости
            manyPrototypes.add(createPrototype("Type_" + i, "Type_" + i, 50 + (i % 50), 10 + (i % 40), 20 + (i % 30)));
        }

        // Фиксация времени начала выполнения генерации в наносекундах
        long startTime = System.nanoTime();
        // Запуск генерации армии при увеличенном бюджете 50 000 очков
        Army army = generator.generate(manyPrototypes, 50_000);
        // Вычисление затраченного времени в миллисекундах
        long elapsedMs = (System.nanoTime() - startTime) / 1_000_000;

        // Проверка того, что армия не пуста и её стоимость не превышает бюджет 50 000 очков
        assertTrue(!army.getUnits().isEmpty() && army.getPoints() <= 50_000);
        // Проверка соблюдения порога времени выполнения менее 500 мс (асимптотика O(n log n + m))
        assertTrue(elapsedMs < 500, "Слишком долгое выполнение: " + elapsedMs + " мс");
    }
}