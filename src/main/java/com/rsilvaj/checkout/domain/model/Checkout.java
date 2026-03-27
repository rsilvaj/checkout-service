package com.rsilvaj.checkout.domain.model;

import com.rsilvaj.checkout.domain.exception.CheckoutCannotBeModifiedException;
import com.rsilvaj.checkout.domain.exception.CheckoutItemCannotBeEmptyException;
import com.rsilvaj.checkout.domain.exception.CheckoutItemCannotBeRemovedException;
import com.rsilvaj.checkout.domain.model.enums.CheckoutStatus;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class Checkout {

    // Immutable identity - cannot change after creation
    private final String checkoutCode;
    private final String username;
    private final List<CheckoutItem> items;
    private final LocalDateTime createdAt;

    // Mutable state - changes during checkout lifecycle
    private BigDecimal totalAmount;
    private CheckoutStatus status;
    private LocalDateTime updatedAt;

    /**
     * Creates a new checkout with initial state.
     *
     * @param username The user creating the checkout
     */
    public Checkout(String username) {
        this.username = username;
        this.checkoutCode = UUID.randomUUID().toString();
        this.items = new ArrayList<>();
        this.status = CheckoutStatus.CREATED;
        this.totalAmount = BigDecimal.ZERO;
        this.createdAt = LocalDateTime.now();
    }

    /**
     * Adds an item to the checkout.
     *
     * @param item The checkout item to add
     * @throws CheckoutCannotBeModifiedException if checkout is not in CREATED state
     */
    public void addItem(CheckoutItem item) throws CheckoutCannotBeModifiedException {
        // Invariant check: state must allow modifications
        if (status == CheckoutStatus.COMPLETED || status == CheckoutStatus.CANCELLED) {
            throw new CheckoutCannotBeModifiedException("Cannot modify a completed or cancelled checkout");
        }

        // Update aggregate
        this.items.add(item);
        this.updatedAt = LocalDateTime.now();

        // Total must be recalculated
        recalculateTotal();
    }

    /**
     * Removes an item from the checkout by product code.
     *
     * @param productCode The product code to remove
     * @throws CheckoutCannotBeModifiedException    if checkout is not in CREATED state
     * @throws CheckoutItemCannotBeRemovedException if checkout is empty
     */
    public void removeItem(String productCode) throws CheckoutCannotBeModifiedException, CheckoutItemCannotBeRemovedException {
        // Invariant check: state must allow modifications
        if (status == CheckoutStatus.COMPLETED || status == CheckoutStatus.CANCELLED) {
            throw new CheckoutCannotBeModifiedException("Cannot modify a completed or cancelled checkout");
        }

        // Invariant check: cannot remove from empty checkout
        if (items.isEmpty()) {
            throw new CheckoutItemCannotBeRemovedException("No items to remove from checkout");
        }

        // Remove item by product code
        this.items.removeIf(checkoutItem -> checkoutItem.getProductCode().equals(productCode));
        this.updatedAt = LocalDateTime.now();

        // Total must be recalculated
        recalculateTotal();
    }

    /**
     * Confirms (completes) the checkout.
     *
     * @throws CheckoutItemCannotBeEmptyException if checkout has no items
     * @throws CheckoutCannotBeModifiedException  if checkout is already COMPLETED or CANCELLED
     */
    public void confirm() throws CheckoutItemCannotBeEmptyException, CheckoutCannotBeModifiedException {
        // Invariant check: state must allow transition
        if (status == CheckoutStatus.COMPLETED || status == CheckoutStatus.CANCELLED) {
            throw new CheckoutCannotBeModifiedException("Cannot modify a completed or cancelled checkout");
        }

        // Invariant check: cannot confirm empty checkout
        if (items.isEmpty()) {
            throw new CheckoutItemCannotBeEmptyException("Cannot confirm checkout with no items");
        }

        // Transition to COMPLETED state
        this.status = CheckoutStatus.COMPLETED;
        this.updatedAt = LocalDateTime.now();
    }

    /**
     * Cancels the checkout.
     *
     * @throws CheckoutCannotBeModifiedException if checkout is already COMPLETED
     */
    public void cancel() throws CheckoutCannotBeModifiedException {
        // Invariant check: cannot cancel completed checkouts
        if (status == CheckoutStatus.COMPLETED) {
            throw new CheckoutCannotBeModifiedException("Cannot modify a completed checkout");
        }

        // Transition to CANCELLED state
        this.status = CheckoutStatus.CANCELLED;
        this.updatedAt = LocalDateTime.now();
    }

    /**
     * Recalculates the total amount based on current items.
     * <p>
     * This ensures the total is always accurate and consistent.
     */
    private void recalculateTotal() {
        this.totalAmount = items.stream()
                .map(item -> item.getPrice().multiply(BigDecimal.valueOf(item.getQuantity())))
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    public String getCheckoutCode() {
        return checkoutCode;
    }

    public String getUsername() {
        return username;
    }

    public List<CheckoutItem> getItems() {
        return items;
    }

    public BigDecimal getTotalAmount() {
        return totalAmount;
    }

    public CheckoutStatus getStatus() {
        return status;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }

}
