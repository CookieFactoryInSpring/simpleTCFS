package fr.univcotedazur.simpletcfs.cli.commands;

import fr.univcotedazur.simpletcfs.cli.CliContext;
import fr.univcotedazur.simpletcfs.cli.model.CliCustomer;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.restclient.test.autoconfigure.RestClientTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.web.client.MockRestServiceServer;
import org.springframework.web.client.RestClientResponseException;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.requestTo;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withServerError;

@RestClientTest(CustomerCommands.class)
@Import({RestTestConfig.class, CliContext.class})
class CustomerCommandsTest {

    @Autowired
    private CustomerCommands customerCommands;

    @Autowired
    private CliContext cliContext;

    @Autowired
    private MockRestServiceServer mockServer;

    @Test
    void updateCustomersPreservesContextWhenBackendFails() {
        CliCustomer existingCustomer = new CliCustomer("kadoc", "5251896983");
        existingCustomer.setId(1L);
        cliContext.getCustomers().put(existingCustomer.getName(), existingCustomer);
        mockServer.expect(requestTo(RestTestConfig.TEST_BASE_URL + CustomerCommands.BASE_URI))
                .andRespond(withServerError());

        assertThrows(RestClientResponseException.class, customerCommands::updateCustomers);

        assertEquals(1, cliContext.getCustomers().size());
        assertSame(existingCustomer, cliContext.getCustomers().get("kadoc"));
        mockServer.verify();
    }
}
