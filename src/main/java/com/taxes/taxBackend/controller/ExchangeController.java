package com.taxes.taxBackend.controller;

import com.taxes.taxBackend.model.CurrencyModel;
import com.taxes.taxBackend.services.ExchangeService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/exchange-rates")
public class ExchangeController {

	@Autowired
	private ExchangeService exchangeService;

	@GetMapping
	public CurrencyModel[] getExchangeRates(@RequestParam(required = false) String date) {
		return this.exchangeService.fetchExchangeRates(date);
	}

}
