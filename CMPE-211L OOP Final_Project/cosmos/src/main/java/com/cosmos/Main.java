package com.cosmos;

import com.cosmos.dao.jdbc.*;
import com.cosmos.model.*;
import com.cosmos.service.*;
import com.cosmos.ui.*;
import com.cosmos.service.PlannerService.Visible;
import java.time.ZonedDateTime;
import java.util.List;
import java.util.function.Function;
import javafx.application.Application;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.stage.Stage;
import javafx.util.StringConverter;

public class Main extends Application {
    static final double LAT = 29.35, LON = 71.69; // default site: Bahawalpur

    private final TableView<Visible> table = new TableView<>();
    private final Label status = new Label();

    @Override public void start(Stage stage) {
        stage.setTitle("Cosmos");
        stage.setScene(new Scene(new LoginView().build(user -> showApp(stage, user)), 360, 260));
        stage.show();
    }

    private void showApp(Stage stage, User user) {
        TabPane tabs = new TabPane(new Tab("Visible tonight", plannerPane()), new Tab("Equipment check", equipmentPane()),
                new Tab("Logbook", new LogbookView(user).build()), new Tab("Sky quality", new SkyQualityView(user).build()), new Tab("Variable stars", new VariableStarView(user).build()), new Tab("Meteors", new MeteorView(user).build()), new Tab("Clubs", new ClubView(user).build()));
        tabs.setTabClosingPolicy(TabPane.TabClosingPolicy.UNAVAILABLE);
        stage.setScene(new Scene(tabs, 760, 540));
        stage.setTitle("Cosmos - " + user.getUsername());
    }

    private VBox plannerPane() {
        table.getColumns().add(col("Object", v -> v.object().getName()));
        table.getColumns().add(col("Type", v -> v.object().getType()));
        table.getColumns().add(col("Mag", v -> String.format("%.1f", v.object().getMagnitude())));
        table.getColumns().add(col("Altitude", v -> String.format("%.1f°", v.altitude())));
        table.getColumns().add(col("Azimuth", v -> String.format("%.1f°", v.azimuth())));
        table.getColumns().add(col("Difficulty", v -> String.format("%.1f / 10", v.object().observingDifficulty())));
        Slider mag = new Slider(4, 12, 8);
        mag.setShowTickLabels(true); mag.setMajorTickUnit(2);
        Label magLabel = new Label("Faintest magnitude to list: 8.0");
        mag.valueProperty().addListener((o, a, b) -> { magLabel.setText(String.format("Faintest magnitude to list: %.1f", b.doubleValue())); load(b.doubleValue()); });
        load(8);
        VBox box = new VBox(8, magLabel, mag, table, status);
        box.setPadding(new Insets(10));
        VBox.setVgrow(table, Priority.ALWAYS);
        return box;
    }

    private void load(double maxMag) {
        try {
            var list = new PlannerService(new JdbcSkyObjectDao()).visibleNow(LAT, LON, ZonedDateTime.now(), 10, maxMag);
            table.getItems().setAll(list);
            status.setText(list.size() + " objects above 10° and brighter than magnitude " + String.format("%.1f", maxMag));
        } catch (Exception e) { status.setText("Database error: " + e.getMessage()); }
    }

    private VBox equipmentPane() {
        VBox box = new VBox(10);
        box.setPadding(new Insets(10));
        try {
            var dao = new JdbcEquipmentDao();
            ComboBox<Telescope> t = combo(dao.findTelescopes());
            ComboBox<Eyepiece> e = combo(dao.findEyepieces());
            ComboBox<Mount> m = combo(dao.findMounts());
            Label result = new Label("Pick your gear.");
            result.setWrapText(true);
            Runnable check = () -> {
                StringBuilder sb = new StringBuilder();
                for (CompatibilityResult r : new EquipmentService().checkSetup(t.getValue(), e.getValue(), m.getValue()))
                    sb.append(r.ok() ? "✔ " : "✘ ").append(r.message()).append("\n");
                result.setText(sb.toString());
            };
            t.setOnAction(x -> check.run()); e.setOnAction(x -> check.run()); m.setOnAction(x -> check.run());
            box.getChildren().addAll(new Label("Telescope"), t, new Label("Eyepiece"), e, new Label("Mount"), m, result);
        } catch (Exception ex) { box.getChildren().add(new Label("Database error: " + ex.getMessage())); }
        return box;
    }

    private static <T extends Equipment> ComboBox<T> combo(List<T> items) {
        ComboBox<T> c = new ComboBox<>(FXCollections.observableArrayList(items));
        c.setConverter(new StringConverter<>() {
            @Override public String toString(T o) { return o == null ? "" : o.getName(); }
            @Override public T fromString(String s) { return null; }
        });
        return c;
    }

    private static TableColumn<Visible, String> col(String title, Function<Visible, String> f) {
        TableColumn<Visible, String> c = new TableColumn<>(title);
        c.setCellValueFactory(d -> new SimpleStringProperty(f.apply(d.getValue())));
        return c;
    }
    public static void main(String[] args) { launch(args); }
}
