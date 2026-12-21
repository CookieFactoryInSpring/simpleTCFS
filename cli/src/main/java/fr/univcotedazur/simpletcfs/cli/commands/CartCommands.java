package fr.univcotedazur.simpletcfs.cli.commands;

import fr.univcotedazur.simpletcfs.cli.CliContext;
import fr.univcotedazur.simpletcfs.cli.model.CartElement;
import fr.univcotedazur.simpletcfs.cli.model.CliOrder;
import fr.univcotedazur.simpletcfs.cli.model.CookieEnum;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.shell.core.command.annotation.Argument;
import org.springframework.shell.core.command.annotation.Command;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

import java.util.Set;

@Component
public class CartCommands {

    public static final String BASE_URI = "/customers";

    private final RestClient restClient;

    private final CliContext cliContext;

    public CartCommands(RestClient restClient, CliContext cliContext) {
        this.restClient = restClient;
        this.cliContext = cliContext;
    }

    @Command(name = "show-cart", description = "Show cart content of customer (show-cart CUSTOMER_NAME)")
    public Set<CartElement> showCart(@Argument(index = 0) String name) {
        // Spring-shell is catching exception (could be the case if name is not from a valid customer)
        return restClient.get()
                .uri(getUriForCustomer(name))
                .retrieve()
                .body(new ParameterizedTypeReference<>() {
                });
    }

    @Command(name = "add-to-cart", description = "Add cookie to cart of customer (add-to-cart CUSTOMER_NAME COOKIE_NAME QUANTITY)")
    public CartElement addToCart(@Argument(index = 0) String name, @Argument(index = 1) CookieEnum cookie,
                                 @Argument(index = 2) int quantity) {
        // Spring-shell is catching exception (could be the case if name is not from a valid customer)
        return restClient.post()
                .uri(getUriForCustomer(name))
                .body(new CartElement(cookie, quantity))
                .retrieve()
                .body(CartElement.class);
    }

    @Command(name = "remove-from-cart", description = "Remove cookie from cart of customer (remove-from-cart CUSTOMER_NAME COOKIE_NAME QUANTITY)")
    public CartElement removeFromCart(@Argument(index = 0) String name, @Argument(index = 1) CookieEnum cookie,
                                      @Argument(index = 2) int quantity) {
        return addToCart(name, cookie, -quantity);
    }

    @Command(name = "validate-cart", description = "Validate cart of customer (validate-cart CUSTOMER_NAME)")
    public CliOrder validateCart(@Argument(index = 0) String name) {
        return restClient.post()
                .uri(getUriForCustomer(name) + "/validate")
                .retrieve()
                .body(CliOrder.class);
    }

    private String getUriForCustomer(String name) {
        return BASE_URI + "/" + cliContext.getCustomers().get(name).getId() + "/cart";
    }

}
