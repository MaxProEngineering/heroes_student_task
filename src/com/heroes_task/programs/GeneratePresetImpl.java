package com.heroes_task.programs; // Объявление пакета для реализации алгоритмов под загрузчик игры

import com.battle.heroes.army.Army; // Импорт класса армии из игровой библиотеки
import com.battle.heroes.army.Unit; // Импорт класса юнита из игровой библиотеки
import com.battle.heroes.army.programs.GeneratePreset; // Импорт интерфейса генератора пресета армии

import java.util.ArrayList; // Импорт реализации динамического списка
import java.util.Collections; // Импорт утилитарного класса для перемешивания координат
import java.util.Comparator; // Импорт интерфейса компаратора для сортировки
import java.util.List; // Импорт интерфейса списка

// Класс реализации алгоритма генерации пресета армии компьютера
public class GeneratePresetImpl implements GeneratePreset {

    // Константа максимального количества юнитов одного типа в армии
    private static final int MAX_UNITS_PER_TYPE = 11;
    // Ширина зоны расстановки армии компьютера по оси X (клетки 0, 1, 2)
    private static final int COMPUTER_ZONE_WIDTH = 3;
    // Высота игрового поля по оси Y (клетки 0..20)
    private static final int FIELD_HEIGHT = 21;

    // Переопределение метода генерации оптимального состава армии компьютера
    @Override
    // Метод подбора юнитов из списка прототипов и их расстановки в левой части поля
    public Army generate(List<Unit> unitList, int maxPoints) {
        // Создание объекта итоговой армии компьютера
        Army computerArmy = new Army();
        // Создание списка для хранения отобранных юнитов армии
        List<Unit> selectedUnits = new ArrayList<>();

        // Проверка входных данных на пустоту или неположительный лимит очков
        if (unitList == null || unitList.isEmpty() || maxPoints <= 0) {
            // Установка пустого списка юнитов в объект армии
            computerArmy.setUnits(selectedUnits);
            // Установка нулевого количества очков армии
            computerArmy.setPoints(0);
            // Возврат пустой армии компьютера
            return computerArmy;
        }

        // Создание списка всех 63 доступных координат (3 x 21) в зоне армии компьютера
        List<int[]> availableCoords = new ArrayList<>(COMPUTER_ZONE_WIDTH * FIELD_HEIGHT);
        // Заполнение списка всеми парами координат (x, y) для левой стороны поля
        for (int x = 0; x < COMPUTER_ZONE_WIDTH; x++) {
            // Перебор всех строк по вертикали от 0 до 20
            for (int y = 0; y < FIELD_HEIGHT; y++) {
                // Добавление пары координат клетки в список доступных позиций
                availableCoords.add(new int[]{x, y});
            }
        }
        // Случайное перемешивание списка свободных клеток для равномерной расстановки
        Collections.shuffle(availableCoords);

        // Создание копии списка типов юнитов для безопасной сортировки
        List<Unit> sortedTypes = new ArrayList<>(unitList);
        // Сортировка типов юнитов по убыванию эффективности (атака/стоимость, затем здоровье/стоимость)
        sortedTypes.sort(
                // Сравнение по отношению базовой атаки к стоимости юнита
                Comparator.comparingDouble((Unit u) -> (double) u.getBaseAttack() / u.getCost())
                        // Вторичное сравнение по отношению здоровья к стоимости юнита
                        .thenComparingDouble(u -> (double) u.getHealth() / u.getCost())
                        // Разворот порядка сортировки от наибольшего коэффициента к наименьшему
                        .reversed()
        );

        // Переменная для учёта текущей суммарной стоимости набранных юнитов
        int currentPoints = 0;
        // Индекс следующей свободной клетки из перемешанного списка координат
        int coordIndex = 0;

        // Перебор отсортированных прототипов типов юнитов
        for (Unit prototype : sortedTypes) {
            // Получение стоимости одного юнита текущего типа
            int cost = prototype.getCost();
            // Пропуск прототипа, если его стоимость некорректна (меньше или равна нулю)
            if (cost <= 0) {
                // Переход к следующему типу юнитов
                continue;
            }

            // Вычисление максимального числа юнитов этого типа, доступных на остаток очков
            int maxAffordable = (maxPoints - currentPoints) / cost;
            // Определение итогового количества добавляемых юнитов с учётом лимита в 11 единиц и свободных клеток
            int countToAdd = Math.min(MAX_UNITS_PER_TYPE, Math.min(maxAffordable, availableCoords.size() - coordIndex));

            // Цикл создания и добавления вычисленного количества юнитов текущего типа
            for (int i = 1; i <= countToAdd; i++) {
                // Извлечение очередной уникальной свободной координаты для юнита
                int[] coord = availableCoords.get(coordIndex++);
                // Создание нового экземпляра юнита с уникальным именем, характеристиками и координатами
                Unit newUnit = new Unit(
                        // Формирование уникального имени юнита в формате "Тип Номер"
                        prototype.getUnitType() + " " + i,
                        // Передача типа юнита
                        prototype.getUnitType(),
                        // Передача базового здоровья юнита
                        prototype.getHealth(),
                        // Передача базовой атаки юнита
                        prototype.getBaseAttack(),
                        // Передача стоимости юнита в очках
                        prototype.getCost(),
                        // Передача типа атаки юнита
                        prototype.getAttackType(),
                        // Передача карты бонусов атаки прототипа
                        prototype.getAttackBonuses(),
                        // Передача карты бонусов защиты прототипа
                        prototype.getDefenceBonuses(),
                        // Установка уникальной координаты X в зоне компьютера (0..2)
                        coord[0],
                        // Установка уникальной координаты Y на игровом поле (0..20)
                        coord[1]
                );
                // Добавление созданного юнита в список армии
                selectedUnits.add(newUnit);
                // Увеличение счётчика потраченных очков на стоимость добавленного юнита
                currentPoints += cost;
            }
        }

        // Сохранение сформированного списка юнитов в объект армии
        computerArmy.setUnits(selectedUnits);
        // Сохранение итоговой стоимости всех юнитов армии в поле points
        computerArmy.setPoints(currentPoints);
        // Возврат сформированной армии компьютера
        return computerArmy;
    }
}