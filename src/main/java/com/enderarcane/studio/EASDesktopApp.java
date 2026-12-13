package com.enderarcane.studio;

import javafx.application.Application;
import javafx.application.Platform;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.media.Media;
import javafx.scene.media.MediaPlayer;
import javafx.scene.paint.Color;
import javafx.scene.web.WebEngine;
import javafx.scene.web.WebView;
import javafx.stage.FileChooser;
import javafx.stage.Stage;
import javafx.stage.StageStyle;
import javafx.util.Duration;

import java.awt.Desktop;
import java.io.File;
import java.net.URI;
import java.util.Optional;

/**
 * EnderArcane Studio Desktop
 * Black / Red / White theme shell around web tools + local instruments & player.
 * Single main class for simplicity; JavaFX required.
 */
public class EASDesktopApp extends Application {

    private static final String VERSION = "0.1.0-alpha";
    private static final String HOME_URL = "https://enderarcane.pages.dev/";
    private static final String LOOPER_URL = "https://userloopergen.enderarcanestudio.com.tr/";
    private static final String SAMPLES_REPO = "https://github.com/MageLordDev/eas-sound-samples";
    private static final String SUPPORT_URL = "https://help.enderarcanestudio.com.tr";
    private static final String CONTACT_MAIL = "mailto:enderarcanestudio@gmail.com";

    private Stage primaryStage;
    private BorderPane root;
    private WebView webView;
    private WebEngine engine;
    private Label statusLabel;
    private MediaPlayer mediaPlayer;
    private Label nowPlayingLabel;
    private Slider progressSlider;
    private Button playPauseBtn;

    // Theme colors
    private static final String BG = "#0d0d0d";
    private static final String PANEL = "#1a1a1a";
    private static final String ACCENT = "#e10600"; // red
    private static final String TEXT = "#f0f0f0";
    private static final String MUTED = "#888888";

    @Override
    public void start(Stage stage) {
        this.primaryStage = stage;
        stage.setTitle("EnderArcane Studio Desktop " + VERSION);
        stage.initStyle(StageStyle.DECORATED);

        try {
            root = new BorderPane();
            root.setStyle("-fx-background-color: " + BG + ";");

            // Top bar
            HBox topBar = buildTopBar();
            root.setTop(topBar);

            // Center: try WebView, fallback to label if it fails
            try {
                webView = new WebView();
                engine = webView.getEngine();
                engine.setUserAgent(engine.getUserAgent() + " EAS-Desktop/" + VERSION);
                engine.load(HOME_URL);
                root.setCenter(webView);
            } catch (Throwable webEx) {
                webEx.printStackTrace();
                Label fallback = new Label("WebView yüklenemedi.\n\nHata: " + webEx.getMessage() +
                        "\n\nYine de müzik çalar ve menüler çalışır.\nDetay için konsolu kontrol et.");
                fallback.setStyle("-fx-text-fill: " + TEXT + "; -fx-font-size: 16px; -fx-padding: 40;");
                fallback.setWrapText(true);
                root.setCenter(fallback);
            }

            // Bottom bar
            VBox bottom = buildBottomBar();
            root.setBottom(bottom);

            Scene scene = new Scene(root, 1280, 800);

            // CSS yükle – null kontrolü ile
            try {
                var cssUrl = getClass().getResource("/css/eas-theme.css");
                if (cssUrl != null) {
                    scene.getStylesheets().add(cssUrl.toExternalForm());
                } else {
                    System.err.println("UYARI: /css/eas-theme.css bulunamadı (JAR içinde yok)");
                }
            } catch (Exception cssEx) {
                cssEx.printStackTrace();
            }

            stage.setScene(scene);
            stage.setMinWidth(900);
            stage.setMinHeight(600);
            stage.show();

            if (statusLabel != null) {
                statusLabel.setText("Hazır · " + VERSION);
            }
        } catch (Throwable t) {
            t.printStackTrace();
            // Son çare: basit hata penceresi
            Label err = new Label("Kritik hata:\n" + t.toString());
            err.setStyle("-fx-text-fill: white; -fx-font-size: 14px; -fx-padding: 30; -fx-background-color: #1a1a1a;");
            err.setWrapText(true);
            Scene errScene = new Scene(new StackPane(err), 600, 400);
            stage.setScene(errScene);
            stage.show();
        }
    }

