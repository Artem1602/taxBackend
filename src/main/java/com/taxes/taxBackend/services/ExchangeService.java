package com.taxes.taxBackend.services;

import com.taxes.taxBackend.model.CurrencyModel;

public interface ExchangeService {
    CurrencyModel[] fetchExchangeRates(String date);
}
