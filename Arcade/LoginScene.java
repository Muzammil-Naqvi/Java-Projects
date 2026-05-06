package oops;
 
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.CheckBox;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.Separator;
import javafx.scene.control.TextField;
import javafx.scene.effect.DropShadow;
import javafx.scene.input.KeyCode;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.stage.Stage;
 
public class LoginScene {
 
    private final Scene scene;
    private final Stage stage;
    private int failedAttempts = 0;
    private AuthService auth = new AuthService();
 
    public LoginScene(Stage stage) {
        this.stage = stage;
        StackPane root = new StackPane();
        root.setStyle(ArcadeStyle.BG);
 
        VBox card = new VBox(16);
        card.setAlignment(Pos.CENTER);
        card.setMaxWidth(370);
        card.setStyle(ArcadeStyle.PANEL + "-fx-padding:42 50;");
        card.setEffect(new DropShadow(35, Color.web("#e94560", 0.45)));
 
        // ── Logo ──
        Label logo = new Label("🎮 ARCADE");
        logo.setStyle("-fx-text-fill:#e94560;-fx-font-size:34;-fx-font-weight:bold;");
        Label sub = new Label("MULTI-GAME SYSTEM");
        sub.setStyle("-fx-text-fill:#555577;-fx-font-size:11;-fx-letter-spacing:3;");
        VBox logoBox = new VBox(4, logo, sub);
        logoBox.setAlignment(Pos.CENTER);
 
        Separator sep = new Separator();
        sep.setStyle("-fx-background-color:#e94560;-fx-opacity:0.35;");
 
        // ── Fields ──
        Label uLbl = styledLabel("USERNAME");
        TextField userField = new TextField();
        userField.setPromptText("Enter username…");
        userField.setStyle(ArcadeStyle.FIELD);
        userField.setMaxWidth(Double.MAX_VALUE);
 
        Label pLbl = styledLabel("PASSWORD");
        PasswordField passField = new PasswordField();
        passField.setPromptText("Enter password…");
        passField.setStyle(ArcadeStyle.FIELD);
        passField.setMaxWidth(Double.MAX_VALUE);
 
        // ── Admin checkbox ──
        CheckBox adminCheck = new CheckBox("Register / Login as Admin");
        adminCheck.setStyle(
            "-fx-text-fill:#bd93f9;-fx-font-size:12;-fx-font-weight:bold;-fx-cursor:hand;"
        );
 
        Label errorLbl = new Label(" ");
        errorLbl.setStyle(ArcadeStyle.ERROR);
        errorLbl.setWrapText(true);
 
        // ── Buttons ──
        Button loginBtn = new Button("LOGIN");
        loginBtn.setStyle(ArcadeStyle.BTN_RED);
        loginBtn.setMaxWidth(Double.MAX_VALUE);
 
        Button signupBtn = new Button("CREATE ACCOUNT");
        signupBtn.setStyle(ArcadeStyle.BTN_OUTLINE);
        signupBtn.setMaxWidth(Double.MAX_VALUE);
 
        loginBtn.setOnAction(e ->
            doLogin(userField.getText(), passField.getText(), adminCheck.isSelected(), errorLbl, loginBtn));
        passField.setOnKeyPressed(e -> {
            if (e.getCode() == KeyCode.ENTER)
                doLogin(userField.getText(), passField.getText(), adminCheck.isSelected(), errorLbl, loginBtn);
        });
        signupBtn.setOnAction(e ->
            doSignup(userField.getText(), passField.getText(), adminCheck.isSelected(), errorLbl));
 
        card.getChildren().addAll(logoBox, sep, uLbl, userField, pLbl, passField, adminCheck, errorLbl, loginBtn, signupBtn);
 
        root.getChildren().add(card);
        scene = new Scene(root, 880, 650);
    }
 
    private Label styledLabel(String text) {
        Label l = new Label(text);
        l.setStyle(ArcadeStyle.LABEL_DIM + "-fx-font-weight:bold;-fx-font-size:11;");
        return l;
    }
 
    private void doLogin(String user, String pass, boolean wantsAdmin, Label err, Button btn) {
        if (failedAttempts >= 3) { err.setText("🔒 Account locked — too many failed attempts."); btn.setDisable(true); return; }
        if (user.isBlank() || pass.isBlank()) { err.setText("⚠ Please fill in both fields."); return; }
 
        User u = auth.login(user, pass);
        if (u != null) {
            if (u.isBanned()) { err.setText("🚫 Your account has been banned."); return; }
 
            // If checkbox is ticked, verify the account actually has admin role
            if (wantsAdmin && !u.getRole().equals("admin")) {
                err.setText("⛔ This account does not have admin privileges.");
                return;
            }
 
            SessionManager.getInstance().login(u.getUsername(), u.getRole().equals("admin"));
            stage.setScene(new MainMenuScene(stage).getScene());
        } else {
            failedAttempts++;
            int left = 3 - failedAttempts;
            if (left > 0) err.setText("❌ Invalid credentials. " + left + " attempt(s) left.");
            else { err.setText("🔒 Account locked."); btn.setDisable(true); }
        }
    }
 
    private void doSignup(String user, String pass, boolean isAdmin, Label err) {
        if (user.isBlank() || pass.isBlank()) { err.setText("⚠ Fill both fields to register."); return; }
        boolean ok = isAdmin ? auth.registerAdmin(user, pass) : auth.register(user, pass);
        if (ok) {
            err.setStyle(ArcadeStyle.SUCCESS);
            err.setText("✅ " + (isAdmin ? "Admin" : "Account") + " created! You can now log in.");
        } else {
            err.setText("❌ Username already taken.");
        }
    }
 
    public Scene getScene() { return scene; }
}