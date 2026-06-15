import javafx.animation.FadeTransition;
import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.geometry.Pos;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.control.Button;
import javafx.scene.control.Label;

import javafx.scene.control.Slider;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.control.ToggleButton;
import javafx.scene.control.Tooltip;
import javafx.scene.input.Clipboard;
import javafx.scene.input.ClipboardContent;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.util.Duration;
import java.net.URL;
import java.util.ResourceBundle;

public class MainController implements Initializable {

    @FXML private TextArea     inputArea;
    @FXML private TextArea     outputArea;
    @FXML private Slider       keySlider;
    @FXML private Label        keyLabel;
    @FXML private Label        keyHintLabel;
    @FXML private ToggleButton btnCaesar;
    @FXML private ToggleButton btnVigenere;
    @FXML private ToggleButton btnRot13;
    @FXML private TextField    vigKeyField;
    @FXML private VBox         vigKeyBox;
    @FXML private VBox         keySliderBox;
    @FXML private Button       btnEncrypt;
    @FXML private Button       btnDecrypt;
    @FXML private Button       btnBrute;
    @FXML private Button       btnCopy;
    @FXML private Button       btnClear;
    @FXML private Label        statChars;
    @FXML private Label        statWords;
    @FXML private Label        statLetters;
    @FXML private Label        statSymbols;
    @FXML private Canvas       cipherWheel;
    @FXML private VBox         brutePanel;
    @FXML private VBox         bruteList;
    @FXML private HBox         freqBars;
    @FXML private Label        toastLabel;

    private String currentAlgo = "caesar";

    @Override
    public void initialize(URL url, ResourceBundle rb) {

        keySlider.valueProperty().addListener((obs, oldV, newV) -> {
            int k = newV.intValue();
            keyLabel.setText(String.valueOf(k));
            keyHintLabel.setText("A -> " + (char)('A' + k % 26));
            drawWheel(k);
            autoProcess();
        });

        inputArea.textProperty().addListener((obs, o, n) -> {
            autoProcess();
            updateStats(n);
        });

        vigKeyField.textProperty().addListener((obs, o, n) -> autoProcess());

        drawWheel(3);
        keyLabel.setText("3");
        keyHintLabel.setText("A -> D");
        brutePanel.setVisible(false);
        brutePanel.setManaged(false);
    }

    // ── Algorithm buttons ────────────────────────────────────

    @FXML
    private void onCaesar() {
        currentAlgo = "caesar";
        showSlider(true);
        showVigKey(false);
        brutePanel.setVisible(false);
        brutePanel.setManaged(false);
        autoProcess();
    }

    @FXML
    private void onVigenere() {
        currentAlgo = "vigenere";
        showSlider(false);
        showVigKey(true);
        brutePanel.setVisible(false);
        brutePanel.setManaged(false);
        autoProcess();
    }

    @FXML
    private void onRot13() {
        currentAlgo = "rot13";
        showSlider(false);
        showVigKey(false);
        brutePanel.setVisible(false);
        brutePanel.setManaged(false);
        autoProcess();
    }

    private void showSlider(boolean b) {
        keySliderBox.setVisible(b);
        keySliderBox.setManaged(b);
    }

    private void showVigKey(boolean b) {
        vigKeyBox.setVisible(b);
        vigKeyBox.setManaged(b);
    }

    // ── Action buttons ───────────────────────────────────────

    @FXML
    private void onEncrypt() {
        String text = inputArea.getText();
        if (text == null || text.trim().isEmpty()) {
            showToast("Please enter some text first!");
            return;
        }
        String result = runEncrypt(text);
        outputArea.setText(result);
        updateFreqBars(result);
        updateStats(text);
        brutePanel.setVisible(false);
        brutePanel.setManaged(false);
    }

    @FXML
    private void onDecrypt() {
        String text = inputArea.getText();
        if (text == null || text.trim().isEmpty()) {
            showToast("Please enter some text first!");
            return;
        }
        String result = runDecrypt(text);
        outputArea.setText(result);
        updateFreqBars(result);
        updateStats(text);
        brutePanel.setVisible(false);
        brutePanel.setManaged(false);
    }

    @FXML
    private void onBruteForce() {
        String text = inputArea.getText();
        if (text == null || text.trim().isEmpty()) {
            showToast("Please enter cipher text first!");
            return;
        }

        String[][] results = CaesarCipher.bruteForce(text);
        bruteList.getChildren().clear();

        for (int i = 0; i < results.length; i++) {
            HBox hbox = new HBox(12);
            hbox.getStyleClass().add("brute-row");
            hbox.setAlignment(Pos.CENTER_LEFT);

            Label keyLbl = new Label(results[i][0]);
            keyLbl.getStyleClass().add("brute-key");
            keyLbl.setMinWidth(60);

            Label textLbl = new Label(results[i][1]);
            textLbl.getStyleClass().add("brute-text");
            textLbl.setWrapText(true);

            hbox.getChildren().addAll(keyLbl, textLbl);
            bruteList.getChildren().add(hbox);
        }

        brutePanel.setVisible(true);
        brutePanel.setManaged(true);
    }

    @FXML
    private void onCopy() {
        String out = outputArea.getText();
        if (out == null || out.trim().isEmpty()) {
            showToast("Nothing to copy yet!");
            return;
        }
        Clipboard cb = Clipboard.getSystemClipboard();
        ClipboardContent content = new ClipboardContent();
        content.putString(out);
        cb.setContent(content);
        btnCopy.setText("Copied!");
        Timeline t = new Timeline(
            new KeyFrame(Duration.seconds(2), e -> btnCopy.setText("Copy"))
        );
        t.play();
    }

