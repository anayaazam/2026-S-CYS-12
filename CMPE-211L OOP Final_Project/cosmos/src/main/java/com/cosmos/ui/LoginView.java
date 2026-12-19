package com.cosmos.ui;

import com.cosmos.dao.jdbc.JdbcUserDao;
import com.cosmos.model.User;
import com.cosmos.service.AuthService;
import java.util.function.Consumer;
import javafx.geometry.Insets;
import javafx.scene.control.*;
import javafx.scene.layout.*;

public class LoginView {
    public VBox build(Consumer<User> onLogin) {
        AuthService auth = new AuthService(new JdbcUserDao());
        TextField name = new TextField(); name.setPromptText("Username");
        PasswordField pass = new PasswordField(); pass.setPromptText("Password (8+ characters)");
        Label msg = new Label();
        Button login = new Button("Log in"), register = new Button("Register");
        login.setOnAction(e -> attempt(msg, () -> onLogin.accept(auth.login(name.getText().trim(), pass.getText()))));
        register.setOnAction(e -> attempt(msg, () -> onLogin.accept(auth.register(name.getText().trim(), pass.getText()))));
        VBox box = new VBox(10, new Label("Cosmos - sign in"), name, pass, new HBox(8, login, register), msg);
        box.setPadding(new Insets(16));
        return box;
    }

    private interface Action { void run() throws Exception; }
    private static void attempt(Label msg, Action a) {
        try { a.run(); } catch (Exception ex) { msg.setText(ex.getMessage()); }
    }
}
