package fr.univcotedazur.simpletcfs.customer.components;

import fr.univcotedazur.simpletcfs.customer.entities.Cookies;
import fr.univcotedazur.simpletcfs.customer.entities.Customer;
import fr.univcotedazur.simpletcfs.customer.entities.Item;
import fr.univcotedazur.simpletcfs.order.entities.Order;
import fr.univcotedazur.simpletcfs.order.repositories.OrderRepository;
import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Random;
import java.util.Set;

@SpringBootTest
public class NplusOneDemoTest {

    private static final int CUSTOMER_COUNT = 10;
    private static final int ORDERS_PER_CUSTOMER = 2;

    private static final Logger log = LoggerFactory.getLogger(NplusOneDemoTest.class);
    @Autowired
    private CustomerRegistry registry;

    @Autowired
    private OrderRepository orderRepository;

    @Autowired
    private EntityManager entityManager;

    @BeforeEach
    void setUpContext() throws Exception {
        for (int i = 0; i < CUSTOMER_COUNT; i++) {
            Long customerId = registry.register("john-" + i, "12348969%02d".formatted(i)).getId();
            createManyRandomOrders(customerId, ORDERS_PER_CUSTOMER);
        }
    }

    @Test
    @Transactional
    public void showNplusOneProblem() throws Exception {
        // The setup runs in this test transaction. Persist it and evict the first-level cache
        // so that the following reads and lazy collection accesses execute SQL queries.
        entityManager.flush();
        entityManager.clear();

        List<Customer> customers = registry.findAll();
        log.info("Customers are loaded (not their orders): {}", customers.size());
        log.info("Waiting 1 second");
        Thread.sleep(1000);
        log.info("Now each customer's orders are accessed");
        // One query loads customers; each lazy orders collection then causes one additional query.
        customers.forEach(customer -> customer.getOrders().forEach(order ->
                log.info("{}: order {} with price {}", customer.getName(), order.getId(), order.getPrice())));
    }

    private void createManyRandomOrders(Long customerId, int count) throws Exception {
        Random random = new Random();
        Customer john = registry.retrieveCustomer(customerId);
        for (int i = 0; i < count; i++) {
            Set<Item> items = Set.of(
                    new Item(Cookies.CHOCOLALALA, random.nextInt(1, 5)),
                    new Item(Cookies.DARK_TEMPTATION, random.nextInt(2, 10)));
            john.setCart(items);
            // price is random and wrong, but we don't care for this test
            orderRepository.save(new Order(john, john.getCart(), random.nextDouble(10, 100), "payReceiptIdOK" + i));
        }
    }

}
