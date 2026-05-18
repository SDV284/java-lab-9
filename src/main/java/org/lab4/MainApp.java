package org.lab4;

import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.stage.Stage;
import java.util.UUID;

public class MainApp extends Application {
    private Store store = new Store();
    private ListView<Phone> listView = new ListView<>();
    private TextArea detailArea = new TextArea();

    @Override
    public void start(Stage primaryStage) {
        store.setInventory(FileService.loadFromFile());

        // --- 1. ФОРМА ДОДАВАННЯ (Зліва) ---
        VBox addForm = new VBox(10);
        addForm.setPadding(new Insets(15));
        addForm.setStyle("-fx-background-color: #f4f4f4; -fx-border-color: #ddd;");

        Label headLabel = new Label("ДОДАТИ ПРИСТРІЙ");
        headLabel.setStyle("-fx-font-weight: bold;");

        TextField brandF = new TextField(); brandF.setPromptText("Бренд");
        TextField modelF = new TextField(); modelF.setPromptText("Модель");
        TextField priceF = new TextField(); priceF.setPromptText("Ціна");

        ComboBox<String> typeBox = new ComboBox<>();
        typeBox.getItems().addAll("SmartPhone", "KeypadPhone", "RuggedPhone");
        typeBox.setValue("SmartPhone");

        Button addButton = new Button("Додати до бази");
        addButton.setMaxWidth(Double.MAX_VALUE);

        addForm.getChildren().addAll(headLabel, brandF, modelF, priceF, typeBox, addButton);

        // --- 2. СПИСОК КОЛЕКЦІЇ (Центр) ---
        VBox listSection = new VBox(10);
        listSection.setPadding(new Insets(15));
        Label listLabel = new Label("СПИСОК (Короткий вивід)");
        listLabel.setStyle("-fx-font-weight: bold;");
        listView.setPrefHeight(200);

        for (StoreItem item : store.getInventory()) {
            listView.getItems().add(item.getPhone());
        }

        listSection.getChildren().addAll(listLabel, listView);

        // --- 3. ПОШУК ЗА UUID (Знизу) ---
        VBox searchSection = new VBox(10);
        searchSection.setPadding(new Insets(15));
        searchSection.setStyle("-fx-background-color: #eef;");

        TextField searchIdField = new TextField();
        searchIdField.setPromptText("Вставте повний UUID");
        Button searchBtn = new Button("ЗНАЙТИ ПОВНУ ІНФОРМАЦІЮ");

        detailArea.setEditable(false);
        detailArea.setPrefHeight(100);
        detailArea.setPromptText("Тут з'являться детальні дані про об'єкт...");

        searchSection.getChildren().addAll(new Label("ПОШУК ЗА UUID:"), searchIdField, searchBtn, detailArea);

        // --- ЛОГІКА КНОПОК ---
        addButton.setOnAction(e -> {
            try {
                String brand = brandF.getText();
                String model = modelF.getText();
                double price = Double.parseDouble(priceF.getText());
                String type = typeBox.getValue();

                Phone newPhone;
                if (type.equals("SmartPhone")) newPhone = new SmartPhone(brand, model, price, 6.1, "iOS");
                else if (type.equals("KeypadPhone")) newPhone = new KeypadPhone(brand, model, price, true);
                else newPhone = new RuggedPhone(brand, model, price, 68);

                store.addNewPhone(newPhone, 1);
                listView.getItems().add(newPhone);

                brandF.clear(); modelF.clear(); priceF.clear();
            } catch (Exception ex) {
                showError("Помилка введення даних!");
            }
        });

        searchBtn.setOnAction(e -> {
            String input = searchIdField.getText().trim();
            StoreItem item = store.findByUuid(input);
            if (item != null) {
                detailArea.setText("ОБ'ЄКТ ЗНАЙДЕНО:\n" + item.getPhone().toString());
            } else {
                detailArea.setText("ОБ'ЄКТ НЕ ЗНАЙДЕНО (Перевірте формат UUID)");
            }
        });

        // --- КОМПОНОВКА ВІКНА ---
        BorderPane root = new BorderPane();
        root.setLeft(addForm);
        root.setCenter(listSection);
        root.setBottom(searchSection);

        primaryStage.setScene(new Scene(root, 700, 550));
        primaryStage.setTitle("Phone Manager v2.0 (UUID + GUI)");
        primaryStage.setOnCloseRequest(event -> {
            FileService.saveToFile(store.getInventory());
            System.out.println("Дані GUI успішно збережено в JSON.");
        });

        primaryStage.show();
    }

    private void showError(String msg) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setContentText(msg);
        alert.showAndWait();
    }

    public static void main(String[] args) { launch(args); }
}