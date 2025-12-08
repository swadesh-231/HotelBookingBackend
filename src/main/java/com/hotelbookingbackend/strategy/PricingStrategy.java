package com.hotelbookingbackend.strategy;

import com.hotelbookingbackend.entity.Inventory;
import java.math.BigDecimal;

public interface PricingStrategy {
    BigDecimal calculatePrice(Inventory inventory);
}
