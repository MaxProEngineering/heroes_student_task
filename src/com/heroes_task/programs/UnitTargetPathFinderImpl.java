package com.heroes_task.programs; // Объявление пакета для реализации алгоритмов под загрузчик игры

import com.battle.heroes.army.Unit; // Импорт класса юнита из игровой библиотеки
import com.battle.heroes.army.programs.Edge; // Импорт класса точки маршрута из игровой библиотеки
import com.battle.heroes.army.programs.UnitTargetPathFinder; // Импорт интерфейса поиска кратчайшего пути

import java.util.ArrayList; // Импорт реализации динамического списка
import java.util.Arrays; // Импорт утилитарного класса для заполнения массивов
import java.util.Collections; // Импорт утилитарного класса для работы со списками
import java.util.Comparator; // Импорт интерфейса компаратора для очереди с приоритетом
import java.util.List; // Импорт интерфейса списка
import java.util.PriorityQueue; // Импорт реализации двоичной кучи для алгоритма A*

// Класс реализации алгоритма поиска кратчайшего пути на игровом поле методом A*
public class UnitTargetPathFinderImpl implements UnitTargetPathFinder {

    // Константа ширины игрового поля в клетках
    private static final int WIDTH = 27;
    // Константа высоты игрового поля в клетках
    private static final int HEIGHT = 21;

    // Массив смещений для всех 8 возможных направлений движения (включая диагонали)
    private static final int[][] DIRECTIONS = {
            // Смещения по ортогональным направлениям (влево, вправо, вверх, вниз)
            {-1, 0}, {1, 0}, {0, -1}, {0, 1},
            // Смещения по диагональным направлениям
            {-1, -1}, {-1, 1}, {1, -1}, {1, 1}
    };

    // Внутренний класс узла сетки для хранения координат и оценок пути в очереди A*
    private static class Node {
        // Координата X узла на игровом поле
        final int x;
        // Координата Y узла на игровом поле
        final int y;
        // Фактическая стоимость пути g(x, y) от стартовой клетки до текущего узла
        final int g;
        // Полная эвристическая оценка f(x, y) = g(x, y) + h(x, y)
        final int f;

        // Конструктор узла графа для очереди с приоритетом
        Node(int x, int y, int g, int f) {
            // Инициализация координаты X
            this.x = x;
            // Инициализация координаты Y
            this.y = y;
            // Инициализация пройденного расстояния g
            this.g = g;
            // Инициализация суммарной оценки приоритета f
            this.f = f;
        }
    }

