package com.cosmos.ui;

import com.cosmos.calc.LightCurve;
import com.cosmos.dao.jdbc.JdbcVariableStarDao;
import com.cosmos.model.*;
import com.cosmos.service.VariableStarService;
import java.time.Duration;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.scene.chart.*;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.util.StringConverter;

public class VariableStarView {
    private static final DateTimeFormatter FMT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");
    private final User user;
    private final VariableStarService service = new VariableStarService(new JdbcVariableStarDao());
    private final ComboBox<VariableStar> stars = new ComboBox<>();
    private final LineChart<Number, Number> chart;
    private final Label info = new Label(), msg = new Label();

    public VariableStarView(User user) {
        this.user = user;
        NumberAxis x = new NumberAxis(), y = new NumberAxis();
        x.setLabel("Days since first estimate"); x.setForceZeroInRange(false);
        y.setLabel("Magnitude (brighter is up)"); y.setForceZeroInRange(false);
        y.setTickLabelFormatter(new StringConverter<>() { // we plot -magnitude so bright stars sit high
            @Override public String toString(Number n) { return String.format("%.1f", -n.doubleValue()); }
            @Override public Number fromString(String s) { return null; }
        });
        chart = new LineChart<>(x, y);
        chart.setLegendVisible(false); chart.setAnimated(false);
    }

    public VBox build() {
        VBox box = new VBox(8);
        box.setPadding(new Insets(10));
        try {
            stars.setItems(FXCollections.observableArrayList(service.stars()));
            stars.setConverter(new StringConverter<>() {
                @Override public String toString(VariableStar s) { return s == null ? "" : s.getName(); }
                @Override public VariableStar fromString(String s) { return null; }
            });
            stars.setOnAction(e -> refresh());
            TextField mag = new TextField(); mag.setPromptText("Magnitude estimate");
            TextField when = new TextField(); when.setPromptText("yyyy-MM-dd HH:mm (blank = now)");
            TextField note = new TextField(); note.setPromptText("Notes (optional)");
            Button add = new Button("Add estimate");
            add.setOnAction(e -> {
                try {
                    LocalDateTime t = when.getText().isBlank() ? LocalDateTime.now() : LocalDateTime.parse(when.getText().trim(), FMT);
                    service.addEstimate(user, stars.getValue(), t, Double.parseDouble(mag.getText().trim()), note.getText());
                    mag.clear(); when.clear(); note.clear(); msg.setText("Estimate saved."); refresh();
                } catch (NumberFormatException ex) { msg.setText("Enter a valid magnitude, e.g. 3.2");
                } catch (java.time.format.DateTimeParseException ex) { msg.setText("Date format: 2026-12-13 21:30");
                } catch (Exception ex) { msg.setText(ex.getMessage()); }
            });
            box.getChildren().addAll(new Label("Pick a variable star and log what you see"), stars, info,
                    new HBox(8, mag, when, note, add), msg, chart);
            VBox.setVgrow(chart, Priority.ALWAYS);
        } catch (Exception ex) { box.getChildren().add(new Label("Database error: " + ex.getMessage())); }
        return box;
    }

    private void refresh() {
        chart.getData().clear();
        VariableStar s = stars.getValue();
        if (s == null) return;
        try {
            List<Estimate> list = service.estimates(user, s);
            String head = String.format("Period %.1f days, range mag %.1f to %.1f. ", s.getPeriodDays(), s.getMaxMag(), s.getMinMag());
            if (list.isEmpty()) { info.setText(head + "No estimates from you yet."); return; }
            XYChart.Series<Number, Number> series = new XYChart.Series<>();
            LocalDateTime t0 = list.get(0).observedAt();
            for (Estimate e : list)
                series.getData().add(new XYChart.Data<>(Duration.between(t0, e.observedAt()).toMinutes() / 1440.0, -e.magnitude()));
            chart.getData().add(series);
            var st = LightCurve.stats(list.stream().mapToDouble(Estimate::magnitude).toArray());
            info.setText(head + String.format("Your %d estimates: brightest %.1f, faintest %.1f, mean %.2f, swing %.1f.",
                    st.count(), st.brightest(), st.faintest(), st.mean(), st.amplitude()));
        } catch (Exception ex) { msg.setText(ex.getMessage()); }
    }
}
