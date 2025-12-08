package com.hotelbookingbackend.strategy.impl;

import com.hotelbookingbackend.entity.Inventory;
import com.hotelbookingbackend.strategy.PricingStrategy;

import java.math.BigDecimal;


public class BasePricingStrategy implements PricingStrategy {
    @Override
    public BigDecimal calculatePrice(Inventory inventory) {
        return inventory.getRoom().getBasePrice();
    }
}
