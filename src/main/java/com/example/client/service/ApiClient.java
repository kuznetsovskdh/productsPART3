package com.example.client.service;

import com.example.client.model.Product;
import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.List;

public class ApiClient {
    private static final String BASE_URL = "http://localhost:8080/api/products";
    private final HttpClient httpClient;
    private final Gson gson;

    public ApiClient() {
        this.httpClient = HttpClient.newHttpClient();
        this.gson = new Gson();
    }

    /**
     * Получить все товары
     */
    public List<Product> getAllProducts() throws IOException, InterruptedException {
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(BASE_URL))
                .GET()
                .build();

        HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());

        System.out.println("GET /api/products - Status: " + response.statusCode());
        System.out.println("Response: " + response.body());

        if (response.statusCode() == 200) {
            return gson.fromJson(response.body(), new TypeToken<List<Product>>(){}.getType());
        }
        throw new IOException("Failed to fetch products: " + response.statusCode());
    }

    /**
     * Создать новый товар
     */
    public Product createProduct(Product product) throws IOException, InterruptedException {
        // Создаем новый объект без ID
        Product productToSend = new Product(
                product.getName(),
                product.getPrice(),
                product.getStockQuantity()
        );

        String jsonBody = gson.toJson(productToSend);
        System.out.println("POST /api/products - Body: " + jsonBody);

        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(BASE_URL))
                .header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(jsonBody))
                .build();

        HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());

        System.out.println("POST /api/products - Status: " + response.statusCode());
        System.out.println("Response: " + response.body());

        if (response.statusCode() == 201) {
            return gson.fromJson(response.body(), Product.class);
        }
        throw new IOException("Failed to create product: " + response.statusCode() + " - " + response.body());
    }

    /**
     * Обновить товар
     */
    public Product updateProduct(Long id, Product product) throws IOException, InterruptedException {
        // Создаем объект без ID для отправки
        Product productToSend = new Product(
                product.getName(),
                product.getPrice(),
                product.getStockQuantity()
        );

        String jsonBody = gson.toJson(productToSend);

        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(BASE_URL + "/" + id))
                .header("Content-Type", "application/json")
                .PUT(HttpRequest.BodyPublishers.ofString(jsonBody))
                .build();

        HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());

        if (response.statusCode() == 200) {
            return gson.fromJson(response.body(), Product.class);
        }
        throw new IOException("Failed to update product: " + response.statusCode());
    }

    /**
     * Удалить товар
     */
    public void deleteProduct(Long id) throws IOException, InterruptedException {
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(BASE_URL + "/" + id))
                .DELETE()
                .build();

        HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());

        if (response.statusCode() != 204) {
            throw new IOException("Failed to delete product: " + response.statusCode());
        }
    }
}