    private HBox buildTopBar() {
        HBox bar = new HBox(12);
        bar.setAlignment(Pos.CENTER_LEFT);
        bar.setPadding(new Insets(10, 16, 10, 16));
        bar.setStyle("-fx-background-color: " + PANEL + "; -fx-border-color: " + ACCENT + "; -fx-border-width: 0 0 2 0;");

        // Burger menu
        MenuButton burger = new MenuButton("☰");
        burger.setStyle("-fx-background-color: transparent; -fx-text-fill: " + TEXT + "; -fx-font-size: 18px;");
        burger.getItems().addAll(
                createMenuItem("Kullanım Koşulları", () -> openLegal("terms")),
                createMenuItem("Gizlilik", () -> openLegal("privacy")),
                new SeparatorMenuItem(),
                createToolsMenu(),
                new SeparatorMenuItem(),
                createMenuItem("Ayarlar", this::showSettings),
                createMenuItem("Destek", () -> openExternal(SUPPORT_URL)),
                createMenuItem("İletişim", () -> openExternal(CONTACT_MAIL)),
                new SeparatorMenuItem(),
                createMenuItem("Hakkında", this::showAbout),
                createMenuItem("Çıkış", Platform::exit)
        );

        Label title = new Label("ENDER ARCANE STUDIO");
        title.setStyle("-fx-text-fill: " + ACCENT + "; -fx-font-size: 16px; -fx-font-weight: bold; -fx-letter-spacing: 1px;");

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        statusLabel = new Label("Yükleniyor...");
        statusLabel.setStyle("-fx-text-fill: " + MUTED + "; -fx-font-size: 12px;");

        bar.getChildren().addAll(burger, title, spacer, statusLabel);
        return bar;
    }

    private Menu createToolsMenu() {
        Menu tools = new Menu("Araçlar");
        tools.getItems().addAll(
                createMenuItem("Ana Sayfa (Web)", () -> loadUrl(HOME_URL)),
                createMenuItem("User Looper Gen / Audio Production", () -> loadUrl(LOOPER_URL)),
                createMenuItem("Ses Örnekleri (GitHub)", () -> loadUrl(SAMPLES_REPO)),
                new SeparatorMenuItem(),
                createMenuItem("Yerel Müzik Çalar", this::focusPlayer),
                createMenuItem("Enstrüman Tarayıcı", this::showInstrumentBrowser)
        );
        return tools;
    }

    private MenuItem createMenuItem(String text, Runnable action) {
        MenuItem item = new MenuItem(text);
        item.setOnAction(e -> action.run());
        return item;
    }

    private VBox buildBottomBar() {
        VBox box = new VBox(6);
        box.setPadding(new Insets(8, 16, 12, 16));
        box.setStyle("-fx-background-color: " + PANEL + "; -fx-border-color: " + ACCENT + "; -fx-border-width: 2 0 0 0;");

        // Player row
        HBox playerRow = new HBox(12);
        playerRow.setAlignment(Pos.CENTER_LEFT);

        playPauseBtn = new Button("▶");
        playPauseBtn.setStyle(buttonStyle());
        playPauseBtn.setOnAction(e -> togglePlay());

        Button stopBtn = new Button("⏹");
        stopBtn.setStyle(buttonStyle());
        stopBtn.setOnAction(e -> stopPlayback());

        Button openBtn = new Button("📂 Aç");
        openBtn.setStyle(buttonStyle());
        openBtn.setOnAction(e -> openAudioFile());

        nowPlayingLabel = new Label("Müzik çalar hazır — dosya seçin");
        nowPlayingLabel.setStyle("-fx-text-fill: " + TEXT + "; -fx-font-size: 13px;");
        HBox.setHgrow(nowPlayingLabel, Priority.ALWAYS);

        progressSlider = new Slider(0, 100, 0);
        progressSlider.setPrefWidth(220);
        progressSlider.setDisable(true);

        playerRow.getChildren().addAll(playPauseBtn, stopBtn, openBtn, nowPlayingLabel, progressSlider);

        // Navigation icons row (as requested: 🎧  +  📂 )
        HBox navRow = new HBox(40);
        navRow.setAlignment(Pos.CENTER);
        navRow.setPadding(new Insets(6, 0, 0, 0));

        Button playerNav = iconButton("🎧", "Müzik Çalar");
        playerNav.setOnAction(e -> focusPlayer());

        Button studioNav = iconButton("＋", "Stüdyo / Looper");
        studioNav.setOnAction(e -> loadUrl(LOOPER_URL));

        Button filesNav = iconButton("📂", "Dosyalar / Örnekler");
        filesNav.setOnAction(e -> showInstrumentBrowser());

        Button webNav = iconButton("🌐", "Web Ana Sayfa");
        webNav.setOnAction(e -> loadUrl(HOME_URL));

        Button learnNav = iconButton("❓", "Kullanmayı Öğren");
        learnNav.setOnAction(e -> loadUrl(LOOPER_URL + "details/"));

        navRow.getChildren().addAll(playerNav, studioNav, filesNav, webNav, learnNav);

        box.getChildren().addAll(playerRow, navRow);
        return box;
    }

