package com.msvc_credit_product.app.controller;

import com.msvc_credit_product.app.service.ProductCreditPaymentService;
import com.msvc_credit_product.app.service.ProductCreditService;
import com.msvc_customer.app.api.ApiApi;
import com.msvc_customer.app.model.ProductCreditPayRequest;
import com.msvc_customer.app.model.ProductCreditPayResponse;
import com.msvc_customer.app.model.ProductCreditRequest;
import com.msvc_customer.app.model.ProductCreditResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;


@RequiredArgsConstructor
@RestController
@RequestMapping("/api/v1/product")
public class ProductCreditController implements ApiApi {

    private final ProductCreditService productCreditService;
    private final ProductCreditPaymentService productCreditPaymentService;

    @PostMapping("/payment")
    @Override
    public Mono<ResponseEntity<ProductCreditPayResponse>> _payProductCredit(Mono<ProductCreditPayRequest> productCreditPayRequest, ServerWebExchange exchange) {
        return productCreditPayRequest
                .flatMap(productCreditPaymentService::payProductCredit)
                .map(ResponseEntity::ok);
    }

    @PostMapping("/credit")
    @Override
    public Mono<ResponseEntity<ProductCreditResponse>> _registerProductCredit(Mono<ProductCreditRequest> productCreditRequest, ServerWebExchange exchange) {
        return productCreditRequest
                .flatMap(productCreditService::regiterProductCredit)
                .map(ResponseEntity::ok);
    }
}
