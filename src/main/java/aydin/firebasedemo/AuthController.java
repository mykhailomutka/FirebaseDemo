package aydin.firebasedemo;

import com.google.api.core.ApiFuture;
import com.google.cloud.firestore.DocumentReference;
import com.google.cloud.firestore.Firestore;
import com.google.cloud.firestore.WriteResult;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseAuthException;
import com.google.firebase.auth.UserRecord;
import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;

import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.time.Duration;
import java.util.Map;
import java.util.concurrent.CompletableFuture;

public class AuthController {

    @FXML private TextField emailField;
    @FXML private PasswordField passwordField;
    @FXML private Label statusLabel;

    private static final String API_KEY = "AIzaSyCasyMXf3U_6uOkdHChcmQv3fsCKqupHHo";

    @FXML
    private void registerClicked() {
        String email = safeTrim(emailField.getText());
        String password = passwordField.getText();
        if (email.isEmpty() || password.isEmpty()) {
            setStatus("Email and password required.");
            return;
        }
        CompletableFuture.runAsync(() -> {
            try {
                UserRecord.CreateRequest req = new UserRecord.CreateRequest().setEmail(email).setPassword(password);
                UserRecord u = FirebaseAuth.getInstance().createUser(req);
                try { savePasswordHash(email, password); } catch (Exception ignored) {}
                setStatus("Registered: " + u.getUid());
            } catch (FirebaseAuthException e) {
                setStatus("Register error: " + e.getAuthErrorCode());
            } catch (Exception e) {
                setStatus("Register error: " + e.getMessage());
            }
        });
    }

    @FXML
    private void signInClicked() {
        String email = safeTrim(emailField.getText());
        String password = passwordField.getText();
        if (email.isEmpty() || password.isEmpty()) {
            setStatus("Email and password required.");
            return;
        }
        callAuthEndpoint("signInWithPassword", email, password).thenAccept(r -> {
            if (r.ok) {
                setStatus("Signed in ✔");
                goToDataScreen();
            } else {
                setStatus("Sign in failed: " + r.status + " " + trimBody(r.body));
            }
        });
    }

    private static final class Result {
        final boolean ok; final int status; final String body;
        Result(boolean ok, int status, String body) { this.ok = ok; this.status = status; this.body = body; }
    }

    private CompletableFuture<Result> callAuthEndpoint(String method, String email, String password) {
        return CompletableFuture.supplyAsync(() -> {
            try {
                HttpClient client = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(10)).build();
                String safeKey = URLEncoder.encode(API_KEY.trim(), StandardCharsets.UTF_8);
                String url = "https://identitytoolkit.googleapis.com/v1/accounts:" + method + "?key=" + safeKey;
                String body = "{\"email\":\"" + esc(email) + "\",\"password\":\"" + esc(password) + "\",\"returnSecureToken\":true}";
                HttpRequest req = HttpRequest.newBuilder(URI.create(url))
                        .timeout(Duration.ofSeconds(15))
                        .header("Content-Type", "application/json")
                        .POST(HttpRequest.BodyPublishers.ofString(body))
                        .build();
                HttpResponse<String> resp = client.send(req, HttpResponse.BodyHandlers.ofString());
                boolean ok = resp.statusCode() == 200 && resp.body().contains("\"idToken\"");
                return new Result(ok, resp.statusCode(), resp.body());
            } catch (Exception ex) {
                return new Result(false, -1, ex.getMessage());
            }
        });
    }

    private void savePasswordHash(String email, String password) throws Exception {
        String hash = sha256(password);
        Firestore db = DemoApp.fstore;
        DocumentReference doc = db.collection("Users").document(email);
        Map<String, Object> data = Map.of("email", email, "passwordHash", hash, "createdAt", System.currentTimeMillis());
        ApiFuture<WriteResult> f = doc.set(data);
        f.get();
    }

    private static String sha256(String value) throws Exception {
        MessageDigest md = MessageDigest.getInstance("SHA-256");
        byte[] buf = md.digest(value.getBytes(StandardCharsets.UTF_8));
        StringBuilder sb = new StringBuilder();
        for (byte b : buf) sb.append(String.format("%02x", b));
        return sb.toString();
    }

    private static String esc(String s) { return s.replace("\\", "\\\\").replace("\"", "\\\""); }

    private void setStatus(String msg) { Platform.runLater(() -> { if (statusLabel != null) statusLabel.setText(msg); }); }

    private void goToDataScreen() {
        Platform.runLater(() -> {
            try { DemoApp.setRoot("primary"); } catch (Exception e) { setStatus("Load error: " + e.getMessage()); }
        });
    }

    private static String safeTrim(String s) { return s == null ? "" : s.trim(); }

    private static String trimBody(String b) {
        if (b == null) return "";
        String t = b.replaceAll("\\s+", " ");
        return t.length() > 140 ? t.substring(0, 140) + "…" : t;
    }
}
