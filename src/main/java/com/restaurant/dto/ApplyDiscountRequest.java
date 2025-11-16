package com.restaurant.dto;

import jakarta.validation.constraints.NotBlank;

public class ApplyDiscountRequest {
    @NotBlank
    private String discountCode;

    public String getDiscountCode() { return discountCode; }
    public void setDiscountCode(String discountCode) { this.discountCode = discountCode; }
}