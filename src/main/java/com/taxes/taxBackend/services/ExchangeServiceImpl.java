package com.taxes.taxBackend.services;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.dataformat.xml.XmlMapper;
import com.taxes.taxBackend.model.CurrencyModel;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.converter.HttpMessageConverter;
import org.springframework.http.converter.json.MappingJackson2HttpMessageConverter;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

import java.util.List;

@Service
public class ExchangeServiceImpl implements ExchangeService {

    private final String NBU_API_URL = "https://bank.gov.ua/NBUStatService/v1/statdirectory/exchange";
    private static final Logger logger = LoggerFactory.getLogger(ExchangeServiceImpl.class);

    private final RestClient restClient;

    public ExchangeServiceImpl() {
        ObjectMapper xmlMapper = new XmlMapper();
        HttpMessageConverter<Object> jsonConverter = new MappingJackson2HttpMessageConverter(xmlMapper);
        this.restClient = RestClient.builder().messageConverters((List<HttpMessageConverter<?>> converters) -> converters.add(jsonConverter)).build();
    }

    @Override
    public CurrencyModel[] fetchExchangeRates(String date) {
        String url = NBU_API_URL;
        if (date != null && !date.isEmpty()) {
            url += "?date=" + date + "&json";
        } else {
            url += "?json";
        }
        return restClient.get().uri(url).retrieve().body(CurrencyModel[].class);
    }

}
