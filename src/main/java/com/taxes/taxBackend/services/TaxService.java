package com.taxes.taxBackend.services;

import com.taxes.taxBackend.model.TaxModel;

import java.util.List;

public interface TaxService {
    List<TaxModel> getAllTaxes(String userId);
    TaxModel getTaxById(Long id);
    TaxModel saveTax(TaxModel tax);
    TaxModel updateTax(TaxModel taxDetails);
    void deleteTax(Long id);
}
