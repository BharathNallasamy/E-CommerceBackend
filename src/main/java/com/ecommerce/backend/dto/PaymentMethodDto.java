package com.ecommerce.backend.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class PaymentMethodDto {

    @NotBlank(message = "Provider is required (e.g. CREDIT_CARD, PAYPAL)")
    private String provider;

    @NotBlank(message = "Account identifier is required (e.g. masked card, email)")
    private String accountIdentifier;
}
