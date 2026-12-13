import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.chart.LineChart;
import javafx.scene.chart.NumberAxis;
import javafx.scene.chart.XYChart;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.stage.FileChooser;
import javafx.stage.Stage;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

public class CsvChartApp extends Application {
    // оси графика с числовыми значениями
    private final NumberAxis xAxis = new NumberAxis();
    private final NumberAxis yAxis = new NumberAxis();
    // линейный график
    private final LineChart<Number, Number> chart = new LineChart<>(xAxis, yAxis);
    // строка состояния с именем загруженного файла
    private final Label status = new Label("Файл не выбран");

    @Override
    public void start(Stage stage) {
        chart.setTitle("График данных из CSV");
        // отключение анимации, чтобы график появлялся сразу
        chart.setAnimated(false);
        xAxis.setForceZeroInRange(false);
        yAxis.setForceZeroInRange(false);

        Button openButton = new Button("Открыть CSV...");
        // выбор файла через стандартный диалог
        openButton.setOnAction(e -> {
            FileChooser chooser = new FileChooser();
            chooser.getExtensionFilters().add(new FileChooser.ExtensionFilter("CSV файлы", "*.csv"));
            File file = chooser.showOpenDialog(stage);
            if (file != null) {
                loadCsv(file.toPath());
            }
        });

        HBox topBar = new HBox(10, openButton, status);
        topBar.setPadding(new Insets(8));

        BorderPane root = new BorderPane();
        root.setTop(topBar);
        root.setCenter(chart);

        stage.setScene(new Scene(root, 800, 550));
        stage.setTitle("CSV график");
        stage.show();

        // автоматическая загрузка data.csv из текущей папки, если он есть
        Path defaultFile = Path.of("data.csv");
        if (Files.exists(defaultFile)) {
            loadCsv(defaultFile);
        }
    }

    // чтение csv и построение линий графика
    private void loadCsv(Path path) {
        try {
            List<String> lines = new ArrayList<>();
            for (String line : Files.readAllLines(path)) {
                // пустые строки пропускаем
                if (!line.isBlank()) {
                    lines.add(line);
                }
            }
            if (lines.size() < 2) {
                throw new IOException("В файле нет данных");
            }

            // удаление метки порядка байтов в начале файла, если она есть
            String headerLine = lines.get(0).replace("\uFEFF", "");
            // разделитель определяем по заголовку
            String delimiter = headerLine.contains(";") ? ";" : ",";
            String[] header = headerLine.split(delimiter);
            if (header.length < 2) {
                throw new IOException("Нужно минимум два столбца");
            }

            // по одной линии на каждый столбец, кроме первого
            List<XYChart.Series<Number, Number>> seriesList = new ArrayList<>();
            for (int i = 1; i < header.length; i++) {
                XYChart.Series<Number, Number> s = new XYChart.Series<>();
                s.setName(header[i].trim());
                seriesList.add(s);
            }

            for (int row = 1; row < lines.size(); row++) {
                String[] parts = lines.get(row).split(delimiter);
                // значение x берём из первого столбца
                double x = parseNumber(parts[0]);
                for (int i = 1; i < header.length && i < parts.length; i++) {
                    // пустые ячейки пропускаем
                    if (!parts[i].isBlank()) {
                        seriesList.get(i - 1).getData().add(new XYChart.Data<>(x, parseNumber(parts[i])));
                    }
                }
            }

            xAxis.setLabel(header[0].trim());
            chart.getData().setAll(seriesList);
            status.setText("Загружен файл: " + path.getFileName());
        } catch (IOException | NumberFormatException ex) {
            // сообщение об ошибке чтения или формата
            new Alert(Alert.AlertType.ERROR, "Не удалось загрузить файл: " + ex.getMessage()).showAndWait();
        }
    }

    // преобразование строки в число с поддержкой десятичной запятой
    private double parseNumber(String text) {
        return Double.parseDouble(text.trim().replace(',', '.'));
    }

    public static void main(String[] args) {
        launch(args);
    }
}