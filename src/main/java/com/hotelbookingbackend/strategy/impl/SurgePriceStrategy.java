package com.hotelbookingbackend.strategy.impl;

import com.hotelbookingbackend.entity.Inventory;
import com.hotelbookingbackend.strategy.PricingStrategy;
import lombok.RequiredArgsConstructor;

import java.math.BigDecimal;


@RequiredArgsConstructor
public class SurgePriceStrategy implements PricingStrategy {
    private final PricingStrategy pricingStrategy;
    @Override
    public BigDecimal calculatePrice(Inventory inventory) {
        BigDecimal price = pricingStrategy.calculatePrice(inventory);
        return price.multiply(inventory.getSurgeFactor());
    }
}
