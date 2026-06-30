package com.msvc_credit_product.app.service.impl;

import com.msvc_credit_product.app.ProductNotFoundException;
import com.msvc_credit_product.app.collections.PaymentCreditCollection;
import com.msvc_credit_product.app.collections.ProductCreditCollection;
import com.msvc_credit_product.app.collections.ProductCreditHoldersCollection;
import com.msvc_credit_product.app.repositories.PaymentCreditRepository;
import com.msvc_credit_product.app.repositories.ProductCreditRepository;
import com.msvc_credit_product.app.service.ProductCreditPaymentService;
import com.msvc_customer.app.model.ProductCreditPayRequest;
import com.msvc_customer.app.model.ProductCreditPayResponse;
import com.msvc_customer.app.model.ProductCreditRequest;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class ProductCreditPaymentServiceImpl implements ProductCreditPaymentService {

    private final PaymentCreditRepository paymentCreditRepository;
    private final ProductCreditRepository productCreditRepository;

    @Override
    public Mono<ProductCreditPayResponse> payProductCredit(ProductCreditPayRequest productCreditRequest) {
        log.info("Processing payment for product credit [id={}], amount: {}", productCreditRequest.getProductCreditId(), productCreditRequest.getAmount());
        return this.findProductCreditById(productCreditRequest.getProductCreditId())
                .flatMap(collection -> persistPayment(collection, productCreditRequest))
                .map(collection -> {
                    ProductCreditPayResponse response = new ProductCreditPayResponse();
                    response.setIdProductCredit(collection.getId());
                    response.setAmountPayable(collection.getAmountPayable());
                    response.setAmount(productCreditRequest.getAmount());
                    response.setDate(String.valueOf(LocalDateTime.now()));
                    return response;
                });
    }

    private Mono<ProductCreditCollection> findProductCreditById(String id) {
        log.info("Finding product credit by id: {}", id);
        return productCreditRepository.findById(id)
                .switchIfEmpty(Mono.error(new ProductNotFoundException("Product credit not found with id: " + id)));
    }

    private Mono<ProductCreditCollection> persistPayment(ProductCreditCollection collection,
                                                         ProductCreditPayRequest request) {
        log.info("Persisting payment for product credit [id={}], requested amount: {}", collection.getId(), request.getAmount());
        // Validar que el monto a pagar no supere el saldo pendiente
        BigDecimal currentAmountPayable = collection.getAmountPayable();
        if (request.getAmount().compareTo(currentAmountPayable) > 0) {
            return Mono.error(new IllegalArgumentException(
                    "Payment amount exceeds the payable balance. Payable: "
                            + currentAmountPayable + ", Requested: " + request.getAmount()));
        }

        // Construir el registro de pago
        PaymentCreditCollection payment = new PaymentCreditCollection();
        payment.setId(UUID.randomUUID().toString());
        payment.setIdCredit(collection.getId());
        payment.setAmount(request.getAmount());
        payment.setPaymentDate(LocalDateTime.now());

        return paymentCreditRepository.save(payment)
                .flatMap(savedPayment -> {
                    // BigDecimal es inmutable, por lo que se debe crear una nueva instancia con el nuevo valor
                    BigDecimal newAmountPayable = currentAmountPayable.subtract(request.getAmount());
                    collection.setAmountPayable(newAmountPayable);

                    log.info("Payment saved [id={}], new payable balance: {}", savedPayment.getId(), newAmountPayable);
                    return productCreditRepository.save(collection);
                });
    }
}
