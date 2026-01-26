package builders;

import models.Order;
import models.OrderStatus;

public class OrderBuilder {
    private long id = System.currentTimeMillis();
    private long petId = 1L;
    private int quantity = 1;
    private String shipDate = "2025-01-23T10:00:00.000Z";
    private OrderStatus status = OrderStatus.placed;
    private boolean complete = false;

    public OrderBuilder withId(long id) {
        this.id = id;
        return this;
    }

    public OrderBuilder withPetId(long petId) {
        this.petId = petId;
        return this;
    }

    public OrderBuilder withQuantity(int quantity) {
        this.quantity = quantity;
        return this;
    }

    public OrderBuilder withShipDate(String shipDate) {
        this.shipDate = shipDate;
        return this;
    }

    public OrderBuilder withStatus(OrderStatus status) {
        this.status = status;
        return this;
    }

    public OrderBuilder withComplete(boolean complete) {
        this.complete = complete;
        return this;
    }

    public Order build() {
        Order order = new Order();
        order.id = id;
        order.petId = petId;
        order.quantity = quantity;
        order.shipDate = shipDate;
        order.status = status;
        order.complete = complete;
        return order;
    }
}
