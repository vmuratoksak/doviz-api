package com.doviz.dovizapi.dto;

public class CurrencyResponse {
    private String from;
    private String to;
    private double originalAmount;
    private Double convertedAmount;
    private String error;

    public CurrencyResponse() {}

    public CurrencyResponse(String from, String to, double originalAmount, Double convertedAmount, String error) {
        this.from = from;
        this.to = to;
        this.originalAmount = originalAmount;
        this.convertedAmount = convertedAmount;
        this.error = error;
    }

    public String getFrom() { return from; }
    public void setFrom(String from) { this.from = from; }

    public String getTo() { return to; }
    public void setTo(String to) { this.to = to; }

    public double getOriginalAmount() { return originalAmount; }
    public void setOriginalAmount(double originalAmount) { this.originalAmount = originalAmount; }

    public Double getConvertedAmount() { return convertedAmount; }
    public void setConvertedAmount(Double convertedAmount) { this.convertedAmount = convertedAmount; }

    public String getError() { return error; }
    public void setError(String error) { this.error = error; }
}
