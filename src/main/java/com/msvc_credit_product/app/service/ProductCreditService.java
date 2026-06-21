package com.msvc_credit_product.app.service;

import com.msvc_customer.app.model.ProductCreditRequest;
import com.msvc_customer.app.model.ProductCreditResponse;
import reactor.core.publisher.Mono;

public interface ProductCreditService {
    Mono<ProductCreditResponse> regiterProductCredit(ProductCreditRequest productCreditRequest);
}