    // Переопределение метода поиска кратчайшего пути между атакующим и целевым юнитами
    @Override
    // Метод построения маршрута в виде списка объектов Edge от старта до цели включительно
    public List<Edge> getTargetPath(Unit attackUnit, Unit targetUnit, List<Unit> existingUnitList) {
        // Проверка входных ссылок на атакующего и целевого юнитов
        if (attackUnit == null || targetUnit == null) {
            // Возврат пустого списка, если один из юнитов не задан
            return Collections.emptyList();
        }

        // Получение стартовой координаты X атакующего юнита
        int startX = attackUnit.getxCoordinate();
        // Получение стартовой координаты Y атакующего юнита
        int startY = attackUnit.getyCoordinate();
        // Получение целевой координаты X атакуемого юнита
        int targetX = targetUnit.getxCoordinate();
        // Получение целевой координаты Y атакуемого юнита
        int targetY = targetUnit.getyCoordinate();

        // Проверка корректности координат старта и цели в пределах границ поля
        if (!isValid(startX, startY) || !isValid(targetX, targetY)) {
            // Возврат пустого списка при выходе координат за пределы сетки
            return Collections.emptyList();
        }

        // Проверка случая совпадения стартовой и целевой клеток
        if (startX == targetX && startY == targetY) {
            // Возврат списка из одной стартовой точки
            return Collections.singletonList(new Edge(startX, startY));
        }

        // Создание двумерной матрицы занятых (непроходимых) клеток поля
        boolean[][] blocked = new boolean[WIDTH][HEIGHT];
        // Проверка наличия списка существующих юнитов на поле
        if (existingUnitList != null) {
            // Перебор всех юнитов для разметки препятствий
            for (Unit unit : existingUnitList) {
                // Учёт только живых юнитов, не являющихся стартом или целью
                if (unit != null && unit.isAlive() && unit != attackUnit && unit != targetUnit) {
                    // Получение координаты X юнита-препятствия
                    int ux = unit.getxCoordinate();
                    // Получение координаты Y юнита-препятствия
                    int uy = unit.getyCoordinate();
                    // Проверка попадания координат препятствия в границы поля
                    if (isValid(ux, uy)) {
                        // Пометка клетки как непроходимой
                        blocked[ux][uy] = true;
                    }
                }
            }
        }
        // Создание матрицы минимальных известных расстояний gScore от старта
        int[][] gScore = new int[WIDTH][HEIGHT];
        // Заполнение всех строк матрицы расстояний значением бесконечности
        for (int[] row : gScore) {
            // Инициализация элементов строки максимальным целым числом
            Arrays.fill(row, Integer.MAX_VALUE);
        }
        // Установка нулевого расстояния для стартовой клетки
        gScore[startX][startY] = 0;

        // Создание матрицы координат X родительских клеток для восстановления пути
        int[][] parentX = new int[WIDTH][HEIGHT];
        // Создание матрицы координат Y родительских клеток для восстановления пути
        int[][] parentY = new int[WIDTH][HEIGHT];
        // Инициализация матриц родителей значением -1 (отсутствие предка)
        for (int i = 0; i < WIDTH; i++) {
            // Заполнение строки предков по оси X значением -1
            Arrays.fill(parentX[i], -1);
            // Заполнение строки предков по оси Y значением -1
            Arrays.fill(parentY[i], -1);
        }

        // Создание матрицы посещённых (закрытых) вершин графа
        boolean[][] closed = new boolean[WIDTH][HEIGHT];
        // Создание очереди с приоритетом по возрастанию полной оценки f
        PriorityQueue<Node> openSet = new PriorityQueue<>(Comparator.comparingInt(n -> n.f));
        // Добавление стартового узла в очередь обработки A*
        openSet.add(new Node(startX, startY, 0, heuristic(startX, startY, targetX, targetY)));

        // Основной цикл поиска пути, пока в очереди есть нерассмотренные узлы
        while (!openSet.isEmpty()) {
            // Извлечение узла с наименьшей оценкой f из очереди
            Node current = openSet.poll();
            // Получение координаты X текущего узла
            int cx = current.x;
            // Получение координаты Y текущего узла
            int cy = current.y;

            // Пропуск узла, если оптимальный путь до него уже был зафиксирован ранее
            if (closed[cx][cy]) {
                // Переход к следующему узлу в очереди
                continue;
            }
            // Пометка текущей клетки как полностью обработанной
            closed[cx][cy] = true;

            // Проверка достижения целевой клетки
            if (cx == targetX && cy == targetY) {
                // Восстановление и возврат кратчайшего маршрута от старта до цели
                return reconstructPath(parentX, parentY, startX, startY, targetX, targetY);
            }

            // Перебор всех 8 соседних направлений из текущей клетки
            for (int[] dir : DIRECTIONS) {
                // Вычисление координаты X соседней клетки
                int nx = cx + dir[0];
                // Вычисление координаты Y соседней клетки
                int ny = cy + dir[1];

                // Проверка допустимости, непосещённости и проходимости соседней клетки
                if (!isValid(nx, ny) || closed[nx][ny] || blocked[nx][ny]) {
                    // Пропуск недоступной соседней клетки
                    continue;
                }

                // Вычисление новой стоимости пути до соседа через текущую клетку
                int tentativeG = gScore[cx][cy] + 1;
                // Проверка того, что найден более короткий путь до соседней клетки
                if (tentativeG < gScore[nx][ny]) {
                    // Обновление минимального расстояния до соседа
                    gScore[nx][ny] = tentativeG;
                    // Запоминание координаты X родительской клетки
                    parentX[nx][ny] = cx;
                    // Запоминание координаты Y родительской клетки
                    parentY[nx][ny] = cy;
                    // Вычисление полной приоритетной оценки f = g + h
                    int f = tentativeG + heuristic(nx, ny, targetX, targetY);
                    // Добавление обновлённого соседнего узла в очередь с приоритетом
                    openSet.add(new Node(nx, ny, tentativeG, f));
                }
            }
        }

        // Возврат пустого списка, если путь до цели не существует
        return Collections.emptyList();
    }

    // Вспомогательный метод проверки принадлежности координат игровому полю 27x21
    private boolean isValid(int x, int y) {
        // Возврат true, если X в диапазоне [0, WIDTH) и Y в диапазоне [0, HEIGHT)
        return x >= 0 && x < WIDTH && y >= 0 && y < HEIGHT;
    }

    // Вспомогательный метод вычисления эвристики Чебышёва для сетки с диагоналями
    private int heuristic(int x1, int y1, int x2, int y2) {
        // Возврат максимума из модулей разностей координат X и Y
        return Math.max(Math.abs(x1 - x2), Math.abs(y1 - y2));
    }

    // Вспомогательный метод восстановления последовательности клеток маршрута от цели к старту
    private List<Edge> reconstructPath(int[][] parentX, int[][] parentY, int startX, int startY, int targetX, int targetY) {
        // Создание списка для накопления точек пути
        List<Edge> path = new ArrayList<>();
        // Инициализация текущей координаты X целевой точкой
        int cx = targetX;
        // Инициализация текущей координаты Y целевой точкой
        int cy = targetY;

        // Обратный проход по ссылкам на родительские клетки до стартовой точки
        while (cx != -1 && cy != -1) {
            // Добавление текущей клетки маршрута в список
            path.add(new Edge(cx, cy));
            // Проверка достижения стартовой клетки
            if (cx == startX && cy == startY) {
                // Прерывание цикла после добавления стартовой точки
                break;
            }
            // Получение координаты X родительской клетки
            int px = parentX[cx][cy];
            // Получение координаты Y родительской клетки
            int py = parentY[cx][cy];
            // Переход к координате X родителя
            cx = px;
            // Переход к координате Y родителя
            cy = py;
        }

        // Разворот списка, чтобы маршрут начинался от атакующего и заканчивался целью
        Collections.reverse(path);
        // Возврат итогового кратчайшего пути
        return path;
    }
}