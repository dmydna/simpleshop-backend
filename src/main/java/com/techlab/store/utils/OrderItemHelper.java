package com.techlab.store.utils;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;


import com.techlab.store.entity.Order;
import com.techlab.store.entity.OrderItem;
import com.techlab.store.enums.OrderItemStatus;

public final class OrderItemHelper {

    private OrderItemHelper() {
        // Evita instanciación
    }


    public static List<OrderItem> getFailedItems(Order order) {
        if (order == null) {
            return List.of();
        }
        List<OrderItem> items = order.getItems();
        return getFailedItems(items);
    }


    public static List<OrderItem> getFailedItems(List<OrderItem> items) {

        if (items == null || items.isEmpty()) {
            return List.of();
        }
        return items.stream()
                .filter(item -> item != null &&
                        item.getStatus() == OrderItemStatus.FAILED)
                .toList();
    }


    public static List<OrderItem> getValidItems(Order order) {
        if (order == null) {
            return List.of();
        }
        List<OrderItem> items = order.getItems();
        
        return getValidItems(items);
    }



    public static List<OrderItem> getValidItems(List<OrderItem> items) {

        if (items == null || items.isEmpty()) {
            return List.of();
        }
        return items.stream()
                .filter(item -> item != null
                        && item.getStatus() != null
                        && item.getStatus() != OrderItemStatus.FAILED
                        && item.getStatus() != OrderItemStatus.CANCELLED)
                .toList();
    }


    public static boolean hasFailedItems(Order order) {
        if (order == null) {
            return false;
        }
        List<OrderItem> items = order.getItems();
        return hasFailedItems(items);
    }

    public static boolean hasFailedItems(List<OrderItem> items) {
        return items != null && items.stream()
                .anyMatch(item -> item != null && item.getStatus() == OrderItemStatus.FAILED);
    }


    public static BigDecimal calculateValidItemsTotal(Order order) {
        List<OrderItem> validItems = getValidItems(order);
        if (validItems.isEmpty()) {
            return BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP);
        }

        BigDecimal total = BigDecimal.ZERO;
        for (OrderItem item : validItems) {
            if (item.getPriceAtPurchase() == null || item.getQuantity() <= 0) {
                continue;
            }

            BigDecimal subtotal = item.getPriceAtPurchase()
                    .multiply(BigDecimal.valueOf(item.getQuantity()));

            if (item.getDiscountPercentageAtPurchase() != null && item.getDiscountPercentageAtPurchase() > 0) {
                int discount = Math.min(item.getDiscountPercentageAtPurchase(), 100);
                BigDecimal multiplier = BigDecimal.valueOf(100 - discount)
                        .divide(BigDecimal.valueOf(100), 6, RoundingMode.HALF_UP);
                subtotal = subtotal.multiply(multiplier);
            }

            total = total.add(subtotal);
        }

        return total.setScale(2, RoundingMode.HALF_UP);
    }

}
// Uso desde otra clase
// System.out.println(Helper.isPrime(37)); // true