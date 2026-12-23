package integration;

import exception.InsufficientStockException;
import model.Cart;
import model.Customer;
import model.Product;
import org.junit.jupiter.api.Test;
import repository.inmemory.*;
import service.impl.InvoiceServiceImpl;
import service.impl.OrderServiceImpl;

import java.math.BigDecimal;
import java.util.List;
import java.util.concurrent.*;

import static org.junit.jupiter.api.Assertions.*;

/** Two customers buy the last item at the same time. Only one should succeed. */
class ConcurrentOrderIT {

    @Test
    void lastItemCannotBeSoldTwice() throws Exception {
        InMemoryProductRepository products = new InMemoryProductRepository();
        InMemoryCustomerRepository customers = new InMemoryCustomerRepository();
        InMemoryCartRepository carts = new InMemoryCartRepository();
        InMemoryOrderRepository orders = new InMemoryOrderRepository();
        ExecutorService executor = Executors.newFixedThreadPool(2);

        // Each worker reads the stock, then waits for the other before using the value.
        CyclicBarrier bothRead = new CyclicBarrier(2);
        ThreadLocal<Boolean> waited = ThreadLocal.withInitial(() -> false);
        Product last = new Product(1, "Last one", BigDecimal.TEN, 1) {
            @Override
            public int getQuantity() {
                int quantity = super.getQuantity();
                if (Thread.currentThread().getName().startsWith("pool-") && !waited.get()) {
                    waited.set(true);
                    try {
                        bothRead.await(1, TimeUnit.SECONDS);
                    } catch (Exception ignored) {
                        // The other worker is blocked by a lock, which is fine.
                    }
                }
                return quantity;
            }
        };
        products.save(last);
        for (int id = 1; id <= 2; id++) {
            customers.save(new Customer(id, "A", "B", "a@b.pl"));
            Cart cart = Cart.create();
            cart.addProduct(last, 1);
            carts.save(id, cart);
        }
        OrderServiceImpl service = new OrderServiceImpl(orders, customers, carts, products,
            new InvoiceServiceImpl(new InMemoryInvoiceRepository(), orders), executor);

        try {
            int succeeded = 0;
            for (var future : List.of(
                    service.createOrderAsync(1, null), service.createOrderAsync(2, null))) {
                try {
                    future.get(10, TimeUnit.SECONDS);
                    succeeded++;
                } catch (ExecutionException e) {
                    assertInstanceOf(InsufficientStockException.class, e.getCause());
                }
            }
            assertEquals(1, succeeded, "The single item was sold more than once");
        } finally {
            executor.shutdownNow();
        }
    }
}
