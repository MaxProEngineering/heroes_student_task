package com.heroes_task.programs; // Объявление пакета для модульных и нагрузочных тестов

import com.battle.heroes.army.Army; // Импорт класса армии из игровой библиотеки
import com.battle.heroes.army.Unit; // Импорт класса юнита из игровой библиотеки
import com.battle.heroes.army.programs.PrintBattleLog; // Импорт интерфейса вывода логов боя
import com.battle.heroes.army.programs.Program; // Импорт абстрактного базового класса программы поведения юнита
import org.junit.jupiter.api.BeforeEach; // Импорт аннотации инициализации перед каждым тестом
import org.junit.jupiter.api.DisplayName; // Импорт аннотации для читаемого названия теста
import org.junit.jupiter.api.Test; // Импорт аннотации тестового метода JUnit 5

import java.util.ArrayList; // Импорт реализации динамического списка
import java.util.Arrays; // Импорт утилиты для быстрого создания списков
import java.util.Collections; // Импорт утилиты для создания списков из одного элемента
import java.util.HashMap; // Импорт реализации карты бонусов юнита
import java.util.List; // Импорт интерфейса списка

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow; // Импорт проверки отсутствия исключений
import static org.junit.jupiter.api.Assertions.assertEquals; // Импорт проверки равенства значений
import static org.junit.jupiter.api.Assertions.assertFalse; // Импорт проверки ложности условия
import static org.junit.jupiter.api.Assertions.assertTrue; // Импорт проверки истинности условия

// Класс модульного и нагрузочного тестирования симулятора боя SimulateBattleImpl
@DisplayName("4. Симуляция пошагового боя (SimulateBattleImpl)")
public class SimulateBattleImplTest {

    // Поле тестируемого экземпляра симулятора боя
    private SimulateBattleImpl simulator;
    // Список для перехвата и проверки всех записей лога боя во время тестов
    private List<String> battleLogs;

    // Вспомогательная тестовая программа поведения юнита для имитации атак в симуляции
    private static class TestAttackProgram extends Program {
        // Флаг, определяющий, может ли юнит находить и атаковать цель
        private final boolean canAttack;

        // Конструктор тестовой программы атаки с передачей ссылок на армии и флага активности
        TestAttackProgram(Unit unit, Army allyArmy, Army enemyArmy, boolean canAttack) {
            // Вызов конструктора базового класса Program из игровой библиотеки
            super(unit, allyArmy, enemyArmy, null);
            // Сохранение флага возможности совершения атаки
            this.canAttack = canAttack;
        }

        // Переопределение метода атаки юнита за один ход
        @Override
        // Поиск первого живого врага, нанесение ему урона и возврат атакованной цели
        public Unit attack() {
            // Проверка того, разрешена ли атака для данного тестового юнита
            if (!canAttack || enemyArmy == null || enemyArmy.getUnits() == null) {
                // Возврат null, если юнит не может никого атаковать в этот ход
                return null;
            }
            // Перебор юнитов вражеской армии для поиска первой живой цели
            for (Unit enemy : enemyArmy.getUnits()) {
                // Проверка того, что вражеский юнит ещё жив
                if (enemy != null && enemy.isAlive()) {
                    // Вычисление остаточного здоровья цели после удара
                    int remainingHp = enemy.getHealth() - unit.getBaseAttack();
                    // Обновление показателя здоровья атакованного юнита
                    enemy.setHealth(remainingHp);
                    // Перевод вражеского юнита в статус погибшего, если здоровье упало до нуля или ниже
                    if (remainingHp <= 0) {
                        // Установка флага жизни цели в false
                        enemy.setAlive(false);
                    }
                    // Возврат атакованной цели для записи в лог боя
                    return enemy;
                }
            }
            // Возврат null, если в армии противника не осталось живых юнитов
            return null;
        }
    }

