package service;

import jakarta.ejb.Stateless;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.persistence.TypedQuery;
import model.Order;
import model.OrderStatus;
import model.Product;
import java.time.LocalDateTime;

import java.math.BigDecimal;
import java.util.List;

@Stateless
public class OrderService {

    @PersistenceContext(unitName = "appPU")
    private EntityManager em;

    public List<Order> findAll() {
        return em.createQuery(
                        "SELECT o FROM Order o JOIN FETCH o.product ORDER BY o.orderDate DESC",
                        Order.class)
                .getResultList();
    }

    public Order findById(Long id) {
        return em.find(Order.class, id);
    }

    /**
     * Создать новый заказ.
     * Общая стоимость рассчитывается автоматически как цена товара * количество.
     */
    public Order createOrder(String customerName, Long productId, int quantity) {
        Product product = em.find(Product.class, productId);
        if (product == null) {
            throw new IllegalArgumentException("Product not found: " + productId);
        }
        if (quantity <= 0) {
            throw new IllegalArgumentException("Quantity must be positive");
        }

        Order order = new Order();
        order.setCustomerName(customerName);
        order.setProduct(product);
        order.setQuantity(quantity);
        order.setTotalPrice(product.getPrice().multiply(BigDecimal.valueOf(quantity)));
        order.setStatus(OrderStatus.NEW);
        order.setOrderDate(LocalDateTime.now());

        em.persist(order);
        return order;
    }

    /** Обновить статус заказа. */
    public Order updateStatus(Long orderId, OrderStatus newStatus) {
        Order order = em.find(Order.class, orderId);
        if (order == null) {
            throw new IllegalArgumentException("Order not found: " + orderId);
        }
        order.setStatus(newStatus);
        return em.merge(order);
    }

    public void delete(Long id) {
        Order order = em.find(Order.class, id);
        if (order != null) {
            em.remove(order);
        }
    }

    /** Найти заказы по статусу. */
    public List<Order> findByStatus(OrderStatus status) {
        return em.createQuery(
                        "SELECT o FROM Order o WHERE o.status = :status ORDER BY o.orderDate DESC",
                        Order.class)
                .setParameter("status", status)
                .getResultList();
    }
}