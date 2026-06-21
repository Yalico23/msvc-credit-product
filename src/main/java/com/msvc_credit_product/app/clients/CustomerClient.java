package com.msvc_credit_product.app.clients;

import com.msvc_credit_product.app.dto.response.CustomerTypeResponse;
import reactor.core.publisher.Mono;

public interface CustomerClient {
    Mono<CustomerTypeResponse> findCustomerTypeById (String id);
}
