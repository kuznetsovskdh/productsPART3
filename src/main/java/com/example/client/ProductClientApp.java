package com.example.client;

import com.example.client.model.Product;
import com.example.client.service.ApiClient;
import javafx.application.Application;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.*;
import javafx.stage.Stage;

public class ProductClientApp extends Application {

    private ApiClient apiClient;
    private TableView<Product> tableView;
    private ObservableList<Product> productList;

    private TextField nameField;
    private TextField priceField;
    private TextField stockField;
    private Button addButton;
    private Button updateButton;
    private Button deleteButton;
    private Button clearButton;

    private Product selectedProduct = null;

    @Override
    public void start(Stage primaryStage) {
        apiClient = new ApiClient();
        productList = FXCollections.observableArrayList();

        // Главный контейнер
        BorderPane root = new BorderPane();
        root.setPadding(new Insets(15));
        root.setStyle("-fx-background-color: #f5f5f5;");

        // Заголовок
        Label titleLabel = new Label("🛍️ Управление товарами (JavaFX Client)");
        titleLabel.setStyle("-fx-font-size: 24px; -fx-font-weight: bold; -fx-text-fill: #667eea;");
        HBox titleBox = new HBox(titleLabel);
        titleBox.setAlignment(Pos.CENTER);
        titleBox.setPadding(new Insets(0, 0, 20, 0));
        root.setTop(titleBox);

        // Таблица товаров
        tableView = createTableView();
        VBox tableBox = new VBox(10);
        tableBox.getChildren().addAll(new Label("Список товаров:"), tableView);
        root.setCenter(tableBox);

        // Форма управления
        VBox formBox = createFormBox();
        root.setRight(formBox);

        // Загрузить данные
        loadProducts();

        Scene scene = new Scene(root, 1100, 600);
        primaryStage.setTitle("Product Management Client");
        primaryStage.setScene(scene);
        primaryStage.show();
    }

    private TableView<Product> createTableView() {
        TableView<Product> table = new TableView<>();
        table.setItems(productList);
        table.setPrefHeight(500);

        TableColumn<Product, Long> idCol = new TableColumn<>("ID");
        idCol.setCellValueFactory(new PropertyValueFactory<>("id"));
        idCol.setPrefWidth(50);

        TableColumn<Product, String> nameCol = new TableColumn<>("Название");
        nameCol.setCellValueFactory(new PropertyValueFactory<>("name"));
        nameCol.setPrefWidth(250);

        TableColumn<Product, Double> priceCol = new TableColumn<>("Цена");
        priceCol.setCellValueFactory(new PropertyValueFactory<>("price"));
        priceCol.setPrefWidth(100);

        TableColumn<Product, Integer> stockCol = new TableColumn<>("Количество");
        stockCol.setCellValueFactory(new PropertyValueFactory<>("stockQuantity"));
        stockCol.setPrefWidth(100);

        table.getColumns().addAll(idCol, nameCol, priceCol, stockCol);

        // Обработчик выбора строки
        table.getSelectionModel().selectedItemProperty().addListener((obs, oldSelection, newSelection) -> {
            if (newSelection != null) {
                selectedProduct = newSelection;
                fillForm(newSelection);
            }
        });

        return table;
    }

    private VBox createFormBox() {
        VBox form = new VBox(15);
        form.setPadding(new Insets(20));
        form.setPrefWidth(300);
        form.setStyle("-fx-background-color: white; -fx-background-radius: 10; -fx-effect: dropshadow(gaussian, rgba(0,0,0,0.1), 10, 0, 0, 0);");

        Label formTitle = new Label("Форма управления");
        formTitle.setStyle("-fx-font-size: 18px; -fx-font-weight: bold;");

        nameField = new TextField();
        nameField.setPromptText("Название товара");
        nameField.setPrefHeight(35);

        priceField = new TextField();
        priceField.setPromptText("Цена");
        priceField.setPrefHeight(35);

        stockField = new TextField();
        stockField.setPromptText("Количество");
        stockField.setPrefHeight(35);

        addButton = new Button("➕ Добавить");
        addButton.setPrefWidth(260);
        addButton.setPrefHeight(40);
        addButton.setStyle("-fx-background-color: #667eea; -fx-text-fill: white; -fx-font-weight: bold; -fx-font-size: 14px;");
        addButton.setOnAction(e -> addProduct());

        updateButton = new Button("✏️ Обновить");
        updateButton.setPrefWidth(260);
        updateButton.setPrefHeight(40);
        updateButton.setStyle("-fx-background-color: #28a745; -fx-text-fill: white; -fx-font-weight: bold; -fx-font-size: 14px;");
        updateButton.setOnAction(e -> updateProduct());
        updateButton.setDisable(true);

        deleteButton = new Button("🗑️ Удалить");
        deleteButton.setPrefWidth(260);
        deleteButton.setPrefHeight(40);
        deleteButton.setStyle("-fx-background-color: #dc3545; -fx-text-fill: white; -fx-font-weight: bold; -fx-font-size: 14px;");
        deleteButton.setOnAction(e -> deleteProduct());
        deleteButton.setDisable(true);

        clearButton = new Button("🔄 Очистить форму");
        clearButton.setPrefWidth(260);
        clearButton.setPrefHeight(40);
        clearButton.setStyle("-fx-background-color: #6c757d; -fx-text-fill: white; -fx-font-weight: bold; -fx-font-size: 14px;");
        clearButton.setOnAction(e -> clearForm());

        form.getChildren().addAll(
                formTitle,
                new Label("Название:"), nameField,
                new Label("Цена (₽):"), priceField,
                new Label("Количество:"), stockField,
                addButton, updateButton, deleteButton, clearButton
        );

        return form;
    }

