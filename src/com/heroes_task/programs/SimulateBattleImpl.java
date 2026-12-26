package com.heroes_task.programs; // Объявление пакета для реализации алгоритмов под загрузчик игры

import com.battle.heroes.army.Army; // Импорт класса армии из игровой библиотеки
import com.battle.heroes.army.Unit; // Импорт класса юнита из игровой библиотеки
import com.battle.heroes.army.programs.PrintBattleLog; // Импорт интерфейса вывода логов сражения
import com.battle.heroes.army.programs.SimulateBattle; // Импорт интерфейса симулятора боя

import java.util.ArrayList; // Импорт реализации динамического списка
import java.util.Comparator; // Импорт интерфейса компаратора для сортировки юнитов по атаке
import java.util.List; // Импорт интерфейса списка

// Класс реализации пошаговой симуляции сражения между армией игрока и армией компьютера
public class SimulateBattleImpl implements SimulateBattle {

    // Поле обработчика вывода логов боя (инициализируется движком через рефлексию или сеттер)
    private PrintBattleLog printBattleLog;

    // Сеттер для установки обработчика вывода логов сражения (используется игровым движком и тестами)
    public void setPrintBattleLog(PrintBattleLog printBattleLog) {
        // Сохранение переданной ссылки на объект логирования боя
        this.printBattleLog = printBattleLog;
    }

    // Переопределение основного метода запуска пошаговой симуляции боя
    @Override
    // Симуляция сражения до полного уничтожения одной из армий или невозможности совершить атаку
    public void simulate(Army playerArmy, Army computerArmy) throws InterruptedException {
        // Проверка входных объектов армий и их списков юнитов на null
        if (playerArmy == null || computerArmy == null
                || playerArmy.getUnits() == null || computerArmy.getUnits() == null) {
            // Безопасное завершение симуляции при некорректных входных данных
            return;
        }

        // Получение списков всех юнитов игрока и компьютера
        List<Unit> playerUnits = playerArmy.getUnits();
        // Сохранение ссылки на список юнитов противника
        List<Unit> computerUnits = computerArmy.getUnits();

        // Основной цикл проведения боевых раундов, пока в обеих армиях есть живые юниты
        while (hasAliveUnits(playerUnits) && hasAliveUnits(computerUnits)) {
            // Сбор всех живых юнитов игрока для текущего раунда
            List<Unit> alivePlayerUnits = getAliveUnitsSortedByAttack(playerUnits);
            // Сбор всех живых юнитов компьютера для текущего раунда
            List<Unit> aliveComputerUnits = getAliveUnitsSortedByAttack(computerUnits);

            // Флаг фиксации хотя бы одной совершённой атаки за раунд (защита от зацикливания)
            boolean anyAttackHappened = false;
            // Вычисление максимального количества ходов в текущем раунде (с учётом дохаживания большей армии)
            int maxTurns = Math.max(alivePlayerUnits.size(), aliveComputerUnits.size());

            // Поочерёдный обход отсортированных списков юнитов обеих армий в рамках раунда
            for (int i = 0; i < maxTurns; i++) {
                // Выполнение хода очередного юнита армии игрока, если он ещё остался в очереди и жив
                if (i < alivePlayerUnits.size()) {
                    // Получение текущего атакующего юнита игрока
                    Unit playerAttacker = alivePlayerUnits.get(i);
                    // Выполнение атаки и обновление флага активности раунда
                    if (performTurn(playerAttacker)) {
                        // Фиксация того, что в текущем раунде была проведена успешная атака
                        anyAttackHappened = true;
                    }
                }

                // Выполнение хода очередного юнита армии компьютера, если он ещё остался в очереди и жив
                if (i < aliveComputerUnits.size()) {
                    // Получение текущего атакующего юнита компьютера
                    Unit computerAttacker = aliveComputerUnits.get(i);
                    // Выполнение атаки и обновление флага активности раунда
                    if (performTurn(computerAttacker)) {
                        // Фиксация того, что в текущем раунде была проведена успешная атака
                        anyAttackHappened = true;
                    }
                }
            }

            // Прерывание симуляции, если ни один юнит за целый раунд не смог атаковать цель
            if (!anyAttackHappened) {
                // Выход из основного цикла боя для предотвращения бесконечного ожидания
                break;
            }
        }
    }
    // Вспомогательный метод выполнения хода одного юнита с проверкой статуса жизни и логированием
    private boolean performTurn(Unit attacker) throws InterruptedException {
        // Пропуск хода, если юнит равен null, погиб до наступления своей очереди или не имеет программы атаки
        if (attacker == null || !attacker.isAlive() || attacker.getProgram() == null) {
            // Возврат false, так как атака не была выполнена
            return false;
        }
        // Вызов метода атаки из программы юнита и получение атакованной цели
        Unit target = attacker.getProgram().attack();
        // Если цель была успешно атакована, вывод записи в лог боя
        if (target != null) {
            // Проверка инициализации объекта вывода логов сражения
            if (printBattleLog != null) {
                // Запись информации об атакующем юните и его цели в игровой лог
                printBattleLog.printBattleLog(attacker, target);
            }
            // Возврат true, подтверждающего совершение атаки в текущем раунде
            return true;
        }
        // Возврат false, если юнит только переместился или не нашёл доступных целей
        return false;
    }

    // Вспомогательный метод проверки наличия хотя бы одного живого юнита в списке армии
    private boolean hasAliveUnits(List<Unit> units) {
        // Перебор всех юнитов переданной армии
        for (Unit unit : units) {
            // Проверка того, что юнит не равен null и имеет статус живого
            if (unit != null && unit.isAlive()) {
                // Возврат true при обнаружении первого живого бойца
                return true;
            }
        }
        // Возврат false, если все юниты в армии погибли
        return false;
    }

    // Вспомогательный метод отбора живых юнитов и их сортировки по убыванию базовой атаки
    private List<Unit> getAliveUnitsSortedByAttack(List<Unit> units) {
        // Создание списка для хранения живых участников текущего раунда
        List<Unit> aliveUnits = new ArrayList<>();
        // Перебор всех юнитов армии
        for (Unit unit : units) {
            // Добавление в очередь только живых юнитов
            if (unit != null && unit.isAlive()) {
                // Включение живого юнита в список раунда
                aliveUnits.add(unit);
            }
        }
        // Сортировка списка живых юнитов по убыванию показателя базовой атаки
        aliveUnits.sort(Comparator.comparingInt(Unit::getBaseAttack).reversed());
        // Возврат отсортированной очереди ходов
        return aliveUnits;
    }
}