    // Метод подготовки свежего симулятора и перехватчика логов перед каждым тестом
    @BeforeEach
    // Инициализация тестируемого симулятора и очистка списка логов
    void setUp() {
        // Создание нового экземпляра SimulateBattleImpl
        simulator = new SimulateBattleImpl();
        // Создание пустого списка для фиксации вызовов printBattleLog
        battleLogs = new ArrayList<>();
        // Подключение тестового логгера через лямбда-выражение
        PrintBattleLog mockLogger = (attackingUnit, target) ->
                // Добавление текстовой записи об атаке в список логов
                battleLogs.add(attackingUnit.getName() + "->" + target.getName());
        // Передача тестового логгера в симулятор боя
        simulator.setPrintBattleLog(mockLogger);
    }

    // Вспомогательный метод создания боевого юнита с привязанной программой атаки
    private Unit createBattleUnit(String name, int health, int attack, Army ally, Army enemy, boolean canAttack) {
        // Создание экземпляра юнита с заданными характеристиками здоровья и атаки
        Unit unit = new Unit(name, "Warrior", health, attack, 50, "melee", new HashMap<>(), new HashMap<>(), 0, 0);
        // Привязка тестовой программы поведения к созданному юниту
        unit.setProgram(new TestAttackProgram(unit, ally, enemy, canAttack));
        // Возврат полностью настроенного боевого юнита
        return unit;
    }

    // Тест проверки сортировки по убыванию атаки и исключения погибших до их хода
    @Test
    // Установка развёрнутого человекочитаемого описания теста для отчёта
    @DisplayName("Симулятор боя корректно ранжирует всех участников раунда от наиболее сильного к самому слабому по величине базовой атаки. Погибшие в ходе раунда бойцы автоматически пропускаются при дальнейшем обходе очереди и не могут нанести посмертный удар.")
    // Проверка того, что более сильный юнит ходит первым и убитый юнит не совершает ответный удар
    void testTurnOrderByAttackAndDeadUnitSkip() throws Exception {
        // Создание объекта армии игрока
        Army playerArmy = new Army();
        // Создание объекта армии компьютера
        Army computerArmy = new Army();

        // Создание сильного юнита игрока с атакой 100 (ходит первым)
        Unit strongPlayer = createBattleUnit("StrongPlayer", 100, 100, playerArmy, computerArmy, true);
        // Создание слабого юнита компьютера со здоровьем 50 и атакой 80 (должен погибнуть до своего хода)
        Unit fragileComputer = createBattleUnit("FragileComp", 50, 80, computerArmy, playerArmy, true);

        // Заполнение армии игрока одним сильным юнитом
        playerArmy.setUnits(Collections.singletonList(strongPlayer));
        // Заполнение армии компьютера одним хрупким юнитом
        computerArmy.setUnits(Collections.singletonList(fragileComputer));

        // Запуск симуляции пошагового боя
        simulator.simulate(playerArmy, computerArmy);

        // Проверка того, что юнит компьютера погиб в первом раунде
        assertFalse(fragileComputer.isAlive());
        // Проверка того, что в логе зафиксирована ровно одна атака (убитый юнит не нанёс ответный удар)
        assertEquals(1, battleLogs.size());
        // Проверка точной записи единственной атаки сильного юнита игрока
        assertEquals("StrongPlayer->FragileComp", battleLogs.get(0));
    }

