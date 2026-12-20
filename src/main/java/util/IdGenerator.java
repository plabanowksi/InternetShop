package util;

import java.util.concurrent.atomic.AtomicInteger;

public final class IdGenerator {

    private static final AtomicInteger PRODUCT_ID = new AtomicInteger(0);
    private static final AtomicInteger CUSTOMER_ID = new AtomicInteger(0);
    private static final AtomicInteger ORDER_ID = new AtomicInteger(0);
    private static final AtomicInteger INVOICE_ID = new AtomicInteger(0);

    private IdGenerator() {}

    public static int nextProductId() {
        return PRODUCT_ID.incrementAndGet();
    }

    public static int nextCustomerId() {
        return CUSTOMER_ID.incrementAndGet();
    }

    public static int nextOrderId() {
        return ORDER_ID.incrementAndGet();
    }

    public static int nextInvoiceId() {
        return INVOICE_ID.incrementAndGet();
    }
}