package com.msvc_credit_product.app.collections;

import lombok.Data;
import org.springframework.data.mongodb.core.mapping.Document;

@Data
@Document("product_credit_holders")
public class ProductCreditHoldersCollection {

    private String idCustomer; // id del cliente
    private String idCredit; // id del crédito

}
