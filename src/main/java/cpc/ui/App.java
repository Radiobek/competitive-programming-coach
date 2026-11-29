package cpc.ui;

import cpc.model.Problem;
import cpc.service.CoachService;
import cpc.stats.TagStat;
import javafx.application.Application;
import javafx.concurrent.Task;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.chart.BarChart;
import javafx.scene.chart.CategoryAxis;
import javafx.scene.chart.NumberAxis;
import javafx.scene.chart.XYChart;
import javafx.scene.control.*;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

public class App extends Application {

    private final CoachService service = new CoachService();

    private final TextField handleField = new TextField();
    private final Button analyzeButton = new Button("Analyze");
    private final CheckBox refreshBox = new CheckBox("Re-download data");
    private final Label status = new Label("Enter a Codeforces handle and click Analyze.");
    private final BarChart<String, Number> chart =
            new BarChart<>(new CategoryAxis(), new NumberAxis(0, 100, 10));
    private final ListView<Problem> problemList = new ListView<>();

    @Override
    public void start(Stage stage) {
        handleField.setPromptText("Codeforces handle");
        handleField.setPrefWidth(220);

        chart.setTitle("Weakest tags (solve rate %)");
        chart.setLegendVisible(false);
        chart.setAnimated(false);
        chart.getYAxis().setLabel("Solved / attempted (%)");

        problemList.setCellFactory(lv -> new ListCell<>() {
            @Override
            protected void updateItem(Problem p, boolean empty) {
                super.updateItem(p, empty);
                setText(empty || p == null ? null
                        : p.getRating() + "   " + p.getName() + "   " + p.getTags());
            }
        });
        problemList.setOnMouseClicked(e -> {
            Problem p = problemList.getSelectionModel().getSelectedItem();
            if (e.getClickCount() == 2 && p != null) {
                getHostServices().showDocument(p.getUrl());
            }
        });

        analyzeButton.setOnAction(e -> load());
        handleField.setOnAction(e -> load());

        HBox top = new HBox(10, new Label("Handle:"), handleField, analyzeButton, refreshBox);
        VBox.setVgrow(chart, Priority.ALWAYS);
        VBox.setVgrow(problemList, Priority.ALWAYS);

        VBox root = new VBox(10, top, status, chart,
                new Label("Recommended problems (double-click to open):"), problemList);
        root.setPadding(new Insets(12));

        stage.setTitle("Competitive Programming Coach");
        stage.setScene(new Scene(root, 800, 750));
        stage.show();
    }

    private void load() {
        String handle = handleField.getText().trim();
        if (handle.isEmpty()) return;

        analyzeButton.setDisable(true);
        status.setText("Loading... the first run can take about 10 seconds.");

        Task<CoachService.Result> task = new Task<>() {
            @Override
            protected CoachService.Result call() throws Exception {
                return service.analyze(handle, refreshBox.isSelected());
            }
        };
        task.setOnSucceeded(e -> {
            show(task.getValue());
            analyzeButton.setDisable(false);
        });
        task.setOnFailed(e -> {
            status.setText("Error: " + task.getException().getMessage());
            analyzeButton.setDisable(false);
        });

        Thread thread = new Thread(task);
        thread.setDaemon(true);
        thread.start();
    }

    private void show(CoachService.Result r) {
        status.setText(r.handle() + "  |  rating " + r.rating()
                + "  |  solved " + r.solved() + " problems");

        XYChart.Series<String, Number> series = new XYChart.Series<>();
        for (TagStat t : r.weakTags()) {
            series.getData().add(new XYChart.Data<>(t.tag(), t.solveRate() * 100));
        }
        chart.getData().setAll(series);
        problemList.getItems().setAll(r.recommendations());
    }
}