    // Тест проверки защитных условий на null и дохаживания оставшихся юнитов большей армии
    @Test
    // Установка развёрнутого человекочитаемого описания теста для отчёта
    @DisplayName("Алгоритм корректно отсекает невалидные входные параметры (null) на старте симуляции, предотвращая аварийное завершение программы. При неравном соотношении сил в сражении (3 против 1): система обеспечивает полноценное дохаживание всех оставшихся юнитов в раунде до полного уничтожения проигравшей стороны.")
    // Проверка корректного завершения при null-армиях и неравном числе бойцов в раунде
    void testSimulateNullArmiesAndUnequalTeamSizes() throws Exception {
        // Проверка отсутствия исключений при передаче null вместо армий
        assertDoesNotThrow(() -> simulator.simulate(null, null));

        // Создание объекта армии игрока из трёх юнитов
        Army playerArmy = new Army();
        // Создание объекта армии компьютера из одного живучего юнита
        Army computerArmy = new Army();

        // Создание трёх юнитов игрока с разной силой атаки (60, 40, 20)
        Unit p1 = createBattleUnit("P1", 100, 60, playerArmy, computerArmy, true);
        // Создание второго юнита игрока со средней атакой
        Unit p2 = createBattleUnit("P2", 100, 40, playerArmy, computerArmy, true);
        // Создание третьего юнита игрока с меньшей атакой
        Unit p3 = createBattleUnit("P3", 100, 20, playerArmy, computerArmy, true);
        // Создание одного юнита компьютера со здоровьем 110 и атакой 50
        Unit c1 = createBattleUnit("C1", 110, 50, computerArmy, playerArmy, true);

        // Заполнение армии игрока тремя бойцами
        playerArmy.setUnits(Arrays.asList(p1, p2, p3));
        // Заполнение армии компьютера одним бойцом
        computerArmy.setUnits(Collections.singletonList(c1));

        // Запуск симуляции сражения (ожидаемый порядок атак: P1(60) -> C1(50) -> P2(40) -> P3(20, убивает C1))
        simulator.simulate(playerArmy, computerArmy);

        // Проверка того, что единственный юнит компьютера погиб после трёх ударов (60 + 40 + 20 = 120 >= 110)
        assertFalse(c1.isAlive());
        // Проверка точной последовательности всех четырёх атак в рамках одного полного раунда
        assertEquals(Arrays.asList("P1->C1", "C1->P1", "P2->C1", "P3->C1"), battleLogs);
    }

    // Тест проверки пошагового снижения здоровья юнита при получении урона
    @Test
    // Установка развёрнутого человекочитаемого описания теста для отчёта
    @DisplayName("При получении удара в бою: здоровье атакуемого юнита корректно уменьшается на величину базовой атаки противника. Как только показатель здоровья падает до нуля или ниже, боец автоматически переводится в статус погибшего и выбывает из сражения.")
    // Проверка уменьшения поля health у атакуемого юнита после удара
    void testHealthReductionAndDeathAfterAttack() throws Exception {
        // Создание объекта армии игрока
        Army playerArmy = new Army();
        // Создание объекта армии компьютера
        Army computerArmy = new Army();

        // Создание юнита игрока со здоровьем 100 и атакой 35
        Unit playerUnit = createBattleUnit("AttackerPlayer", 100, 35, playerArmy, computerArmy, true);
        // Создание юнита компьютера со здоровьем 100 и нулевой атакой (чтобы проверить только урон игрока)
        Unit computerUnit = createBattleUnit("TargetComp", 100, 0, computerArmy, playerArmy, false);

        // Заполнение списков юнитов обеих армий
        playerArmy.setUnits(Collections.singletonList(playerUnit));
        // Назначение целевого юнита армии компьютера
        computerArmy.setUnits(Collections.singletonList(computerUnit));

        // Запуск симуляции боя (потребуется 3 удара по 35 урона для снятия 100 HP)
        simulator.simulate(playerArmy, computerArmy);

        // Проверка того, что здоровье цели опустилось ниже нуля (-5 HP) после трёх ударов
        assertEquals(-5, computerUnit.getHealth());
        // Проверка того, что юнит перешёл в статус погибшего
        assertFalse(computerUnit.isAlive());
        // Проверка того, что для снятия 100 HP атакой 35 потребовалось ровно 3 удара
        assertEquals(3, battleLogs.size());
    }

