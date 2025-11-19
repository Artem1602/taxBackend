package com.taxes.taxBackend.model;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.sql.Date;

@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
public class TaxModel {
    private Long id;
    private Date date;
    private String userId;
    private double taxPercentage;
    private double esv;
    private double summ;
    private String currency;
    private Double en;
    private Double exchangeRate;
    private Double convertedSumm;
    private Double totalTax;
}