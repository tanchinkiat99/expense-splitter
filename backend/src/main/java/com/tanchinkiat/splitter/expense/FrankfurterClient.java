package com.tanchinkiat.splitter.expense;

import com.tanchinkiat.splitter.common.BadRequestException;
import com.tanchinkiat.splitter.common.ServiceUnavailableException;
import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

import java.math.BigDecimal;
import java.util.Map;

@Component
public class FrankfurterClient implements ExchangeRateClient {

    private final RestClient restClient = RestClient.create("https://api.frankfurter.dev/v1");

    @Override
    public BigDecimal getRate(String from, String to) {
        try {
            RatesResponse response = restClient.get()
                    .uri("/latest?base={from}&symbols={to}", from, to)
                    .retrieve()
                    .body(RatesResponse.class);
            return response.rates().get(to);
        } catch (HttpClientErrorException.NotFound e) {
            throw new BadRequestException("Unknown currency: " + from);
        } catch (RestClientException e) {
            throw new ServiceUnavailableException("Exchange rates are unavailable, please try again later");
        }
    }

    private record RatesResponse(Map<String, BigDecimal> rates) {
    }
}