    private Button iconButton(String emoji, String tooltip) {
        Button b = new Button(emoji);
        b.setStyle("-fx-background-color: #2a2a2a; -fx-text-fill: " + TEXT + "; -fx-font-size: 22px; " +
                "-fx-background-radius: 12; -fx-padding: 8 18; -fx-cursor: hand;");
        b.setTooltip(new Tooltip(tooltip));
        b.setOnMouseEntered(e -> b.setStyle("-fx-background-color: " + ACCENT + "; -fx-text-fill: white; -fx-font-size: 22px; " +
                "-fx-background-radius: 12; -fx-padding: 8 18; -fx-cursor: hand;"));
        b.setOnMouseExited(e -> b.setStyle("-fx-background-color: #2a2a2a; -fx-text-fill: " + TEXT + "; -fx-font-size: 22px; " +
                "-fx-background-radius: 12; -fx-padding: 8 18; -fx-cursor: hand;"));
        return b;
    }

    private String buttonStyle() {
        return "-fx-background-color: #2a2a2a; -fx-text-fill: " + TEXT + "; -fx-background-radius: 6; -fx-cursor: hand;";
    }

    private void loadUrl(String url) {
        engine.load(url);
        statusLabel.setText("Yükleniyor: " + url);
        engine.getLoadWorker().stateProperty().addListener((obs, old, state) -> {
            if (state == javafx.concurrent.Worker.State.SUCCEEDED) {
                statusLabel.setText("Hazır");
            } else if (state == javafx.concurrent.Worker.State.FAILED) {
                statusLabel.setText("Yükleme hatası");
            }
        });
    }

    private void openExternal(String uri) {
        try {
            if (Desktop.isDesktopSupported()) {
                Desktop.getDesktop().browse(new URI(uri));
            } else {
                engine.load(uri.startsWith("mailto:") ? "https://mail.google.com/" : uri);
            }
        } catch (Exception ex) {
            statusLabel.setText("Açılamadı: " + ex.getMessage());
        }
    }

    private void openLegal(String type) {
        // Placeholder pages – can point to real pages later
        String html = """
            <html><body style="background:#0d0d0d;color:#f0f0f0;font-family:sans-serif;padding:40px;">
            <h1 style="color:#e10600;">%s</h1>
            <p>EnderArcane Studio Desktop – %s</p>
            <p>Web sürümü için: <a href="%s" style="color:#e10600;">%s</a></p>
            <p style="color:#888;">Bu masaüstü uygulaması web araçlarının bir kabuğudur. Gizlilik ve kullanım koşulları web platformu ile aynıdır.</p>
            </body></html>
            """.formatted(
                type.equals("terms") ? "Kullanım Koşulları" : "Gizlilik Politikası",
                type.equals("terms") ? "Kullanım Koşulları" : "Gizlilik",
                LOOPER_URL + "details/", LOOPER_URL + "details/"
        );
        engine.loadContent(html);
        statusLabel.setText(type.equals("terms") ? "Kullanım Koşulları" : "Gizlilik");
    }

    private void showSettings() {
        Dialog<Void> dlg = new Dialog<>();
        dlg.setTitle("Ayarlar");
        dlg.setHeaderText("EnderArcane Studio Ayarları");
        dlg.getDialogPane().getButtonTypes().add(ButtonType.CLOSE);

        VBox content = new VBox(12);
        content.setPadding(new Insets(16));
        content.setStyle("-fx-background-color: " + PANEL + ";");

        content.getChildren().addAll(
                new Label("Tema: Siyah-Kırmızı-Beyaz (sabit)"),
                new Label("Dosya yönetimi: Yerel medya oynatıcı + WebView indirmeleri"),
                new Label("Müzik yeniden tarama: 📂 butonu ile manuel"),
                new CheckBox("Bildirimler (yakında)"),
                new CheckBox("Mikrofon erişimi (web araçlarında istenir)"),
                new Label("Not: Java WebView tarayıcı izinlerini kullanır.")
        );

        dlg.getDialogPane().setContent(content);
        dlg.getDialogPane().setStyle("-fx-background-color: " + PANEL + ";");
        dlg.showAndWait();
    }

    private void showAbout() {
        Alert a = new Alert(Alert.AlertType.INFORMATION);
        a.setTitle("Hakkında");
        a.setHeaderText("EnderArcane Studio Desktop " + VERSION);
        a.setContentText("""
                İki kişilik bağımsız stüdyo – MageLordDev & CrimsonSorcerer
                
                Bu uygulama web araçlarını (User Looper Gen vb.) ve yerel enstrüman/örnek yönetimini bir araya getirir.
                
                Renk teması: Siyah · Kırmızı · Beyaz
                
                İletişim: enderarcanestudio@gmail.com
                Web: https://enderarcane.pages.dev/
                """);
        a.showAndWait();
    }

