package com.rsilvaj.checkout.domain.model;

import java.math.BigDecimal;

public class CheckoutItem {

    private final String productCode;
    private final String productName;
    private final BigDecimal price; // price at checkout moment
    private final Integer quantity;

    private CheckoutItem(Builder builder) {
        this.productCode = builder.productCode;
        this.productName = builder.productName;
        this.price = builder.price;
        this.quantity = builder.quantity;
    }

    public String getProductCode() {
        return productCode;
    }

    public String getProductName() {
        return productName;
    }

    public BigDecimal getPrice() {
        return price;
    }

    public Integer getQuantity() {
        return quantity;
    }

    // Static Builder Class
    public static class Builder {
        private String productCode;
        private String productName;
        private BigDecimal price;
        private Integer quantity;

        public Builder productCode(String productCode) {
            this.productCode = productCode;
            return this;
        }

        public Builder productName(String productName) {
            this.productName = productName;
            return this;
        }

        public Builder price(BigDecimal price) {
            this.price = price;
            return this;
        }

        public Builder quantity(Integer quantity) {
            this.quantity = quantity;
            return this;
        }

        public CheckoutItem build() {
            return new CheckoutItem(this);
        }
    }

}
