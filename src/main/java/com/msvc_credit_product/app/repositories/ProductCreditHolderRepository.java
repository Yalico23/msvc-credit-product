package com.msvc_credit_product.app.repositories;

import com.msvc_credit_product.app.collections.ProductCreditHoldersCollection;
import org.springframework.data.mongodb.repository.ReactiveMongoRepository;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

public interface ProductCreditHolderRepository extends ReactiveMongoRepository<ProductCreditHoldersCollection, Void> {
    Mono<Boolean> existsByIdCustomer(String idCustomer);
    Flux<ProductCreditHoldersCollection> findByIdCustomer(String idCustomer);
}
