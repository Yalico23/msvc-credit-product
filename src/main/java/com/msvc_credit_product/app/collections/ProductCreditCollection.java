package com.msvc_credit_product.app.collections;

import lombok.Data;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.math.BigDecimal;
import java.time.LocalDate;

@Data
@Document("product_credit")
public class ProductCreditCollection {

    @Id
    private String id;
    private String typeCredit; // PERSONAL (UN SOLO CREDITO) - BUSINESS (VARIOS CREDITOS)
    private BigDecimal amountApproved; // Monto aprobado para el crédito
    private BigDecimal amountPayable; // Monto pendiente por pagar
    private BigDecimal percentageInterest; // Porcentaje de interés aplicado
    private LocalDate creationDate;
    private LocalDate dueDate; // Fecha de vencimiento del crédito
    private String state; // Estado del crédito: ACTIVO, PAGADO, VENCIDO

}
