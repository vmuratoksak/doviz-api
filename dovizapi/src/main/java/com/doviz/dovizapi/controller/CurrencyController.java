package com.doviz.dovizapi.controller;

import com.doviz.dovizapi.dto.CurrencyResponse;
import com.doviz.dovizapi.service.CurrencyService;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.io.IOException;
import java.io.PrintWriter;
import java.util.Map;
@CrossOrigin(origins = "*") 
@RestController
@RequestMapping("/api")
public class CurrencyController {

    private final CurrencyService currencyService;

    public CurrencyController(CurrencyService currencyService) {
        this.currencyService = currencyService;
    }

    @GetMapping("/convert")
    public ResponseEntity<CurrencyResponse> convert(
            @RequestParam String from,
            @RequestParam String to,
            @RequestParam double amount) {
        return ResponseEntity.ok(currencyService.convertCurrency(from.toUpperCase(), to.toUpperCase(), amount));
    }

    @GetMapping("/convert-by-date")
    public ResponseEntity<CurrencyResponse> convertByDate(
            @RequestParam String from,
            @RequestParam String to,
            @RequestParam double amount,
            @RequestParam String date) {
        return ResponseEntity.ok(currencyService.convertCurrencyByDate(from.toUpperCase(), to.toUpperCase(), amount, date));
    }

    @GetMapping("/export-csv")
    public void exportToCsv(@RequestParam String from, @RequestParam String to, @RequestParam double amount, HttpServletResponse response) throws IOException {
        CurrencyResponse result = currencyService.convertCurrency(from.toUpperCase(), to.toUpperCase(), amount);
        response.setContentType("text/csv");
        response.setHeader("Content-Disposition", "attachment; filename=conversion.csv");

        PrintWriter writer = response.getWriter();
        writer.println("from,to,originalAmount,convertedAmount,error");
        writer.printf("%s,%s,%.2f,%s,%s\n",
                result.getFrom(),
                result.getTo(),
                result.getOriginalAmount(),
                result.getConvertedAmount() != null ? result.getConvertedAmount() : "null",
                result.getError() != null ? result.getError() : "");
        writer.flush();
    }

    @GetMapping("/export-json")
    public void exportToJson(@RequestParam String from, HttpServletResponse response) throws IOException {
        Map<String, Double> rates = currencyService.getCachedRates(from.toUpperCase());
        response.setContentType("application/json");
        response.setHeader("Content-Disposition", "attachment; filename=" + from + "_rates.json");

        PrintWriter writer = response.getWriter();
        if (rates != null && !rates.isEmpty()) {
            writer.println("{");
            int count = 0;
            int size = rates.size();
            for (Map.Entry<String, Double> entry : rates.entrySet()) {
                writer.printf("  \"%s\": %.6f%s\n", entry.getKey(), entry.getValue(), (++count < size ? "," : ""));
            }
            writer.println("}");
        } else {
            writer.println("{\"error\": \"Cache'te " + from + " için veri bulunamadı.\"}");
        }
        writer.flush();
    }

    @GetMapping("/clear-cache")
    public String clearAllCache() {
        currencyService.clearAllCache();
        return "Tüm cache temizlendi.";
    }

    @DeleteMapping("/cache")
    public ResponseEntity<String> clearCacheForCurrency(@RequestParam String from) {
        boolean removed = currencyService.clearCacheFor(from.toUpperCase());
        if (removed) {
            return ResponseEntity.ok("Cache '" + from + "' için temizlendi.");
        } else {
            return ResponseEntity.status(404).body("Cache'te '" + from + "' için veri bulunamadı.");
        }
    }

    @GetMapping("/rates")
    public ResponseEntity<?> getRates(@RequestParam String from) {
        Map<String, Double> rates = currencyService.getCachedRates(from.toUpperCase());
        if (rates != null && !rates.isEmpty()) {
            return ResponseEntity.ok(rates);
        } else {
            return ResponseEntity.status(404).body("Cache'te " + from + " için veri yok.");
        }
    }

    @GetMapping("/rates/all")
    public ResponseEntity<?> getAllRates() {
        return ResponseEntity.ok(currencyService.getAllCachedRates());
    }
    
}
