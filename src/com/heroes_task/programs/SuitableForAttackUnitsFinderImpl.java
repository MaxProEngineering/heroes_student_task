package com.heroes_task.programs; // Объявление пакета для реализации алгоритмов под загрузчик игры

import com.battle.heroes.army.Unit; // Импорт класса юнита из игровой библиотеки
import com.battle.heroes.army.programs.SuitableForAttackUnitsFinder; // Импорт интерфейса поиска доступных целей

import java.util.ArrayList; // Импорт реализации динамического списка
import java.util.HashSet; // Импорт реализации хеш-множества для поиска за O(1)
import java.util.List; // Импорт интерфейса списка
import java.util.Set; // Импорт интерфейса множества

// Класс реализации алгоритма определения подходящих для атаки юнитов
public class SuitableForAttackUnitsFinderImpl implements SuitableForAttackUnitsFinder {

    // Переопределение метода фильтрации юнитов противника, не закрытых союзниками
    @Override
    // Метод получения списка открытых целей по рядам в зависимости от атакуемой стороны
    public List<Unit> getSuitableUnits(List<List<Unit>> unitsByRow, boolean isLeftArmyTarget) {
        // Создание результиющего списка доступных для атаки юнитов
        List<Unit> suitableUnits = new ArrayList<>();
        // Проверка входного двумерного списка рядов на null или пустоту
        if (unitsByRow == null || unitsByRow.isEmpty()) {
            // Возврат пустого списка при отсутствии рядов
            return suitableUnits;
        }

        // Определение смещения по оси X для проверки прикрытия (+1 для левой армии, -1 для правой)
        int blockerOffset = isLeftArmyTarget ? 1 : -1;

        // Перебор каждого ряда юнитов в переданном списке
        for (List<Unit> row : unitsByRow) {
            // Пропуск пустого или неинициализированного ряда
            if (row == null || row.isEmpty()) {
                // Переход к следующему ряду
                continue;
            }

            // Создание хеш-множества для хранения координат X всех живых юнитов текущего ряда
            Set<Integer> occupiedX = new HashSet<>(row.size() * 2);
            // Первый линейный проход по ряду для сбора координат занятых клеток
            for (Unit unit : row) {
                // Проверка того, что юнит существует и находится в живом состоянии
                if (unit != null && unit.isAlive()) {
                    // Добавление координаты X живого юнита в множество
                    occupiedX.add(unit.getxCoordinate());
                }
            }

            // Второй линейный проход по ряду для проверки наличия прикрытия у каждого юнита
            for (Unit unit : row) {
                // Проверка того, что проверяемый юнит существует и жив
                if (unit != null && unit.isAlive()) {
                    // Вычисление координаты X соседней клетки со стороны линии фронта
                    int blockerX = unit.getxCoordinate() + blockerOffset;
                    // Проверка отсутствия живого союзника в блокирующей соседней клетке
                    if (!occupiedX.contains(blockerX)) {
                        // Добавление открытого юнита в список подходящих целей
                        suitableUnits.add(unit);
                    }
                }
            }
        }

        // Возврат итогового списка всех подходящих для атаки юнитов
        return suitableUnits;
    }
}