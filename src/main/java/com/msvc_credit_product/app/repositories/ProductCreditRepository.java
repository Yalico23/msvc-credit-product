package com.msvc_credit_product.app.repositories;

import com.msvc_credit_product.app.collections.ProductCreditCollection;
import org.springframework.data.mongodb.repository.ReactiveMongoRepository;

public interface ProductCreditRepository extends ReactiveMongoRepository<ProductCreditCollection, String> {

}