    private void focusPlayer() {
        // Keep webview, just highlight status
        statusLabel.setText("Müzik çalar odakta — 📂 ile dosya açın");
        if (mediaPlayer != null) {
            nowPlayingLabel.setText("Çalıyor / Duraklatıldı");
        }
    }

    private void showInstrumentBrowser() {
        // Simple dialog listing known instruments from samples repo concept
        Dialog<Void> dlg = new Dialog<>();
        dlg.setTitle("Enstrüman & Örnek Tarayıcı");
        dlg.setHeaderText("eas-sound-samples (GitHub)");
        dlg.getDialogPane().getButtonTypes().addAll(
                new ButtonType("GitHub'da Aç", ButtonBar.ButtonData.OK_DONE),
                ButtonType.CLOSE
        );

        ListView<String> list = new ListView<>();
        list.getItems().addAll(
                "🎹 Piano (88-key A0–C8)",
                "🎻 Violin / Viola / Cello",
                "🎺 Brass & Winds",
                "🎸 Guitar (acoustic / electric / nylon / steel)",
                "🥁 Percussion",
                "Bass (finger / picked / character)",
                "VCSL Orchestral / World (CC0)",
                "Meta Open Sound Guitar",
                "— Tüm örnekler için GitHub reposunu ziyaret edin —"
        );
        list.setPrefHeight(280);

        VBox box = new VBox(10, new Label("Yerel indirme ve SFZ/SF2 desteği sonraki sürümlerde eklenecek."), list);
        box.setPadding(new Insets(12));
        dlg.getDialogPane().setContent(box);

        Optional<ButtonType> res = dlg.showAndWait();
        if (res.isPresent() && res.get().getButtonData() == ButtonBar.ButtonData.OK_DONE) {
            openExternal(SAMPLES_REPO);
        }
    }

    private void openAudioFile() {
        FileChooser fc = new FileChooser();
        fc.setTitle("Ses dosyası seç");
        fc.getExtensionFilters().addAll(
                new FileChooser.ExtensionFilter("Ses", "*.mp3", "*.wav", "*.ogg", "*.m4a", "*.flac", "*.aiff"),
                new FileChooser.ExtensionFilter("Tümü", "*.*")
        );
        File f = fc.showOpenDialog(primaryStage);
        if (f != null) {
            playFile(f);
        }
    }

    private void playFile(File f) {
        stopPlayback();
        try {
            Media media = new Media(f.toURI().toString());
            mediaPlayer = new MediaPlayer(media);
            mediaPlayer.setOnReady(() -> {
                nowPlayingLabel.setText("▶ " + f.getName());
                progressSlider.setDisable(false);
                progressSlider.setMax(mediaPlayer.getTotalDuration().toSeconds());
                playPauseBtn.setText("⏸");
            });
            mediaPlayer.currentTimeProperty().addListener((obs, old, cur) -> {
                if (!progressSlider.isValueChanging()) {
                    progressSlider.setValue(cur.toSeconds());
                }
            });
            progressSlider.valueChangingProperty().addListener((obs, was, changing) -> {
                if (!changing && mediaPlayer != null) {
                    mediaPlayer.seek(Duration.seconds(progressSlider.getValue()));
                }
            });
            mediaPlayer.setOnEndOfMedia(() -> {
                playPauseBtn.setText("▶");
                progressSlider.setValue(0);
            });
            mediaPlayer.play();
            statusLabel.setText("Çalınıyor: " + f.getName());
        } catch (Exception ex) {
            nowPlayingLabel.setText("Hata: " + ex.getMessage());
            statusLabel.setText("Medya hatası");
        }
    }

    private void togglePlay() {
        if (mediaPlayer == null) {
            openAudioFile();
            return;
        }
        if (mediaPlayer.getStatus() == MediaPlayer.Status.PLAYING) {
            mediaPlayer.pause();
            playPauseBtn.setText("▶");
        } else {
            mediaPlayer.play();
            playPauseBtn.setText("⏸");
        }
    }

    private void stopPlayback() {
        if (mediaPlayer != null) {
            mediaPlayer.stop();
            mediaPlayer.dispose();
            mediaPlayer = null;
        }
        playPauseBtn.setText("▶");
        progressSlider.setValue(0);
        progressSlider.setDisable(true);
        nowPlayingLabel.setText("Müzik çalar hazır — dosya seçin");
    }

    @Override
    public void stop() {
        stopPlayback();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
