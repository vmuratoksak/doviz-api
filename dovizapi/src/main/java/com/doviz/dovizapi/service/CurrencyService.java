package com.doviz.dovizapi.service;

import com.doviz.dovizapi.dto.CurrencyResponse;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.util.Collections;
import java.util.Map;

@Service
public class CurrencyService {

    private final CurrencyRateCacheService cacheService;
    private final RestTemplate restTemplate;
    private final ObjectMapper objectMapper;

    public CurrencyService(CurrencyRateCacheService cacheService, RestTemplate restTemplate, ObjectMapper objectMapper) {
        this.cacheService = cacheService;
        this.restTemplate = restTemplate;
        this.objectMapper = objectMapper;
    }

    public CurrencyResponse convertCurrency(String from, String to, double amount) {
        try {
            Map<String, Double> rates = cacheService.getRatesFor(from);
            if (rates.containsKey(to)) {
                double rate = rates.get(to);
                double converted = rate * amount;
                return new CurrencyResponse(from, to, amount, converted, null);
            } else {
                return new CurrencyResponse(from, to, amount, null, "Hedef para birimi bulunamadı: " + to);
            }
        } catch (Exception e) {
            return new CurrencyResponse(from, to, amount, null, "Dönüşüm sırasında hata oluştu: " + e.getMessage());
        }
    }

    public CurrencyResponse convertCurrencyByDate(String from, String to, double amount, String date) {
        try {
            String apiUrl = String.format("https://api.exchangerate.host/%s?base=%s", date, from);
            String json = restTemplate.getForObject(apiUrl, String.class);
            JsonNode root = objectMapper.readTree(json);
            JsonNode ratesNode = root.path("rates");

            if (!ratesNode.has(to)) {
                return new CurrencyResponse(from, to, amount, null, "Tarihli kurda hedef para birimi bulunamadı.");
            }

            double rate = ratesNode.get(to).asDouble();
            double converted = rate * amount;
            return new CurrencyResponse(from, to, amount, converted, null);

        } catch (Exception e) {
            return new CurrencyResponse(from, to, amount, null, "Tarihli dönüşümde hata: " + e.getMessage());
        }
    }

    public void clearAllCache() {
        cacheService.clearAllCache();
    }

    public boolean clearCacheFor(String from) {
        return cacheService.clearCacheFor(from);
    }

    public Map<String, Double> getCachedRates(String from) {
        return cacheService.getRatesFor(from);
    }

    public Map<String, Map<String, Double>> getAllCache() {
        return cacheService.getAll();
    }
    public Map<String, Map<String, Double>> getAllCachedRates() {
        return cacheService.getAll();
    }

}
