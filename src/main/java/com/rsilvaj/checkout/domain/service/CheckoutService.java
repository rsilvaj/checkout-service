package com.rsilvaj.checkout.domain.service;

import com.rsilvaj.checkout.domain.exception.CheckoutCannotBeModifiedException;
import com.rsilvaj.checkout.domain.exception.CheckoutItemCannotBeEmptyException;
import com.rsilvaj.checkout.domain.exception.CheckoutItemCannotBeRemovedException;
import com.rsilvaj.checkout.domain.exception.CheckoutNotFoundException;
import com.rsilvaj.checkout.domain.model.Checkout;
import com.rsilvaj.checkout.domain.model.CheckoutItem;
import com.rsilvaj.checkout.domain.model.enums.CheckoutStatus;
import com.rsilvaj.checkout.domain.port.in.AddItemUseCase;
import com.rsilvaj.checkout.domain.port.in.CreateCheckoutUseCase;
import com.rsilvaj.checkout.domain.port.in.FinishCheckoutUseCase;
import com.rsilvaj.checkout.domain.port.in.RemoveItemUseCase;
import com.rsilvaj.checkout.domain.port.in.ShowCheckoutUseCase;
import com.rsilvaj.checkout.domain.port.out.CheckoutConsumerPort;
import com.rsilvaj.checkout.domain.port.out.CheckoutRepositoryPort;

import java.math.BigDecimal;

public class CheckoutService implements CreateCheckoutUseCase, AddItemUseCase, RemoveItemUseCase, ShowCheckoutUseCase, FinishCheckoutUseCase {

    private final CheckoutRepositoryPort checkoutRepositoryPort;
    private final CheckoutConsumerPort checkoutConsumerPort;

    public CheckoutService(CheckoutRepositoryPort checkoutRepositoryPort, CheckoutConsumerPort checkoutConsumerPort) {
        this.checkoutRepositoryPort = checkoutRepositoryPort;
        this.checkoutConsumerPort = checkoutConsumerPort;
    }

    /**
     * Creates a new checkout and persists it.
     *
     * @param username The user creating the checkout
     * @return The generated checkout code
     */
    @Override
    public String createCheckout(String username) {
        // 1. Create domain entity - business rules are enforced in constructor
        Checkout checkout = new Checkout(username);
        // 2. Persist via output port
        checkoutRepositoryPort.save(checkout);
        // 3. Return to adapter layer
        return checkout.getCheckoutCode();
    }

    /**
     * Adds an item to an existing checkout.
     *
     * @param checkoutCode The checkout identifier
     * @param productCode  The product being added
     * @param productName  The product name
     * @param price        The price at checkout moment (important for audit trail)
     * @param quantity     The quantity being added
     * @throws CheckoutNotFoundException         if checkout doesn't exist
     * @throws CheckoutCannotBeModifiedException if checkout is already completed/cancelled
     */
    @Override
    public void addItem(String checkoutCode,
                        String productCode,
                        String productName,
                        BigDecimal price,
                        int quantity) throws CheckoutCannotBeModifiedException, CheckoutNotFoundException {
        // 1. Find checkout root from repository
        Checkout checkout = checkoutRepositoryPort.findByCheckoutCode(checkoutCode);
        // 2. Check if is null
        if (checkout == null) {
            throw new CheckoutNotFoundException("Checkout not found: " + checkoutCode);
        }
        // 3. Build value object using builder pattern (immutability)
        CheckoutItem item = new CheckoutItem.Builder()
                .productCode(productCode)
                .productName(productName)
                .price(price)
                .quantity(quantity)
                .build();
        // 4. Delegate business logic to domain entity
        checkout.addItem(item);
        // 5. Persist changes via output port
        checkoutRepositoryPort.save(checkout);
    }

