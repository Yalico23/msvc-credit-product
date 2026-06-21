package com.msvc_credit_product.app.dto.response;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@AllArgsConstructor
@NoArgsConstructor
@Data
public class CustomerTypeResponse {
    @JsonProperty("type_customer")
    private String typeCustomer;
}
