package com.msvc_credit_product.app.collections;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@NoArgsConstructor
@AllArgsConstructor
@Data
@Document("payment_credit")
public class PaymentCreditCollection {

    @Id
    private String id;
    @Indexed
    private String idCredit; // id del crédito
    private BigDecimal amount; // monto del pago
    private LocalDateTime paymentDate; // fecha del pago

}