    /**
     * Removes an item from a checkout.
     *
     * @param checkoutCode The checkout identifier
     * @param productCode  The product code to remove
     * @throws CheckoutNotFoundException            if checkout doesn't exist
     * @throws CheckoutCannotBeModifiedException    if checkout is completed/cancelled
     * @throws CheckoutItemCannotBeRemovedException if checkout is empty
     */
    @Override
    public void removeItem(String checkoutCode,
                           String productCode) throws CheckoutCannotBeModifiedException, CheckoutItemCannotBeRemovedException, CheckoutNotFoundException {
        // 1. Find checkout from repository
        Checkout checkout = checkoutRepositoryPort.findByCheckoutCode(checkoutCode);
        // 2. Check if is null
        if (checkout == null) {
            throw new CheckoutNotFoundException("Checkout not found: " + checkoutCode);
        }
        // 3. Delegate business logic to domain entity
        checkout.removeItem(productCode);
        // 4. Persist changes
        checkoutRepositoryPort.save(checkout);
    }

    /**
     * Retrieves a checkout's current state.
     *
     * @param checkoutCode The checkout identifier
     * @return The checkout with all items
     * @throws CheckoutNotFoundException if checkout doesn't exist
     */
    @Override
    public Checkout showCheckout(String checkoutCode) throws CheckoutNotFoundException {
        // 1. Retrieve from repository
        Checkout checkout = checkoutRepositoryPort.findByCheckoutCode(checkoutCode);
        // 2. Check if is null
        if (checkout == null) {
            throw new CheckoutNotFoundException("Checkout not found: " + checkoutCode);
        }
        // 3. Return to caller (adapter will format as JSON)
        return checkout;
    }

    /**
     * Retrieves only the checkout status.
     *
     * @param checkoutCode The checkout identifier
     * @return The current status (CREATED, COMPLETED, CANCELLED)
     * @throws CheckoutNotFoundException if checkout doesn't exist
     */
    @Override
    public CheckoutStatus showCheckoutStatus(String checkoutCode) throws CheckoutNotFoundException {
        // 1. Retrieve from repository
        Checkout checkout = checkoutRepositoryPort.findByCheckoutCode(checkoutCode);
        // 2. Check if is null
        if (checkout == null) {
            throw new CheckoutNotFoundException("Checkout not found: " + checkoutCode);
        }
        // 3. Return status
        return checkout.getStatus();
    }

    /**
     * Confirms a checkout, marking it as completed.
     *
     * @param checkoutCode The checkout identifier
     * @throws CheckoutNotFoundException          if checkout doesn't exist
     * @throws CheckoutCannotBeModifiedException  if already completed/cancelled
     * @throws CheckoutItemCannotBeEmptyException if no items in checkout
     */
    @Override
    public void confirmCheckout(String checkoutCode) throws CheckoutCannotBeModifiedException, CheckoutItemCannotBeEmptyException, CheckoutNotFoundException {
        // 1. Find checkout
        Checkout checkout = checkoutRepositoryPort.findByCheckoutCode(checkoutCode);
        // 2. Check if is null
        if (checkout == null) {
            throw new CheckoutNotFoundException("Checkout not found: " + checkoutCode);
        }
        // 3. Delegate confirmation to domain entity
        checkout.confirm();
        // 4. Persist confirmed state
        checkoutRepositoryPort.save(checkout);
        // 5. Publish event via output port (decouples this service from downstream systems)
        // This could be: Kafka, AWS SQS, or any event system
        checkoutConsumerPort.consume(checkout);
    }

    /**
     * Cancels a checkout.
     *
     * @param checkoutCode The checkout identifier
     * @throws CheckoutNotFoundException         if checkout doesn't exist
     * @throws CheckoutCannotBeModifiedException if already completed
     */
    @Override
    public void cancelCheckout(String checkoutCode) throws CheckoutCannotBeModifiedException, CheckoutNotFoundException {
        // 1. Find checkout
        Checkout checkout = checkoutRepositoryPort.findByCheckoutCode(checkoutCode);
        // 2. Check if is null
        if (checkout == null) {
            throw new CheckoutNotFoundException("Checkout not found: " + checkoutCode);
        }
        // 3. Delegate cancellation to domain entity
        checkout.cancel();
        // 4. Persist cancelled state
        checkoutRepositoryPort.save(checkout);
    }
}
