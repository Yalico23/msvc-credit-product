package com.msvc_credit_product.app.clients.impl;

import com.msvc_credit_product.app.clients.CustomerClient;
import com.msvc_credit_product.app.dto.response.CustomerTypeResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatusCode;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;

@Slf4j
@Component
public class CustomerClientImpl implements CustomerClient {

    private final WebClient webClient;

    private static final String ERROR_MSG_400 = "Error while creating reservation";
    private static final String ERROR_MSG_500 = "Error while calling reservation service";
    private static final Mono<Throwable> ERROR_400 = Mono.error(new IllegalArgumentException(ERROR_MSG_400));
    private static final Mono<Throwable> ERROR_500 = Mono.error(new IllegalArgumentException(ERROR_MSG_500));

    public CustomerClientImpl(WebClient.Builder webClient) {
        this.webClient = webClient.build();
    }

    @Override
    public Mono<CustomerTypeResponse> findCustomerTypeById(String id) {
        return webClient.get()
                .uri("/api/v1/customer/{id}", id)
                .retrieve()
                .onStatus(HttpStatusCode::is4xxClientError, err -> ERROR_400)
                .onStatus(HttpStatusCode::is5xxServerError, err -> ERROR_500)
                .bodyToMono(CustomerTypeResponse.class)
                .doOnSuccess(customerTypeResponse -> log.info("Customer type found: {}", customerTypeResponse.getTypeCustomer()));

    }
}
