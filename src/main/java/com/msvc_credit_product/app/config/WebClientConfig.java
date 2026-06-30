package com.msvc_credit_product.app.config;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.cloud.client.loadbalancer.LoadBalanced;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.web.reactive.function.client.ExchangeFilterFunction;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;

@Slf4j
@Configuration
public class WebClientConfig {

    @Value("${webclient.msvc-customer.url}")
    private String urlCustomer;

    @Bean
    @LoadBalanced
    public WebClient.Builder  webClientCustomer (){
        return WebClient.builder()
                .baseUrl(urlCustomer)
                .codecs(clientCodecConfigurer -> {
                    clientCodecConfigurer
                            .defaultCodecs()
                            .maxInMemorySize(16 * 1024 * 1024); // Aumenta el tamaño máximo a 16 GB
                })
                .defaultHeader(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_JSON_VALUE)
                .defaultHeader(HttpHeaders.ACCEPT, MediaType.APPLICATION_JSON_VALUE)
                .filter(requestLogger())
                .filter(responseLogger());
    }

    private ExchangeFilterFunction requestLogger() {
        return ExchangeFilterFunction.ofRequestProcessor(req -> {
            log.info("[REQUEST]  {} {}", req.method(), req.url());
            return Mono.just(req);
        });
    }

    /**
     * Loguea status code y headers de cada respuesta entrante.
     */
    private ExchangeFilterFunction responseLogger() {
        return ExchangeFilterFunction.ofResponseProcessor(res -> {
            log.info("[RESPONSE] {} {}", res.statusCode(), res.headers().asHttpHeaders());
            return Mono.just(res);
        });
    }

}
