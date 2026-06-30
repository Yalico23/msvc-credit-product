package com.msvc_credit_product.app.repositories;

import com.msvc_credit_product.app.collections.PaymentCreditCollection;
import org.springframework.data.mongodb.repository.ReactiveMongoRepository;

public interface PaymentCreditRepository extends ReactiveMongoRepository<PaymentCreditCollection, String> {
}
