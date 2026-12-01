package library.app;

import javafx.application.Application;
import javafx.concurrent.Worker;
import javafx.scene.Scene;
import javafx.scene.web.WebEngine;
import javafx.scene.web.WebView;
import javafx.stage.Stage;
import netscape.javascript.JSObject;

public class App extends Application {
    @Override
    public void start(Stage stage) {
        WebView webView = new WebView();
        WebEngine engine = webView.getEngine();
        engine.setJavaScriptEnabled(true);
        engine.getLoadWorker().stateProperty().addListener((observable, oldState, newState) -> {
            if (newState == Worker.State.SUCCEEDED) {
                JSObject window = (JSObject) engine.executeScript("window");
                window.setMember("library", new LibraryBridge());
                engine.executeScript("window.initLibraryApp()");
            }
        });
        engine.load(App.class.getResource("index.html").toExternalForm());
        stage.setTitle("Stack & Story · Library Management");
        stage.setMinWidth(1000);
        stage.setMinHeight(700);
        stage.setScene(new Scene(webView, 1240, 820));
        stage.show();
    }

    public static void main(String[] args) { launch(args); }
}
