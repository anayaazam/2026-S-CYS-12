package com.cosmos.ui;

import com.cosmos.dao.jdbc.*;
import com.cosmos.model.*;
import com.cosmos.service.LogbookService;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.util.StringConverter;

public class LogbookView {
    private final User user;
    private final LogbookService service = new LogbookService(new JdbcLogbookDao());
    private final List<ObservationEntry> pending = new ArrayList<>();
    private final ListView<String> pendingView = new ListView<>();
    private final TableView<SessionSummary> history = new TableView<>();
    private final Label msg = new Label();

    public LogbookView(User user) { this.user = user; }

    public VBox build() {
        VBox box = new VBox(8);
        box.setPadding(new Insets(10));
        try {
            List<SkyObject> bright = new JdbcSkyObjectDao().findAll().stream()
                    .filter(o -> o.getMagnitude() <= 8).sorted(Comparator.comparingDouble(SkyObject::getMagnitude)).toList();
            ComboBox<SkyObject> objects = new ComboBox<>(FXCollections.observableArrayList(bright));
            objects.setConverter(new StringConverter<>() {
                @Override public String toString(SkyObject o) { return o == null ? "" : o.getName(); }
                @Override public SkyObject fromString(String s) { return null; }
            });
            Spinner<Integer> rating = new Spinner<>(1, 5, 3);
            TextField note = new TextField(); note.setPromptText("Notes (optional)");
            Button add = new Button("Add observation"), save = new Button("Save session");
            add.setOnAction(e -> {
                SkyObject o = objects.getValue();
                if (o == null) { msg.setText("Pick an object first."); return; }
                if (pending.stream().anyMatch(p -> p.objectId() == o.getId())) { msg.setText("Already added to this session."); return; }
                pending.add(new ObservationEntry(o.getId(), o.getName(), rating.getValue(), note.getText()));
                pendingView.getItems().add(o.getName() + "  (" + rating.getValue() + "/5)");
                msg.setText(""); note.clear();
            });
            save.setOnAction(e -> {
                try {
                    service.logSession(user, null, pending);
                    pending.clear(); pendingView.getItems().clear();
                    msg.setText("Session saved."); refresh();
                } catch (Exception ex) { msg.setText(ex.getMessage()); }
            });
            history.getColumns().add(col("Date", s -> s.startedAt().toString().replace('T', ' ')));
            history.getColumns().add(col("Location", SessionSummary::location));
            history.getColumns().add(col("Objects seen", s -> String.valueOf(s.observationCount())));
            pendingView.setPrefHeight(110);
            box.getChildren().addAll(new Label("Log tonight's session (objects brighter than magnitude 8)"), objects,
                    new HBox(8, new Label("Rating"), rating, note), new HBox(8, add, save), pendingView, msg,
                    new Label("Your past sessions"), history);
            refresh();
        } catch (Exception ex) { box.getChildren().add(new Label("Database error: " + ex.getMessage())); }
        return box;
    }

    private void refresh() {
        try { history.getItems().setAll(service.history(user)); } catch (Exception ex) { msg.setText(ex.getMessage()); }
    }

    private static TableColumn<SessionSummary, String> col(String title, java.util.function.Function<SessionSummary, String> f) {
        TableColumn<SessionSummary, String> c = new TableColumn<>(title);
        c.setCellValueFactory(d -> new SimpleStringProperty(f.apply(d.getValue())));
        return c;
    }
}
