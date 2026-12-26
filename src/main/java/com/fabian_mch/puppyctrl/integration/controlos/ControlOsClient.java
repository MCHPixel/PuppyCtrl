package com.fabian_mch.puppyctrl.integration.controlos;

import com.fabian_mch.puppyctrl.Puppyctrl;
import com.google.gson.Gson;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CompletableFuture;

public class ControlOsClient {
    private static final String BASE_URL = "http://127.0.0.1:8674/v1";
    private static final Gson GSON = new Gson();
    private static volatile String authToken = null;

    private static final HttpClient CLIENT = HttpClient.newBuilder()
            .version(HttpClient.Version.HTTP_1_1)
            .connectTimeout(Duration.ofSeconds(2))
            .build();

    public record AuthResult(boolean success, String token, List<String> permissions) {
        public static AuthResult failed() {
            return new AuthResult(false, null, List.of());
        }
    }

    // sets the token lol
    public static void setToken(String token) {
        authToken = token;
    }

    public static boolean isAuthorized() {
        return authToken != null && !authToken.isBlank();
    }

    // This is an Interaction
    // Its asynchronous so it can run in parallel to Minecraft <- Note to myself
    public static CompletableFuture<Boolean> isAppOpen() {
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(BASE_URL + "/check"))
                .timeout(Duration.ofSeconds(2))
                .header("Accept", "application/json")
                .GET()
                .build();

        return CLIENT.sendAsync(request, HttpResponse.BodyHandlers.ofString())
                .thenApply(response -> response.statusCode() == 200)
                .exceptionally(ex -> false); // Closed or unreachable
    }


    // This is an Interaction
    public static CompletableFuture<AuthResult> authorizeApp(List<String> requestedPermissions) {
        // This is basically building the body of the request or something idfk
        JsonObject appInfo = new JsonObject();
        appInfo.addProperty("name", "PuppyCtrl");
        appInfo.addProperty("description", "Minecraft mod that interacts with ControlOS by adding some features that depend on other mods such as Simple Voice Chat and Leashable Playercollars");
        appInfo.addProperty("version", "0.1.2");
        appInfo.addProperty("icon", "http://10.45.0.102:8070/PuppyCtrl.png");

        JsonArray permsArray = new JsonArray();
        for (String perm : requestedPermissions) {
            permsArray.add(perm);
        }

        JsonObject body = new JsonObject();
        body.add("app", appInfo);
        body.add("permissions", permsArray);


        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(BASE_URL + "/authorize"))
                .timeout(Duration.ofMinutes(2))
                .header("Accept", "application/json")
                .header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(GSON.toJson(body)))
                .build();

        return CLIENT.sendAsync(request, HttpResponse.BodyHandlers.ofString())
                .thenApply(response -> {
                    if (response.statusCode() != 200){
                        return AuthResult.failed();
                    }

                    JsonObject json = JsonParser.parseString(response.body()).getAsJsonObject();
                    boolean success = json.has("success") && json.get("success").getAsBoolean();
                    String token = json.has("token") && !json.get("token").isJsonNull()
                            ? json.get("token").getAsString() : null;

                    if (success && token != null) {
                        setToken(token);
                    }

                    List<String> granted = new ArrayList<>();
                    if (json.has("permissions") && json.get("permissions").isJsonArray()) {
                        for (JsonElement element : json.getAsJsonArray("permissions")) {
                            granted.add(element.getAsString());
                        }
                    }

                    // This gives out the Token and the Granted Toys
                    return new AuthResult(success, token, List.copyOf(granted));
                })
                .exceptionally(ex -> {
                    Puppyctrl.LOGGER.warn("ControlOS Authentication failed: {}", ex.getMessage());
                    return AuthResult.failed();
                });
    }

    // This is an Interaction
    public static void triggerToy(String toyId, JsonObject payload) {
        if (!isAuthorized()) {
            Puppyctrl.LOGGER.warn("Cannot trigger '{}': not authorized with ControlOS yet.", toyId);
            return;
        }

        JsonObject root = new JsonObject();
        root.addProperty("toy", toyId);
        root.add("payload", payload);

        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(BASE_URL + "/trigger"))
                .timeout(Duration.ofSeconds(3))
                .header("Accept", "application/json")
                .header("Content-Type", "application/json")
                .header("Authorization", "App " + authToken)
                .POST(HttpRequest.BodyPublishers.ofString(GSON.toJson(root)))
                .build();

        CLIENT.sendAsync(request, HttpResponse.BodyHandlers.ofString())
                .thenAccept(response -> {
                    if (response.statusCode() != 200) {
                        Puppyctrl.LOGGER.warn("ControlOS /tigger ({}) returned HTTP {}: {}", toyId, response.statusCode(), response.body());
                    }
                })
                .exceptionally(ex -> {
                    Puppyctrl.LOGGER.warn("ControlOS /trigger ({}) failed: {}", toyId, ex.getMessage());
                    return null;
                });
    }
}
