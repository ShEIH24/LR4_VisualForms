import javax.swing.*;
import java.awt.*;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;

public class BattleshipFrame extends JFrame {
    // размеры кораблей: один на 4, два на 3, три на 2, четыре на 1
    private static final int[] SHIPS = {4, 3, 3, 2, 2, 2, 1, 1, 1, 1};

    private final Random rnd = new Random();
    // поля игрока и компьютера
    private Board player;
    private Board computer;
    // клетки, в которые компьютер ещё не стрелял
    private List<int[]> computerShots;
    // чей сейчас ход и закончена ли игра
    private boolean playerTurn;
    private boolean gameOver;
    // таймер задержки ходов компьютера
    private Timer timer;

    // панели отображения полей
    private final BoardPanel playerPanel = new BoardPanel(true, null);
    private final BoardPanel computerPanel = new BoardPanel(false, this::onPlayerShot);
    // строка состояния игры
    private final JLabel status = new JLabel(" ", SwingConstants.CENTER);

    public BattleshipFrame() {
        super("Морской бой");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLayout(new BorderLayout(10, 10));

        // подписи над полями
        JPanel boards = new JPanel(new GridLayout(1, 2, 20, 0));
        boards.add(wrap("Ваше поле", playerPanel));
        boards.add(wrap("Поле противника", computerPanel));
        boards.setBorder(BorderFactory.createEmptyBorder(10, 10, 0, 10));

        status.setFont(new Font("SansSerif", Font.BOLD, 16));

        JButton newGame = new JButton("Новая игра");
        newGame.addActionListener(e -> startGame());

        JPanel bottom = new JPanel(new BorderLayout(10, 10));
        bottom.setBorder(BorderFactory.createEmptyBorder(0, 10, 10, 10));
        bottom.add(status, BorderLayout.CENTER);
        bottom.add(newGame, BorderLayout.EAST);

        add(boards, BorderLayout.CENTER);
        add(bottom, BorderLayout.SOUTH);

        startGame();
        pack();
        setResizable(false);
        // окно по центру экрана
        setLocationRelativeTo(null);
    }

    // панель с заголовком над полем
    private JPanel wrap(String title, BoardPanel panel) {
        JPanel p = new JPanel(new BorderLayout());
        JLabel label = new JLabel(title, SwingConstants.CENTER);
        label.setFont(new Font("SansSerif", Font.BOLD, 15));
        p.add(label, BorderLayout.NORTH);
        p.add(panel, BorderLayout.CENTER);
        return p;
    }

    // начало новой игры
    private void startGame() {
        // отмена запланированного хода компьютера от прошлой игры
        if (timer != null) {
            timer.stop();
        }
        player = new Board();
        computer = new Board();
        player.placeShips(SHIPS, rnd);
        computer.placeShips(SHIPS, rnd);

        // все клетки в случайном порядке для выстрелов компьютера
        computerShots = new ArrayList<>();
        for (int r = 0; r < Board.SIZE; r++) {
            for (int c = 0; c < Board.SIZE; c++) {
                computerShots.add(new int[]{r, c});
            }
        }
        Collections.shuffle(computerShots, rnd);

        playerPanel.setBoard(player);
        computerPanel.setBoard(computer);
        playerTurn = true;
        gameOver = false;
        status.setText("Ваш ход: кликните по полю противника");
    }

    // обработка клика игрока по полю противника
    private void onPlayerShot(int row, int col) {
        if (!playerTurn || gameOver) {
            return;
        }
        Board.Result res = computer.shoot(row, col);
        computerPanel.repaint();

        switch (res) {
            case ALREADY -> status.setText("Вы уже стреляли сюда, выберите другую клетку");
            case HIT -> status.setText("Попадание! Стреляйте ещё");
            case SUNK -> status.setText("Корабль потоплен! Стреляйте ещё");
            case MISS -> {
                status.setText("Мимо. Ходит компьютер...");
                playerTurn = false;
                scheduleComputerMove();
            }
        }

        // проверка победы игрока
        if (computer.allSunk()) {
            finish("Вы победили!");
        }
    }

    // запуск хода компьютера с небольшой задержкой
    private void scheduleComputerMove() {
        timer = new Timer(700, e -> computerMove());
        timer.setRepeats(false);
        timer.start();
    }

    // выстрел компьютера
    private void computerMove() {
        if (gameOver) {
            return;
        }
        int[] shot = computerShots.remove(computerShots.size() - 1);
        Board.Result res = player.shoot(shot[0], shot[1]);
        playerPanel.repaint();

        // название клетки вида A5 для сообщения
        String name = "" + (char) ('A' + shot[1]) + (shot[0] + 1);

        // проверка победы компьютера
        if (player.allSunk()) {
            finish("Компьютер победил");
            return;
        }
        if (res == Board.Result.MISS) {
            status.setText("Компьютер стрелял в " + name + ": мимо. Ваш ход");
            playerTurn = true;
        } else {
            // при попадании компьютер стреляет ещё раз
            status.setText("Компьютер стрелял в " + name + (res == Board.Result.SUNK ? ": потопил корабль" : ": попал"));
            scheduleComputerMove();
        }
    }

    // завершение игры с итоговым сообщением
    private void finish(String message) {
        gameOver = true;
        playerTurn = false;
        status.setText(message);
        // показ результата в диалоге
        JOptionPane.showMessageDialog(this, message, "Конец игры", JOptionPane.INFORMATION_MESSAGE);
    }

    public static void main(String[] args) {
        // создание окна в потоке обработки событий
        SwingUtilities.invokeLater(() -> new BattleshipFrame().setVisible(true));
    }
}