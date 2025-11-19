package com.taxes.taxBackend.model;
import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class CurrencyModel {
    private int r030;
    private String txt;
    private double rate;
    private String cc;
    private String exchangedate;
}
