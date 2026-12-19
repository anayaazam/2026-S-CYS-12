package com.cosmos.ui;

import com.cosmos.dao.jdbc.*;
import com.cosmos.model.*;
import com.cosmos.service.MeteorService;
import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.util.StringConverter;

public class MeteorView {
    private final User user;
    private final MeteorService service = new MeteorService(new JdbcMeteorDao(), new JdbcLogbookDao());
    private final ListView<String> counts = new ListView<>();
    private final Label result = new Label("Start a session, then log what you count."), msg = new Label();
    private Integer sessionId;

    public MeteorView(User user) { this.user = user; }

    public VBox build() {
        VBox box = new VBox(8);
        box.setPadding(new Insets(10));
        try {
            ComboBox<Shower> showers = new ComboBox<>(FXCollections.observableArrayList(service.showers()));
            showers.setConverter(new StringConverter<>() {
                @Override public String toString(Shower s) { return s == null ? "" : String.format("%s (peaks %d/%d, ZHR ~%d)", s.name(), s.peakDay(), s.peakMonth(), s.zhr()); }
                @Override public Shower fromString(String s) { return null; }
            });
            TextField lm = new TextField("6.0");
            Spinner<Integer> minutes = new Spinner<>(1, 60, 10), meteors = new Spinner<>(0, 500, 0);
            meteors.setEditable(true); minutes.setEditable(true);
            Button start = new Button("Start session"), add = new Button("Add interval");
            add.setDisable(true);
            start.setOnAction(e -> {
                try {
                    sessionId = service.start(user, showers.getValue(), Double.parseDouble(lm.getText().trim()));
                    counts.getItems().clear(); add.setDisable(false);
                    msg.setText("Session started. Count meteors in intervals and add each one.");
                } catch (NumberFormatException ex) { msg.setText("Enter a valid limiting magnitude, e.g. 6.0");
                } catch (Exception ex) { msg.setText(ex.getMessage()); }
            });
            add.setOnAction(e -> {
                try {
                    service.addCount(sessionId, minutes.getValue(), meteors.getValue());
                    counts.getItems().add(minutes.getValue() + " min: " + meteors.getValue() + " meteors");
                    showResult();
                } catch (Exception ex) { msg.setText(ex.getMessage()); }
            });
            counts.setPrefHeight(150);
            box.getChildren().addAll(new Label("Meteor shower"), showers, new HBox(8, new Label("Limiting magnitude"), lm, start),
                    new HBox(8, new Label("Interval (min)"), minutes, new Label("Meteors seen"), meteors, add), counts, result, msg);
        } catch (Exception ex) { box.getChildren().add(new Label("Database error: " + ex.getMessage())); }
        return box;
    }

    private void showResult() {
        try {
            var r = service.result(sessionId);
            result.setText(String.format("%d meteors in %d min. Radiant altitude %.0f°. Your ZHR: %.0f (%s peak is about %d).",
                    r.totalMeteors(), r.totalMinutes(), r.radiantAltitude(), r.zhr(), r.shower(), r.expectedPeakZhr()));
            msg.setText("");
        } catch (IllegalArgumentException ex) { result.setText(""); msg.setText(ex.getMessage());
        } catch (Exception ex) { msg.setText(ex.getMessage()); }
    }
}
