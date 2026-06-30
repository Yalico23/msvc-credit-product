package com.msvc_credit_product.app.service.impl;

import com.msvc_credit_product.app.clients.CustomerClient;
import com.msvc_credit_product.app.collections.ProductCreditCollection;
import com.msvc_credit_product.app.collections.ProductCreditHoldersCollection;
import com.msvc_credit_product.app.dto.response.CustomerTypeResponse;
import com.msvc_credit_product.app.repositories.ProductCreditRepository;
import com.msvc_credit_product.app.repositories.ProductCreditHolderRepository;
import com.msvc_credit_product.app.service.ProductCreditService;
import com.msvc_customer.app.model.ProductCreditRequest;
import com.msvc_customer.app.model.ProductCreditResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;

@RequiredArgsConstructor
@Slf4j
@Service
public class ProductCreditServiceImpl implements ProductCreditService {

    private final ProductCreditRepository productCreditRepository;
    private final ProductCreditHolderRepository holderRepository;
    private final CustomerClient customerClient;

    private static final BigDecimal INTEREST_RATE = new BigDecimal("0.05");

    @Override
    public Mono<ProductCreditResponse> regiterProductCredit(ProductCreditRequest request) {
        log.info("Registering product credit for customer id: {}", request.getCustomerId());

        return validateCustomer(request.getCustomerId())
                .flatMap(customerType -> validateCreditRules(customerType, request.getCustomerId()))
                .flatMap(customerType -> buildAndSaveCredit(request, customerType))
                .flatMap(savedCredit -> saveHolder(savedCredit, request.getCustomerId())
                        .thenReturn(savedCredit))
                .map(this::toResponse)
                .doOnSuccess(r -> log.info("Credit registered OK | customer={} dueDate={}", request.getCustomerId(), r.getDueDate()))
                .onErrorResume(err -> {
                    log.error("Error registering credit for customer id={}: {}", request.getCustomerId(), err.getMessage());
                    return Mono.error(new RuntimeException("Failed to register credit: " + err.getMessage()));
                });
    }

    private Mono<String> validateCreditRules(String customerType, String customerId) {
        Mono<Void> noExpiredCredits = validateCustomerHasNoExpiredCredits(customerId);

        if (customerType.equalsIgnoreCase("PERSONAL")) {
            return holderRepository.existsByIdCustomer(customerId)
                    .flatMap(alreadyHasCredit -> {
                        if (Boolean.TRUE.equals(alreadyHasCredit)) {
                            return Mono.error(new RuntimeException(
                                    "Customer PERSONAL id=" + customerId + " already has a credit product."));
                        }
                        return noExpiredCredits.thenReturn(customerType);
                    });
        }

        // BUSINESS: sin límite de créditos, pero tampoco puede tener vencidos
        return noExpiredCredits.thenReturn(customerType);
    }

    private Mono<Void> validateCustomerHasNoExpiredCredits(String customerId) {
        return holderRepository.findByIdCustomer(customerId)
                .flatMap(holder -> productCreditRepository.findById(holder.getIdCredit()))
                .filter(credit -> "VENCIDO".equalsIgnoreCase(credit.getState()))
                .hasElements()
                .flatMap(hasExpired -> {
                    if (Boolean.TRUE.equals(hasExpired)) {
                        return Mono.error(new RuntimeException(
                                "Customer id=" + customerId + " has expired credits and cannot acquire a new product."));
                    }
                    return Mono.empty();
                });
    }

    private Mono<ProductCreditCollection> buildAndSaveCredit(ProductCreditRequest request, String customerType) {
        LocalDate dueDate        = getSwitchByUnit(request.getTimeUnit(), request.getTimeToPay());
        BigDecimal amountPayable = calculateAmountPayable(request.getAmount());

        ProductCreditCollection credit = new ProductCreditCollection();
        credit.setTypeCredit(customerType);
        credit.setAmountApproved(request.getAmount());
        credit.setAmountPayable(amountPayable);
        credit.setPercentageInterest(INTEREST_RATE);
        credit.setCreationDate(LocalDate.now());
        credit.setDueDate(dueDate);
        credit.setState("ACTIVO");

        return productCreditRepository.save(credit)
                .doOnSuccess(c -> log.info("Credit saved with id={}", c.getId()));
    }

    private Mono<ProductCreditHoldersCollection> saveHolder(ProductCreditCollection credit, String customerId) {
        ProductCreditHoldersCollection holder = new ProductCreditHoldersCollection();
        holder.setIdCustomer(customerId);
        holder.setIdCredit(credit.getId());
        return holderRepository.save(holder)
                .doOnSuccess(h -> log.info("Holder saved | customer={} credit={}", customerId, credit.getId()));
    }

    private ProductCreditResponse toResponse(ProductCreditCollection credit) {
        ProductCreditResponse response = new ProductCreditResponse();
        response.setDueDate(credit.getDueDate().toString());
        response.setAmount(credit.getAmountPayable());
        return response;
    }

    private BigDecimal calculateAmountPayable(BigDecimal amount) {
        return amount.add(amount.multiply(INTEREST_RATE))
                .setScale(2, RoundingMode.HALF_UP);
    }

    private Mono<String> validateCustomer(String idCustomer) {
        return customerClient.findCustomerTypeById(idCustomer)
                .switchIfEmpty(Mono.error(new RuntimeException("Customer not found with id: " + idCustomer)))
                .map(CustomerTypeResponse::getTypeCustomer)
                .doOnSuccess(s -> log.info("Customer id={} type={}", idCustomer, s))
                .doOnError(err -> log.error("Error validating customer id={}: {}", idCustomer, err.getMessage()));
    }

    private LocalDate getSwitchByUnit(String timeUnit, Integer termIn) {
        return switch (timeUnit) {
            case "DAYS"   -> LocalDate.now().plusDays(termIn);
            case "MONTHS" -> LocalDate.now().plusMonths(termIn);
            case "YEARS"  -> LocalDate.now().plusYears(termIn);
            default -> throw new IllegalArgumentException("Invalid time unit: " + timeUnit);
        };
    }
}