    // Тест проверки защиты от зацикливания, когда юниты не могут найти цель (attack() == null)
    @Test
    // Установка развёрнутого человекочитаемого описания теста для отчёта
    @DisplayName("Если ни один живой юнит на поле не может найти цель для атаки и совершить удар в течение раунда, симуляция боя безопасно завершается. Алгоритм предотвращает попадание в бесконечный цикл при патовой ситуации, когда отряды заблокированы или лишены возможности атаковать.")
    // Проверка корректного завершения симуляции при отсутствии доступных целей у обеих армий
    void testSimulationTerminatesWhenNoUnitCanAttack() throws Exception {
        // Создание объекта армии игрока
        Army playerArmy = new Army();
        // Создание объекта армии компьютера
        Army computerArmy = new Army();

        // Создание юнита игрока, у которого атака возвращает null (нет доступных целей)
        Unit blockedPlayer = createBattleUnit("BlockedPlayer", 100, 30, playerArmy, computerArmy, false);
        // Создание юнита компьютера, у которого атака возвращает null (нет доступных целей)
        Unit blockedComputer = createBattleUnit("BlockedComp", 100, 30, computerArmy, playerArmy, false);

        // Заполнение списков юнитов обеих армий
        playerArmy.setUnits(Collections.singletonList(blockedPlayer));
        // Назначение заблокированного юнита в армию компьютера
        computerArmy.setUnits(Collections.singletonList(blockedComputer));

        // Запуск симуляции боя (защита от зацикливания должна прервать цикл после первого пустого раунда)
        simulator.simulate(playerArmy, computerArmy);

        // Проверка того, что оба юнита остались живы, а симуляция корректно завершилась без зависания
        assertTrue(blockedPlayer.isAlive() && blockedComputer.isAlive());
        // Проверка отсутствия записей в логе атак
        assertTrue(battleLogs.isEmpty());
    }

    // Нагрузочный тест симуляции масштабного боя 200 на 200 юнитов
    @Test
    // Установка развёрнутого человекочитаемого описания теста для отчёта
    @DisplayName("При увеличении численности каждой армии до 200 юнитов симулятор безошибочно проводит все раунды сражения до полного уничтожения проигравшей стороны. Общее время расчёта всего боя не превышает 1 000 мс, что подтверждает высокую оптимизацию алгоритма.")
    // Проверка производительности и корректного завершения боя на 400 юнитах
    void testSimulateBattleLoadPerformance() throws Exception {
        // Создание объекта армии игрока
        Army playerArmy = new Army();
        // Создание объекта армии компьютера
        Army computerArmy = new Army();

        // Создание списков для 200 юнитов игрока и 200 юнитов компьютера
        List<Unit> playerUnits = new ArrayList<>(200);
        // Создание списка юнитов противника
        List<Unit> computerUnits = new ArrayList<>(200);

        // Заполнение обеих армий 200 боевыми юнитами с различными характеристиками
        for (int i = 0; i < 200; i++) {
            // Добавление очередного юнита игрока со здоровьем 100 и атакой 25
            playerUnits.add(createBattleUnit("Player_" + i, 100, 25, playerArmy, computerArmy, true));
            // Добавление очередного юнита компьютера со здоровьем 80 и атакой 20
            computerUnits.add(createBattleUnit("Comp_" + i, 80, 20, computerArmy, playerArmy, true));
        }

        // Привязка сформированных списков юнитов к объектам армий
        playerArmy.setUnits(playerUnits);
        // Назначение юнитов армии компьютера
        computerArmy.setUnits(computerUnits);

        // Фиксация времени начала симуляции масштабного сражения в наносекундах
        long startTime = System.nanoTime();
        // Запуск полной симуляции боя 200 на 200 юнитов
        simulator.simulate(playerArmy, computerArmy);
        // Вычисление затраченного времени в миллисекундах
        long elapsedMs = (System.nanoTime() - startTime) / 1_000_000;

        // Проверка того, что одна из армий полностью уничтожена по итогам сражения
        boolean anyArmyDefeated = playerUnits.stream().noneMatch(Unit::isAlive)
                || computerUnits.stream().noneMatch(Unit::isAlive);
        // Подтверждение корректного завершения боя победой одной из сторон
        assertTrue(anyArmyDefeated);
        // Проверка соблюдения порога времени выполнения менее 1 000 мс
        assertTrue(elapsedMs < 1000, "Слишком долгая симуляция боя: " + elapsedMs + " мс");
    }
}