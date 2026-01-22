package models;

public class Order {
    public long id;
    public long petId;
    public int quantity;
    public String shipDate;
    public OrderStatus status;
    public boolean complete;
}

