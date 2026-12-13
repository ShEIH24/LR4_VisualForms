import javax.swing.*;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.function.BiConsumer;

public class BoardPanel extends JPanel {
    // размер одной клетки в пикселях
    private static final int CELL = 34;
    // отступ под буквы и цифры
    private static final int MARGIN = 24;

    // поле, которое отображается
    private Board board;
    // показывать ли корабли на этом поле
    private final boolean showShips;

    public BoardPanel(boolean showShips, BiConsumer<Integer, Integer> onClick) {
        this.showShips = showShips;
        int side = MARGIN + CELL * Board.SIZE + 1;
        setPreferredSize(new Dimension(side, side));

        // клики принимаем только если задан обработчик (поле противника)
        if (onClick != null) {
            setCursor(Cursor.getPredefinedCursor(Cursor.CROSSHAIR_CURSOR));
            addMouseListener(new MouseAdapter() {
                @Override
                public void mousePressed(MouseEvent e) {
                    int col = (e.getX() - MARGIN) / CELL;
                    int row = (e.getY() - MARGIN) / CELL;
                    // клик за пределами сетки игнорируем
                    if (e.getX() >= MARGIN && e.getY() >= MARGIN
                            && row >= 0 && row < Board.SIZE && col >= 0 && col < Board.SIZE) {
                        onClick.accept(row, col);
                    }
                }
            });
        }
    }

    // смена поля при новой игре
    public void setBoard(Board board) {
        this.board = board;
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g;
        // сглаживание линий и текста
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        g2.setFont(new Font("SansSerif", Font.BOLD, 13));

        // подписи столбцов (буквы) и строк (цифры)
        g2.setColor(Color.DARK_GRAY);
        for (int i = 0; i < Board.SIZE; i++) {
            String letter = String.valueOf((char) ('A' + i));
            String number = String.valueOf(i + 1);
            g2.drawString(letter, MARGIN + i * CELL + CELL / 2 - 4, MARGIN - 8);
            g2.drawString(number, 4, MARGIN + i * CELL + CELL / 2 + 5);
        }

        if (board == null) {
            return;
        }

        for (int r = 0; r < Board.SIZE; r++) {
            for (int c = 0; c < Board.SIZE; c++) {
                int x = MARGIN + c * CELL;
                int y = MARGIN + r * CELL;
                char cell = board.getCell(r, c);

                // фон клетки: вода
                g2.setColor(new Color(200, 225, 245));
                g2.fillRect(x, y, CELL, CELL);

                // свой корабль рисуем только на своём поле
                if (cell == Board.SHIP && showShips) {
                    g2.setColor(new Color(90, 100, 115));
                    g2.fillRect(x + 2, y + 2, CELL - 4, CELL - 4);
                }
                // попадание: красная клетка с крестом
                if (cell == Board.HIT) {
                    g2.setColor(new Color(90, 100, 115));
                    g2.fillRect(x + 2, y + 2, CELL - 4, CELL - 4);
                    g2.setColor(new Color(200, 30, 30));
                    g2.setStroke(new BasicStroke(3));
                    g2.drawLine(x + 7, y + 7, x + CELL - 7, y + CELL - 7);
                    g2.drawLine(x + CELL - 7, y + 7, x + 7, y + CELL - 7);
                }
                // промах: маленькая точка
                if (cell == Board.MISS) {
                    g2.setColor(new Color(60, 90, 140));
                    g2.fillOval(x + CELL / 2 - 4, y + CELL / 2 - 4, 8, 8);
                }

                // рамка клетки
                g2.setColor(new Color(120, 150, 180));
                g2.setStroke(new BasicStroke(1));
                g2.drawRect(x, y, CELL, CELL);
            }
        }
    }
}