package aydin.firebasedemo;

import com.google.api.core.ApiFuture;
import com.google.cloud.firestore.*;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;

import java.util.*;
import java.util.concurrent.ExecutionException;

public class PrimaryController {


    @FXML private TextField nameTextField;
    @FXML private TextField ageTextField;
    @FXML private TextField phoneTextField;
    @FXML private Button readButton;
    @FXML private Button writeButton;
    @FXML private TextArea outputTextArea;


    private static final String PERSONS_COLLECTION = "Persons";



    @FXML
    private void readButtonClicked() {
        clearOutput();
        appendLine("Reading persons from Firestore...");

        try {
            Firestore db = DemoApp.fstore;
            ApiFuture<QuerySnapshot> future = db.collection(PERSONS_COLLECTION).get();
            QuerySnapshot snapshot = future.get();
            List<QueryDocumentSnapshot> docs = snapshot.getDocuments();

            if (docs.isEmpty()) {
                appendLine("No persons found.");
                return;
            }


            StringBuilder sb = new StringBuilder();
            for (QueryDocumentSnapshot doc : docs) {
                String name = doc.getString("Name");
                Number ageNum = (Number) doc.get("Age");
                String phone = doc.getString("PhoneNumber");

                int age = (ageNum == null) ? 0 : ageNum.intValue();
                sb.append(String.format("Name: %s, Age: %d, Phone: %s%n",
                        (name == null ? "(unknown)" : name),
                        age,
                        (phone == null ? "(none)" : phone)));
            }
            append(sb.toString());

        } catch (InterruptedException ie) {
            Thread.currentThread().interrupt();
            appendLine("Interrupted while reading: " + ie.getMessage());
        } catch (ExecutionException ee) {
            appendLine("Failed to read: " + ee.getMessage());
        } catch (Exception ex) {
            appendLine("Unexpected error: " + ex.getMessage());
        }
    }

    @FXML
    private void writeButtonClicked() {
        clearOutput();

        String name = trimOrNull(nameTextField.getText());
        String ageStr = trimOrNull(ageTextField.getText());
        String phone = trimOrNull(phoneTextField.getText());

        if (name == null || ageStr == null) {
            appendLine("Name and age are required.");
            return;
        }

        int age;
        try {
            age = Integer.parseInt(ageStr);
            if (age < 0) {
                appendLine("Age must be non-negative.");
                return;
            }
        } catch (NumberFormatException nfe) {
            appendLine("Age must be a valid integer.");
            return;
        }

        try {
            addData(name, age, phone);
            appendLine("Person saved ✔");
        } catch (Exception ex) {
            appendLine("Failed to write: " + ex.getMessage());
        }
    }



    private void addData(String name, int age, String phone) throws ExecutionException, InterruptedException {
        Firestore db = DemoApp.fstore;

        DocumentReference docRef = db.collection(PERSONS_COLLECTION)
                .document(UUID.randomUUID().toString());

        Map<String, Object> data = new HashMap<>();
        data.put("Name", name);
        data.put("Age", age);
        data.put("PhoneNumber", phone);

        ApiFuture<WriteResult> result = docRef.set(data);
        result.get();
    }



    private void clearOutput() {
        if (outputTextArea != null) outputTextArea.clear();
    }

    private void append(String text) {
        if (outputTextArea != null) outputTextArea.appendText(text);
    }

    private void appendLine(String line) {
        append(line + System.lineSeparator());
    }

    private static String trimOrNull(String s) {
        if (s == null) return null;
        String t = s.trim();
        return t.isEmpty() ? null : t;
    }
}

