package com.ndagani.pos.viewmodel;

import com.ndagani.pos.model.Product;
import java.math.BigDecimal;

/** one line of cart: a product and the quantity being bought */
public record CartLine(Product product, int quantity){
    /** @return the unit price multiplied by the quantity */
    public BigDecimal lineTotal(){
        return product.unitPrice().multiply(BigDecimal.valueOf(quantity));
    
    }
}