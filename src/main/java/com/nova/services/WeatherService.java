package com.nova.services;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.nova.config.AppConfig;

import java.io.IOException;
import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;

/**
 * Fetches live weather data from OpenWeatherMap when an API key is configured
 * via environment variables or .env. Never hardcodes secret credentials.
 */
public class WeatherService {

    public record WeatherData(
            boolean success,
            boolean apiKeyMissing,
            String city,
            String country,
            double temperature,
            double feelsLike,
            int humidity,
            double windSpeed,
            String condition,
            String description,
            String unitSymbol,
            String windUnit,
            String errorMessage
    ) {
        public static WeatherData missingKey() {
            return new WeatherData(
                    false, true, "", "", 0, 0, 0, 0,
                    "Not Configured", "", "°C", "m/s",
                    "No OpenWeatherMap API key found. Set OPENWEATHER_API_KEY in your environment or .env file."
            );
        }

        public static WeatherData error(String message) {
            return new WeatherData(
                    false, false, "", "", 0, 0, 0, 0,
                    "Unavailable", "", "°C", "m/s", message
            );
        }
    }

    private final HttpClient httpClient;

    public WeatherService() {
        this.httpClient = HttpClient.newBuilder()
                .connectTimeout(Duration.ofSeconds(8))
                .build();
    }

    public boolean isConfigured() {
        return AppConfig.getWeatherApiKey() != null;
    }

    public WeatherData fetchWeather(String city, String unitSystem) {
        String apiKey = AppConfig.getWeatherApiKey();
        if (apiKey == null || apiKey.isBlank()) {
            return WeatherData.missingKey();
        }
        if (city == null || city.isBlank()) {
            return WeatherData.error("Please enter a valid city name.");
        }

        String units = "imperial".equalsIgnoreCase(unitSystem) ? "imperial" : "metric";
        String unitSymbol = "imperial".equals(units) ? "°F" : "°C";
        String windUnit = "imperial".equals(units) ? "mph" : "m/s";

        try {
            String encodedCity = URLEncoder.encode(city.trim(), StandardCharsets.UTF_8);
            String url = String.format(
                    "https://api.openweathermap.org/data/2.5/weather?q=%s&appid=%s&units=%s",
                    encodedCity, apiKey, units
            );

            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(url))
                    .timeout(Duration.ofSeconds(10))
                    .GET()
                    .build();

            HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());
            if (response.statusCode() == 401) {
                return WeatherData.error("Invalid OpenWeatherMap API key (HTTP 401). Please verify OPENWEATHER_API_KEY.");
            }
            if (response.statusCode() == 404) {
                return WeatherData.error("City '" + city.trim() + "' was not found.");
            }
            if (response.statusCode() != 200) {
                return WeatherData.error("Weather API returned HTTP " + response.statusCode() + ".");
            }

            return parseResponse(response.body(), unitSymbol, windUnit);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            return WeatherData.error("Weather lookup was interrupted.");
        } catch (IOException e) {
            return WeatherData.error("Network error while contacting weather service: " + e.getMessage());
        } catch (Exception e) {
            return WeatherData.error("Could not parse weather response: " + e.getMessage());
        }
    }

    WeatherData parseResponse(String json, String unitSymbol, String windUnit) {
        JsonObject root = JsonParser.parseString(json).getAsJsonObject();
        String cityName = root.has("name") ? root.get("name").getAsString() : "Unknown";
        String country = "";
        if (root.has("sys") && root.getAsJsonObject("sys").has("country")) {
            country = root.getAsJsonObject("sys").get("country").getAsString();
        }
        JsonObject main = root.getAsJsonObject("main");
        double temp = main.get("temp").getAsDouble();
        double feelsLike = main.has("feels_like") ? main.get("feels_like").getAsDouble() : temp;
        int humidity = main.get("humidity").getAsInt();

        double windSpeed = 0.0;
        if (root.has("wind") && root.getAsJsonObject("wind").has("speed")) {
            windSpeed = root.getAsJsonObject("wind").get("speed").getAsDouble();
        }

        String condition = "Clear";
        String description = "clear sky";
        if (root.has("weather")) {
            JsonArray weatherArr = root.getAsJsonArray("weather");
            if (!weatherArr.isEmpty()) {
                JsonObject w = weatherArr.get(0).getAsJsonObject();
                condition = w.has("main") ? w.get("main").getAsString() : condition;
                description = w.has("description") ? w.get("description").getAsString() : description;
            }
        }

        return new WeatherData(
                true, false, cityName, country,
                temp, feelsLike, humidity, windSpeed,
                condition, description, unitSymbol, windUnit, null
        );
    }
}
