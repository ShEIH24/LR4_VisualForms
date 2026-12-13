import java.util.Random;

public class Board {
    // размер поля
    public static final int SIZE = 10;

    // результат выстрела
    public enum Result { ALREADY, MISS, HIT, SUNK }

    // обозначения клеток: пусто, корабль, попадание, промах
    public static final char EMPTY = '.';
    public static final char SHIP = '#';
    public static final char HIT = 'X';
    public static final char MISS = 'o';

    // состояние каждой клетки
    private final char[][] cells = new char[SIZE][SIZE];
    // номер корабля в каждой клетке
    private final int[][] shipIds = new int[SIZE][SIZE];
    // сколько целых клеток осталось у каждого корабля
    private int[] shipHealth;
    // сколько кораблей ещё на плаву
    private int shipsAlive;

    public Board() {
        for (int i = 0; i < SIZE; i++) {
            for (int j = 0; j < SIZE; j++) {
                cells[i][j] = EMPTY;
            }
        }
    }

    // получение состояния клетки для отрисовки
    public char getCell(int row, int col) {
        return cells[row][col];
    }

    // случайная расстановка кораблей заданных размеров
    public void placeShips(int[] sizes, Random rnd) {
        shipHealth = new int[sizes.length];
        shipsAlive = sizes.length;
        for (int id = 0; id < sizes.length; id++) {
            shipHealth[id] = sizes[id];
            boolean placed = false;
            // пробуем случайные позиции, пока корабль не встанет
            while (!placed) {
                int row = rnd.nextInt(SIZE);
                int col = rnd.nextInt(SIZE);
                boolean horizontal = rnd.nextBoolean();
                if (canPlace(row, col, sizes[id], horizontal)) {
                    for (int k = 0; k < sizes[id]; k++) {
                        int r = horizontal ? row : row + k;
                        int c = horizontal ? col + k : col;
                        cells[r][c] = SHIP;
                        shipIds[r][c] = id;
                    }
                    placed = true;
                }
            }
        }
    }

    // проверка, что корабль помещается и не касается других
    private boolean canPlace(int row, int col, int size, boolean horizontal) {
        for (int k = 0; k < size; k++) {
            int r = horizontal ? row : row + k;
            int c = horizontal ? col + k : col;
            if (r >= SIZE || c >= SIZE) {
                return false;
            }
            // проверка самой клетки и всех соседних
            for (int dr = -1; dr <= 1; dr++) {
                for (int dc = -1; dc <= 1; dc++) {
                    int nr = r + dr;
                    int nc = c + dc;
                    if (nr >= 0 && nr < SIZE && nc >= 0 && nc < SIZE && cells[nr][nc] == SHIP) {
                        return false;
                    }
                }
            }
        }
        return true;
    }

    // выстрел по клетке
    public Result shoot(int row, int col) {
        char cell = cells[row][col];
        // в эту клетку уже стреляли
        if (cell == HIT || cell == MISS) {
            return Result.ALREADY;
        }
        if (cell == EMPTY) {
            cells[row][col] = MISS;
            return Result.MISS;
        }
        cells[row][col] = HIT;
        int id = shipIds[row][col];
        shipHealth[id]--;
        // корабль потоплен, когда не осталось целых клеток
        if (shipHealth[id] == 0) {
            shipsAlive--;
            return Result.SUNK;
        }
        return Result.HIT;
    }

    // проверка, что все корабли потоплены
    public boolean allSunk() {
        return shipsAlive == 0;
    }
}