package fr.univcotedazur.simpletcfs.common.controllers;

import fr.univcotedazur.simpletcfs.cashier.exceptions.PaymentException;
import fr.univcotedazur.simpletcfs.common.dto.ErrorDTO;
import fr.univcotedazur.simpletcfs.customer.controllers.CartController;
import fr.univcotedazur.simpletcfs.customer.controllers.CustomerCareController;
import fr.univcotedazur.simpletcfs.customer.exceptions.CustomerIdNotFoundException;
import fr.univcotedazur.simpletcfs.customer.exceptions.EmptyCartException;
import fr.univcotedazur.simpletcfs.customer.exceptions.NegativeQuantityException;
import fr.univcotedazur.simpletcfs.order.exceptions.OrderIdNotFoundException;
import fr.univcotedazur.simpletcfs.order.controllers.OrderController;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice(assignableTypes = {CustomerCareController.class, CartController.class, OrderController.class})
public class GlobalControllerAdvice {

    @ExceptionHandler({CustomerIdNotFoundException.class})
    @ResponseStatus(HttpStatus.NOT_FOUND)
    public ErrorDTO handleExceptions(CustomerIdNotFoundException e) {
        return new ErrorDTO("Customer not found", e.getId() + " is not a valid customer Id");
    }

    @ExceptionHandler({OrderIdNotFoundException.class})
    @ResponseStatus(HttpStatus.NOT_FOUND)
    public ErrorDTO handleExceptions(OrderIdNotFoundException e) {
        return new ErrorDTO("Order not found", e.getId() + " is not a valid order Id");
    }

    @ExceptionHandler({EmptyCartException.class})
    @ResponseStatus(HttpStatus.FORBIDDEN)
    public ErrorDTO handleExceptions(EmptyCartException e) {
        return new ErrorDTO("Cart is empty", "from Customer " + e.getName());
    }

    @ExceptionHandler({NegativeQuantityException.class})
    @ResponseStatus(HttpStatus.FORBIDDEN)
    public ErrorDTO handleExceptions(NegativeQuantityException e) {
        return new ErrorDTO("Attempting to update the cookie quantity to a negative value",
                "from Customer " + e.getName() + " with cookie " + e.getCookie() +
                        " leading to quantity " + e.getPotentialQuantity());
    }

    @ExceptionHandler({PaymentException.class})
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public ErrorDTO handleExceptions(PaymentException e) {
        return new ErrorDTO("Payment was rejected", "from Customer " + e.getName() + " for amount " + e.getAmount());
    }


}
