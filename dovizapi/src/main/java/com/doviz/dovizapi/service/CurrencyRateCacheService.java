package com.doviz.dovizapi.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.*;

@Service
public class CurrencyRateCacheService {

    private final HttpClient httpClient;
    private final ObjectMapper objectMapper;
    private final Map<String, Map<String, Double>> cache;              // Güncel kurlar için cache
    private final Map<String, Map<String, Double>> datedCache;         // Tarihli kurlar için cache

    public CurrencyRateCacheService() {
        this.httpClient = HttpClient.newHttpClient();
        this.objectMapper = new ObjectMapper();
        this.cache = new HashMap<>();
        this.datedCache = new HashMap<>();
    }

    public Map<String, Double> getRatesFor(String base) {
        if (cache.containsKey(base)) {
            return cache.get(base);
        }

        String url = "https://open.er-api.com/v6/latest/" + base;

        try {
            HttpRequest request = HttpRequest.newBuilder().uri(URI.create(url)).GET().build();
            HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());

            JsonNode root = objectMapper.readTree(response.body());
            JsonNode ratesNode = root.get("rates");

            if (ratesNode == null || !ratesNode.isObject()) return Collections.emptyMap();

            Map<String, Double> rates = new HashMap<>();
            Iterator<Map.Entry<String, JsonNode>> fields = ratesNode.fields();
            while (fields.hasNext()) {
                Map.Entry<String, JsonNode> entry = fields.next();
                rates.put(entry.getKey(), entry.getValue().asDouble());
            }

            cache.put(base, rates);
            return rates;

        } catch (IOException | InterruptedException e) {
            e.printStackTrace();
            return Collections.emptyMap();
        }
    }

    public Map<String, Double> getRatesForDate(String base, String date) {
        String key = base + "_" + date;
        if (datedCache.containsKey(key)) {
            return datedCache.get(key);
        }

        String url = "https://api.exchangerate.host/" + date + "?base=" + base;

        try {
            HttpRequest request = HttpRequest.newBuilder().uri(URI.create(url)).GET().build();
            HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());

            JsonNode root = objectMapper.readTree(response.body());
            JsonNode ratesNode = root.get("rates");

            if (ratesNode == null || !ratesNode.isObject()) return Collections.emptyMap();

            Map<String, Double> rates = new HashMap<>();
            Iterator<Map.Entry<String, JsonNode>> fields = ratesNode.fields();
            while (fields.hasNext()) {
                Map.Entry<String, JsonNode> entry = fields.next();
                rates.put(entry.getKey(), entry.getValue().asDouble());
            }

            datedCache.put(key, rates);
            return rates;

        } catch (IOException | InterruptedException e) {
            e.printStackTrace();
            return Collections.emptyMap();
        }
    }

    public boolean clearCacheFor(String base) {
        return cache.remove(base) != null;
    }

    public void clearAllCache() {
        cache.clear();
        datedCache.clear();
    }

    public Map<String, Double> getRatesForDirect(String base) {
        return cache.get(base);
    }

    public Map<String, Map<String, Double>> getAll() {
        return cache;
    }
}
