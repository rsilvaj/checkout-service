package com.rsilvaj.checkout.adapter.input.rest;

import com.rsilvaj.checkout.adapter.input.rest.dto.RequestCheckoutItemDTO;
import com.rsilvaj.checkout.adapter.input.rest.dto.ResponseCheckoutDTO;
import com.rsilvaj.checkout.domain.exception.CheckoutCannotBeModifiedException;
import com.rsilvaj.checkout.domain.exception.CheckoutItemCannotBeEmptyException;
import com.rsilvaj.checkout.domain.exception.CheckoutItemCannotBeRemovedException;
import com.rsilvaj.checkout.domain.exception.CheckoutNotFoundException;
import com.rsilvaj.checkout.domain.model.enums.CheckoutStatus;
import com.rsilvaj.checkout.domain.service.CheckoutService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import static com.rsilvaj.checkout.adapter.input.rest.converter.ResponseCheckoutDTOConverter.convertCheckoutToResponseCheckoutDTO;

@RestController
@RequestMapping("/checkout")
public class CheckoutController {

    private final CheckoutService checkoutService;

    public CheckoutController(CheckoutService checkoutService) {
        this.checkoutService = checkoutService;
    }

    /**
     * Creates a new checkout for the given user.
     *
     * @param username The user creating the checkout
     * @return The checkout code (unique identifier for subsequent operations)
     */
    @PostMapping("/{username}")
    public String createCheckout(@PathVariable String username) {
        return checkoutService.createCheckout(username);
    }

    /**
     * Adds an item to an existing checkout.
     *
     * @param checkoutCode           The checkout to modify
     * @param requestCheckoutItemDTO The item to add (includes @NotNull, @Positive validations)
     * @throws CheckoutNotFoundException         if checkout doesn't exist
     * @throws CheckoutCannotBeModifiedException if checkout is completed/cancelled
     */
    @PostMapping("/add-item/{checkoutCode}")
    public void addItem(@PathVariable String checkoutCode,
                        @RequestBody RequestCheckoutItemDTO requestCheckoutItemDTO) throws CheckoutCannotBeModifiedException, CheckoutNotFoundException {
        checkoutService.addItem(checkoutCode,
                requestCheckoutItemDTO.productCode(),
                requestCheckoutItemDTO.productName(),
                requestCheckoutItemDTO.price(),
                requestCheckoutItemDTO.quantity());
    }

    /**
     * Removes an item from a checkout.
     *
     * @param checkoutCode The checkout to modify
     * @param productCode  The product to remove
     * @throws CheckoutNotFoundException            if checkout doesn't exist
     * @throws CheckoutCannotBeModifiedException    if checkout is completed/cancelled
     * @throws CheckoutItemCannotBeRemovedException if checkout is empty
     */
    @PostMapping("/remove-item/{checkoutCode}/{productCode}")
    public void removeItem(@PathVariable String checkoutCode,
                           @PathVariable String productCode) throws CheckoutCannotBeModifiedException, CheckoutItemCannotBeRemovedException, CheckoutNotFoundException {
        checkoutService.removeItem(checkoutCode, productCode);
    }

    /**
     * Confirms a checkout, marking it as completed.
     *
     * @param checkoutCode The checkout to confirm
     * @throws CheckoutNotFoundException          if checkout doesn't exist
     * @throws CheckoutCannotBeModifiedException  if already completed/cancelled
     * @throws CheckoutItemCannotBeEmptyException if checkout has no items
     */
    @PostMapping("/confirm/{checkoutCode}")
    public void confirm(@PathVariable String checkoutCode) throws CheckoutCannotBeModifiedException, CheckoutItemCannotBeEmptyException, CheckoutNotFoundException {
        checkoutService.confirmCheckout(checkoutCode);
    }

    /**
     * Cancels a checkout.
     *
     * @param checkoutCode The checkout to cancel
     * @throws CheckoutNotFoundException         if checkout doesn't exist
     * @throws CheckoutCannotBeModifiedException if already completed
     */
    @PostMapping("/cancel/{checkoutCode}")
    public void cancel(@PathVariable String checkoutCode) throws CheckoutCannotBeModifiedException, CheckoutNotFoundException {
        checkoutService.cancelCheckout(checkoutCode);
    }

    /**
     * Retrieves a checkout's complete state.
     *
     * @param checkoutCode The checkout to retrieve
     * @return The checkout with all its items
     * @throws CheckoutNotFoundException if checkout doesn't exist
     */
    @GetMapping("/{checkoutCode}")
    public ResponseCheckoutDTO getCheckout(@PathVariable String checkoutCode) throws CheckoutNotFoundException {
        return convertCheckoutToResponseCheckoutDTO(checkoutService.showCheckout(checkoutCode));
    }

    /**
     * Retrieves only the checkout status.
     *
     * @param checkoutCode The checkout to check
     * @return The current status
     * @throws CheckoutNotFoundException if checkout doesn't exist
     */
    @GetMapping("/{checkoutCode}/status")
    public CheckoutStatus getCheckoutStatus(@PathVariable String checkoutCode) throws CheckoutNotFoundException {
        return checkoutService.showCheckoutStatus(checkoutCode);
    }

}
