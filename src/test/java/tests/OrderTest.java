package tests;

import base.BaseTest;
import models.Order;
import models.OrderStatus;
import org.junit.jupiter.api.*;
import services.OrderService;
import java.util.HashSet;
import java.util.Objects;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;


public class OrderTest extends BaseTest {
    private OrderService orderService;
    private final long petId = 1L;
    private final Set<Long> createdOrderIds = new HashSet<>();

    @BeforeEach
    void setUp() {
        orderService = new OrderService();
        createdOrderIds.clear();
    }

    @AfterEach
    void tearDown() {
        for (Long orderId : createdOrderIds) {
            var response = orderService.deleteOrder(orderId);
            if (response.getStatusCode() == 200) {
                System.out.println("Удален order с ID: " + orderId);
            }
        }
        createdOrderIds.clear();
    }

    private Order createOrder(Long id, Integer quantity, OrderStatus status, Boolean complete) {
        Order order = new Order();
        order.id = Objects.requireNonNullElse(id, System.currentTimeMillis());
        order.petId = petId;
        order.quantity = Objects.requireNonNullElse(quantity, 1);
        order.shipDate = "2025-01-23T10:00:00.000Z";
        order.status = Objects.requireNonNullElse(status, OrderStatus.placed);
        order.complete = Objects.requireNonNullElse(complete, false);
        return order;
    }

    private long createAndSaveOrder(Order order) {
        var response = orderService.createOrder(order);
        assertEquals(200, response.getStatusCode(), "Ожидался статус код 200 при создании заказа");
        createdOrderIds.add(order.id);
        return order.id;
    }
    
    @Test
    void testCreateOrder() {
        Order order = createOrder(null, null, null, null);
        long orderId = createAndSaveOrder(order);

        var response = orderService.getOrderById(orderId);
        Order createdOrder = response.as(Order.class);
        assertEquals(orderId, createdOrder.id, "ID заказа должен совпадать");
        assertEquals(petId, createdOrder.petId, "ID питомца должен совпадать");
        assertEquals(1, createdOrder.quantity, "Количество должно быть 1");
        assertEquals(OrderStatus.placed, createdOrder.status, "Статус должен быть 'placed'");
        assertFalse(createdOrder.complete, "Заказ не должен быть выполнен");
    }

    @Test
    void testGetOrderById() {
        long orderId = System.currentTimeMillis();
        Order order = createOrder(orderId, null, null, null);
        createAndSaveOrder(order);

        var response = orderService.getOrderById(orderId);

        assertEquals(200, response.getStatusCode(),
                "Ожидался статус код 200 при получении заказа");

        Order retrievedOrder = response.as(Order.class);
        assertEquals(orderId, retrievedOrder.id, "ID должен совпадать");
        assertEquals(petId, retrievedOrder.petId, "ID питомца должен совпадать");
        assertEquals(OrderStatus.placed, retrievedOrder.status, "Статус должен быть 'placed'");
    }

    @Test
    void testCreateOrderWithApprovedStatus() {
        Order order = createOrder(System.currentTimeMillis(), 2, OrderStatus.approved, true);
        createAndSaveOrder(order);
        var response = orderService.getOrderById(order.id);

        Order createdOrder = response.as(Order.class);
        assertEquals(OrderStatus.approved, createdOrder.status,
                "Статус должен быть 'approved'");
        assertTrue(createdOrder.complete, "Заказ должен быть выполнен");
        assertEquals(2, createdOrder.quantity, "Количество должно быть 2");
    }

    @Test
    void testCreateOrderWithDeliveredStatus() {
        Order order = createOrder(System.currentTimeMillis() , 3, OrderStatus.delivered, true);
        createAndSaveOrder(order);
        var response = orderService.getOrderById(order.id);

        Order createdOrder = response.as(Order.class);
        assertEquals(OrderStatus.delivered, createdOrder.status,
                "Статус должен быть 'delivered'");
    }

    @Test
    void testGetInventory() {
        var response = orderService.getInventory();

        assertEquals(200, response.getStatusCode(),
                "Ожидался статус код 200 при получении инвентаря");

        var inventory = response.getBody().jsonPath().getMap("$");
        assertNotNull(inventory, "Инвентарь не должен быть null");
        assertFalse(inventory.isEmpty(), "Инвентарь не должен быть пустым");

        assertTrue(inventory.containsKey("available") || 
                   inventory.containsKey("pending") || 
                   inventory.containsKey("sold"),
                "Инвентарь должен содержать хотя бы один статус питомцев");
    }

    @Test
    void testGetNonExistentOrder() {
        long nonExistentOrderId = 999999999L;
        var response = orderService.getOrderById(nonExistentOrderId);

        assertEquals(404, response.getStatusCode(),
                "Ожидался статус код 404 для несуществующего заказа");
    }

    @Test
    void testDeleteOrder() {
        long orderId = System.currentTimeMillis();
        Order order = createOrder(orderId, null, null, null);
        createAndSaveOrder(order);
        
        var response = orderService.deleteOrder(orderId);

        assertEquals(200, response.getStatusCode(),
                "Ожидался статус код 200 при удалении заказа");

        var getResponse = orderService.getOrderById(orderId);
        assertEquals(404, getResponse.getStatusCode(),
                "После удаления заказ не должен существовать (404)");
        createdOrderIds.remove(orderId);
    }

    @Test
    void testCreateOrderWithLargeQuantity() {
        Order order = createOrder(System.currentTimeMillis(), 10, null, null);
        createAndSaveOrder(order);
        var response = orderService.getOrderById(order.id);

        Order createdOrder = response.as(Order.class);
        assertEquals(10, createdOrder.quantity,
                "Количество должно быть 10");
    }

    @Test
    void testDeleteNonExistentOrder() {
        long nonExistentOrderId = 888888888L;
        var response = orderService.deleteOrder(nonExistentOrderId);

        assertEquals(404, response.getStatusCode(),
                "Ожидался статус код 404 для несуществующего заказа");
    }
}
