package com.msvc_credit_product.app.service;

import com.msvc_customer.app.model.ProductCreditPayRequest;
import com.msvc_customer.app.model.ProductCreditPayResponse;
import reactor.core.publisher.Mono;

public interface ProductCreditPaymentService {
    Mono<ProductCreditPayResponse> payProductCredit(ProductCreditPayRequest productCreditPayRequest);
}
