import javax.swing.*;
import java.awt.*;

public class TextFormatFrame extends JFrame {
    // метка с отображаемым текстом
    private final JLabel textLabel = new JLabel("Пример текста", SwingConstants.CENTER);
    // поле для ввода самого текста
    private final JTextField textField = new JTextField("Пример текста", 15);
    // список доступных в системе шрифтов
    private final JComboBox<String> fontBox;
    // выбор размера шрифта
    private final JSpinner sizeSpinner = new JSpinner(new SpinnerNumberModel(28, 8, 120, 2));
    // флажки начертания
    private final JCheckBox boldBox = new JCheckBox("Жирный");
    private final JCheckBox italicBox = new JCheckBox("Курсив");

    public TextFormatFrame() {
        super("Форматирование текста");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLayout(new BorderLayout());

        // получение списка шрифтов из системы
        String[] fonts = GraphicsEnvironment.getLocalGraphicsEnvironment().getAvailableFontFamilyNames();
        fontBox = new JComboBox<>(fonts);
        fontBox.setSelectedItem("Arial");

        JButton textColorButton = new JButton("Цвет текста");
        JButton backColorButton = new JButton("Цвет фона");

        // панель с элементами управления
        JPanel controls = new JPanel(new FlowLayout(FlowLayout.CENTER, 8, 8));
        controls.add(new JLabel("Текст:"));
        controls.add(textField);
        controls.add(new JLabel("Шрифт:"));
        controls.add(fontBox);
        controls.add(new JLabel("Размер:"));
        controls.add(sizeSpinner);
        controls.add(boldBox);
        controls.add(italicBox);
        controls.add(textColorButton);
        controls.add(backColorButton);

        // область отображения текста с белым фоном
        textLabel.setOpaque(true);
        textLabel.setBackground(Color.WHITE);
        textLabel.setPreferredSize(new Dimension(700, 250));

        add(textLabel, BorderLayout.CENTER);
        add(controls, BorderLayout.SOUTH);

        // любое изменение параметров шрифта вызывает его обновление
        fontBox.addActionListener(e -> updateFont());
        sizeSpinner.addChangeListener(e -> updateFont());
        boldBox.addActionListener(e -> updateFont());
        italicBox.addActionListener(e -> updateFont());

        // изменение текста при вводе в поле
        textField.getDocument().addDocumentListener(new javax.swing.event.DocumentListener() {
            public void insertUpdate(javax.swing.event.DocumentEvent e) { updateText(); }
            public void removeUpdate(javax.swing.event.DocumentEvent e) { updateText(); }
            public void changedUpdate(javax.swing.event.DocumentEvent e) { updateText(); }
        });

        // выбор цвета текста через стандартный диалог
        textColorButton.addActionListener(e -> {
            Color c = JColorChooser.showDialog(this, "Цвет текста", textLabel.getForeground());
            if (c != null) {
                textLabel.setForeground(c);
            }
        });

        // выбор цвета фона через стандартный диалог
        backColorButton.addActionListener(e -> {
            Color c = JColorChooser.showDialog(this, "Цвет фона", textLabel.getBackground());
            if (c != null) {
                textLabel.setBackground(c);
            }
        });

        updateFont();
        pack();
        // окно по центру экрана
        setLocationRelativeTo(null);
    }

    // применение выбранных шрифта, размера и начертания
    private void updateFont() {
        int style = Font.PLAIN;
        if (boldBox.isSelected()) {
            style |= Font.BOLD;
        }
        if (italicBox.isSelected()) {
            style |= Font.ITALIC;
        }
        int size = (Integer) sizeSpinner.getValue();
        textLabel.setFont(new Font((String) fontBox.getSelectedItem(), style, size));
    }

    // обновление отображаемого текста
    private void updateText() {
        textLabel.setText(textField.getText());
    }

    public static void main(String[] args) {
        // создание окна в потоке обработки событий
        SwingUtilities.invokeLater(() -> new TextFormatFrame().setVisible(true));
    }
}