    @FXML
    private void onClear() {
        inputArea.clear();
        outputArea.clear();
        brutePanel.setVisible(false);
        brutePanel.setManaged(false);
        updateStats("");
        updateFreqBars("");
    }

    // ── Internal helpers ─────────────────────────────────────

    private void autoProcess() {
        String text = inputArea.getText();
        if (text == null || text.trim().isEmpty()) {
            outputArea.clear();
            updateFreqBars("");
            return;
        }
        String result = runEncrypt(text);
        outputArea.setText(result);
        updateFreqBars(result);
    }

    private String runEncrypt(String text) {
        int key = (int) keySlider.getValue();
        if (currentAlgo.equals("vigenere")) {
            return CaesarCipher.vigenereEncrypt(text, vigKeyField.getText());
        } else if (currentAlgo.equals("rot13")) {
            return CaesarCipher.encrypt(text, 13);
        } else {
            return CaesarCipher.encrypt(text, key);
        }
    }

    private String runDecrypt(String text) {
        int key = (int) keySlider.getValue();
        if (currentAlgo.equals("vigenere")) {
            return CaesarCipher.vigenereDecrypt(text, vigKeyField.getText());
        } else if (currentAlgo.equals("rot13")) {
            return CaesarCipher.encrypt(text, 13);
        } else {
            return CaesarCipher.decrypt(text, key);
        }
    }

    // ── Stats ────────────────────────────────────────────────

    private void updateStats(String text) {
        if (text == null) text = "";
        statChars.setText(String.valueOf(text.length()));

        if (text.trim().isEmpty()) {
            statWords.setText("0");
        } else {
            statWords.setText(String.valueOf(text.trim().split("\\s+").length));
        }

        int letters = 0;
        int symbols = 0;
        for (int i = 0; i < text.length(); i++) {
            char c = text.charAt(i);
            if (Character.isLetter(c)) letters++;
            else if (!Character.isLetterOrDigit(c)) symbols++;
        }
        statLetters.setText(String.valueOf(letters));
        statSymbols.setText(String.valueOf(symbols));
    }

    // ── Frequency bars ───────────────────────────────────────

    private void updateFreqBars(String text) {
        int[] freq = CaesarCipher.letterFrequency(text != null ? text : "");
        int max = 1;
        for (int f : freq) if (f > max) max = f;

        freqBars.getChildren().clear();
        for (int i = 0; i < 26; i++) {
            double pct = (double) freq[i] / max;

            VBox bar = new VBox();
            bar.setAlignment(Pos.BOTTOM_CENTER);
            bar.setPrefWidth(14);
            bar.setPrefHeight(60);

            Region fill = new Region();
            fill.setPrefWidth(10);
            fill.setPrefHeight(pct * 55);
            String color = pct > 0.6 ? "#00d4ff" : "#7c3aed";
            fill.setStyle("-fx-background-color: " + color + "; -fx-background-radius: 2;");

            Tooltip tip = new Tooltip(String.valueOf((char)('A' + i)) + ": " + freq[i]);
            Tooltip.install(bar, tip);
            bar.getChildren().add(fill);
            freqBars.getChildren().add(bar);
        }
    }

    // ── Cipher Wheel ─────────────────────────────────────────

    private void drawWheel(int shift) {
        GraphicsContext gc = cipherWheel.getGraphicsContext2D();
        double w  = cipherWheel.getWidth();
        double h  = cipherWheel.getHeight();
        double cx = w / 2;
        double cy = h / 2;
        double outerR = cx - 10;
        double innerR = cx - 32;

        gc.clearRect(0, 0, w, h);

        gc.setStroke(Color.web("#1e3a5f"));
        gc.setLineWidth(1);
        gc.strokeOval(cx - outerR, cy - outerR, outerR * 2, outerR * 2);
        gc.strokeOval(cx - innerR, cy - innerR, innerR * 2, innerR * 2);

        String alpha = "ABCDEFGHIJKLMNOPQRSTUVWXYZ";

        for (int i = 0; i < 26; i++) {
            double angle = (i / 26.0) * 2 * Math.PI - Math.PI / 2;

            double ox = cx + (outerR - 10) * Math.cos(angle);
            double oy = cy + (outerR - 10) * Math.sin(angle);
            gc.setFont(Font.font("Monospace", FontWeight.NORMAL, 9));
            gc.setFill(i == 0 ? Color.web("#00d4ff") : Color.web("#4b5563"));
            gc.fillText(String.valueOf(alpha.charAt(i)), ox - 4, oy + 4);

            double ix = cx + (innerR - 10) * Math.cos(angle);
            double iy = cy + (innerR - 10) * Math.sin(angle);
            gc.setFill(i == 0 ? Color.web("#f59e0b") : Color.web("#374151"));
            gc.fillText(String.valueOf(alpha.charAt((i + shift) % 26)), ix - 4, iy + 4);
        }

        gc.setFill(Color.web("#00d4ff"));
        gc.fillOval(cx - 4, cy - 4, 8, 8);
    }

    // ── Toast ────────────────────────────────────────────────

    private void showToast(String msg) {
        toastLabel.setText(msg);
        toastLabel.setVisible(true);

        FadeTransition ft = new FadeTransition(Duration.millis(300), toastLabel);
        ft.setFromValue(0);
        ft.setToValue(1);
        ft.play();

        Timeline hide = new Timeline(new KeyFrame(Duration.seconds(2.5), e -> {
            FadeTransition out = new FadeTransition(Duration.millis(400), toastLabel);
            out.setFromValue(1);
            out.setToValue(0);
            out.setOnFinished(ev -> toastLabel.setVisible(false));
            out.play();
        }));
        hide.play();
    }
}