    private void loadProducts() {
        try {
            productList.clear();
            productList.addAll(apiClient.getAllProducts());
        } catch (java.net.ConnectException e) {
            showAlert("Ошибка подключения", "Не удалось подключиться к серверу.\nУбедитесь, что Spring Boot приложение запущено на http://localhost:8080");
        } catch (Exception e) {
            showAlert("Ошибка", "Не удалось загрузить товары: " + e.getMessage());
            e.printStackTrace();
        }
    }

    private void addProduct() {
        // Валидация
        if (nameField.getText().trim().isEmpty()) {
            showAlert("Ошибка", "Введите название товара");
            return;
        }

        try {
            double price = Double.parseDouble(priceField.getText());
            int stock = Integer.parseInt(stockField.getText());

            if (price < 0 || stock < 0) {
                showAlert("Ошибка", "Цена и количество должны быть положительными");
                return;
            }

            Product product = new Product(
                    nameField.getText().trim(),
                    price,
                    stock
            );

            apiClient.createProduct(product);
            loadProducts();
            clearForm();
            showInfo("Успех", "Товар успешно добавлен!");
        } catch (NumberFormatException e) {
            showAlert("Ошибка", "Неверный формат цены или количества");
        } catch (java.net.ConnectException e) {
            showAlert("Ошибка подключения", "Не удалось подключиться к серверу");
        } catch (Exception e) {
            showAlert("Ошибка", "Не удалось добавить товар: " + e.getMessage());
            e.printStackTrace();
        }
    }

    private void updateProduct() {
        if (selectedProduct == null) {
            showAlert("Ошибка", "Выберите товар для обновления");
            return;
        }

        try {
            Product product = new Product(
                    nameField.getText(),
                    Double.parseDouble(priceField.getText()),
                    Integer.parseInt(stockField.getText())
            );

            apiClient.updateProduct(selectedProduct.getId(), product);
            loadProducts();
            clearForm();
            showInfo("Успех", "Товар успешно обновлен!");
        } catch (NumberFormatException e) {
            showAlert("Ошибка", "Неверный формат цены или количества");
        } catch (Exception e) {
            showAlert("Ошибка", "Не удалось обновить товар: " + e.getMessage());
        }
    }

    private void deleteProduct() {
        if (selectedProduct == null) {
            showAlert("Ошибка", "Выберите товар для удаления");
            return;
        }

        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
        confirm.setTitle("Подтверждение");
        confirm.setHeaderText("Удалить товар?");
        confirm.setContentText("Вы уверены, что хотите удалить товар: " + selectedProduct.getName() + "?");

        if (confirm.showAndWait().get() == ButtonType.OK) {
            try {
                apiClient.deleteProduct(selectedProduct.getId());
                loadProducts();
                clearForm();
                showInfo("Успех", "Товар успешно удален!");
            } catch (Exception e) {
                showAlert("Ошибка", "Не удалось удалить товар: " + e.getMessage());
            }
        }
    }

    private void fillForm(Product product) {
        nameField.setText(product.getName());
        priceField.setText(String.valueOf(product.getPrice()));
        stockField.setText(String.valueOf(product.getStockQuantity()));

        addButton.setDisable(true);
        updateButton.setDisable(false);
        deleteButton.setDisable(false);
    }

    private void clearForm() {
        nameField.clear();
        priceField.clear();
        stockField.clear();
        selectedProduct = null;
        tableView.getSelectionModel().clearSelection();

        addButton.setDisable(false);
        updateButton.setDisable(true);
        deleteButton.setDisable(true);
    }

    private void showAlert(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    private void showInfo(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    public static void main(String[] args) {
        launch(args);
    }
}