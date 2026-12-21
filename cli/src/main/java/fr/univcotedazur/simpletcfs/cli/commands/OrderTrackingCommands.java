package fr.univcotedazur.simpletcfs.cli.commands;

import fr.univcotedazur.simpletcfs.cli.model.CliOrder;
import org.springframework.shell.core.command.annotation.Argument;
import org.springframework.shell.core.command.annotation.Command;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

import java.util.Set;

@Component
public class OrderTrackingCommands {

    public static final String BASE_URI = "/orders";

    private final RestClient restClient;

    public OrderTrackingCommands(RestClient restClient) {
        this.restClient = restClient;
    }

    @Command(name = "orders", description = "Show all orders")
    public Set<CliOrder> orders() {
        return restClient.get()
                .uri(BASE_URI)
                .retrieve()
                .body(new org.springframework.core.ParameterizedTypeReference<>() {
                });
    }

    @Command(name = "order-status", description = "Show order status by id (order-status ORDER_ID)")
    public String orderStatus(@Argument(index = 0) Long id) {
        return restClient.get()
                .uri(BASE_URI + "/" + id + "/status")
                .retrieve()
                .body(String.class);
    }

}
