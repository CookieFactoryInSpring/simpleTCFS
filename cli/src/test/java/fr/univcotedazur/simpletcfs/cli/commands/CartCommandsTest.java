package fr.univcotedazur.simpletcfs.cli.commands;

import fr.univcotedazur.simpletcfs.cli.CliContext;
import fr.univcotedazur.simpletcfs.cli.model.CartElement;
import fr.univcotedazur.simpletcfs.cli.model.CliCustomer;
import fr.univcotedazur.simpletcfs.cli.model.CookieEnum;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.restclient.test.autoconfigure.RestClientTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.web.client.MockRestServiceServer;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.requestTo;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withSuccess;

@RestClientTest(CartCommands.class)
@Import({RestTestConfig.class, CliContext.class})
class CartCommandsTest {

    @Autowired
    private CartCommands cartCommands;

    @Autowired
    private CliContext cliContext;

    @Autowired
    private MockRestServiceServer mockServer;

    @Test
    void addToCartDeserializesTheBackendItemResponse() {
        CliCustomer customer = new CliCustomer("kadoc", "5251896983");
        customer.setId(1L);
        cliContext.getCustomers().put("kadoc", customer);
        mockServer.expect(requestTo(RestTestConfig.TEST_BASE_URL + "/customers/1/cart"))
                .andRespond(withSuccess("{\"cookie\":\"CHOCOLALALA\",\"quantity\":12}", MediaType.APPLICATION_JSON));

        CartElement item = cartCommands.addToCart("kadoc", CookieEnum.CHOCOLALALA, 12);

        assertEquals(CookieEnum.CHOCOLALALA, item.getCookie());
        assertEquals(12, item.getQuantity());
        mockServer.verify();
    }
}
