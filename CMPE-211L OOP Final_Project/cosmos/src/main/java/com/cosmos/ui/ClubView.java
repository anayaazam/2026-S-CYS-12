package com.cosmos.ui;

import com.cosmos.dao.ClubDao.*;
import com.cosmos.dao.jdbc.*;
import com.cosmos.model.*;
import com.cosmos.service.ClubService;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.function.Function;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.util.StringConverter;

public class ClubView {
    private static final DateTimeFormatter FMT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");
    private final User user;
    private final ClubService service = new ClubService(new JdbcClubDao());
    private final ComboBox<Membership> mine = new ComboBox<>();
    private final ComboBox<Club> all = new ComboBox<>();
    private final ComboBox<Member> members = new ComboBox<>();
    private final TableView<EventRow> events = new TableView<>();
    private final TableView<LoanRow> loans = new TableView<>();
    private final Label msg = new Label();

    public ClubView(User user) { this.user = user; }

    private static <T> void show(ComboBox<T> box, Function<T, String> f) {
        box.setConverter(new StringConverter<>() {
            @Override public String toString(T o) { return o == null ? "" : f.apply(o); }
            @Override public T fromString(String s) { return null; }
        });
    }
    private static <S> TableColumn<S, String> col(String title, Function<S, String> f) {
        TableColumn<S, String> c = new TableColumn<>(title);
        c.setCellValueFactory(d -> new SimpleStringProperty(f.apply(d.getValue())));
        return c;
    }
    private interface Action { void run() throws Exception; }
    private void act(Action a) {
        try { a.run(); } catch (java.time.format.DateTimeParseException ex) { msg.setText("Use the format shown, e.g. 2026-12-20 21:00");
        } catch (java.sql.SQLIntegrityConstraintViolationException ex) { msg.setText("That already exists.");
        } catch (Exception ex) { msg.setText(ex.getMessage()); }
    }
    private int clubId() { Membership m = mine.getValue(); if (m == null) throw new IllegalArgumentException("Pick one of your clubs first."); return m.clubId(); }

    public VBox build() {
        show(mine, m -> m.clubName() + " (" + m.role() + ")"); show(all, Club::name); show(members, Member::username);
        TextField newClub = new TextField(); newClub.setPromptText("New club name");
        Button create = new Button("Create club"), join = new Button("Join");
        create.setOnAction(e -> act(() -> { service.createClub(user, newClub.getText()); newClub.clear(); msg.setText("Club created."); reload(); }));
        join.setOnAction(e -> act(() -> { service.join(user, all.getValue()); msg.setText("Joined."); reload(); }));
        mine.setOnAction(e -> act(this::loadClub));

        events.getColumns().addAll(List.of(col("When", (EventRow r) -> r.when().format(FMT)), col("Event", EventRow::title),
                col("Target", r -> r.target() == null ? "-" : r.target()), col("Attending", r -> String.valueOf(r.attending()))));
        TextField title = new TextField(), when = new TextField();
        title.setPromptText("Event title"); when.setPromptText("yyyy-MM-dd HH:mm");
        ComboBox<SkyObject> target = new ComboBox<>();
        show(target, SkyObject::getName);
        try {
            List<SkyObject> bright = new JdbcSkyObjectDao().findAll().stream().filter(o -> o.getMagnitude() <= 6)
                    .sorted(Comparator.comparingDouble(SkyObject::getMagnitude)).toList();
            target.setItems(FXCollections.observableArrayList(bright));
        } catch (Exception ex) { msg.setText("Database error: " + ex.getMessage()); }
        target.setPromptText("Target (optional)");
        Button addEvent = new Button("Add event (admin)"), attend = new Button("I'm attending selected");
        addEvent.setOnAction(e -> act(() -> {
            SkyObject t = target.getValue();
            service.addEvent(clubId(), user, title.getText(), LocalDateTime.parse(when.getText().trim(), FMT), t == null ? null : t.getId());
            title.clear(); when.clear(); msg.setText("Event added."); loadClub();
        }));
        attend.setOnAction(e -> act(() -> { service.attend(clubId(), user, events.getSelectionModel().getSelectedItem()); msg.setText("Attendance noted."); loadClub(); }));

        loans.getColumns().addAll(List.of(col("Item", (LoanRow r) -> r.equipment()), col("Borrower", LoanRow::borrower), col("Due", r -> r.dueOn().toString()),
                col("Status", r -> r.returnedOn() != null ? "Returned" : r.overdue(LocalDate.now()) ? "OVERDUE" : "On loan")));
        List<Equipment> gear = new ArrayList<>();
        try { var d = new JdbcEquipmentDao(); gear.addAll(d.findTelescopes()); gear.addAll(d.findEyepieces()); gear.addAll(d.findMounts()); }
        catch (Exception ex) { msg.setText("Database error: " + ex.getMessage()); }
        ComboBox<Equipment> item = new ComboBox<>(FXCollections.observableArrayList(gear));
        show(item, Equipment::getName);
        TextField due = new TextField(); due.setPromptText("Due yyyy-MM-dd");
        Button lend = new Button("Lend (admin)"), back = new Button("Mark selected returned");
        lend.setOnAction(e -> act(() -> {
            if (item.getValue() == null) throw new IllegalArgumentException("Pick an item.");
            service.lend(clubId(), user, item.getValue().getId(), members.getValue(), LocalDate.parse(due.getText().trim()));
            due.clear(); msg.setText("Lent."); loadClub();
        }));
        back.setOnAction(e -> act(() -> { service.giveBack(clubId(), user, loans.getSelectionModel().getSelectedItem()); msg.setText("Returned."); loadClub(); }));

        VBox box = new VBox(8, new HBox(8, newClub, create, all, join), new HBox(8, new Label("Your clubs:"), mine),
                new Label("Events"), events, new HBox(8, title, when, target, addEvent), attend,
                new Label("Equipment loans"), loans, new HBox(8, item, members, due, lend, back), msg);
        box.setPadding(new Insets(10));
        reload();
        return box;
    }

    private void reload() {
        act(() -> { all.setItems(FXCollections.observableArrayList(service.allClubs())); mine.setItems(FXCollections.observableArrayList(service.myClubs(user))); });
    }
    private void loadClub() throws Exception {
        if (mine.getValue() == null) return;
        int id = mine.getValue().clubId();
        events.getItems().setAll(service.events(id)); loans.getItems().setAll(service.loans(id));
        members.setItems(FXCollections.observableArrayList(service.members(id)));
    }
}
