package web;

import jakarta.annotation.PostConstruct;
import jakarta.ejb.EJB;
import jakarta.faces.application.FacesMessage;
import jakarta.faces.context.FacesContext;
import jakarta.faces.view.ViewScoped;
import jakarta.inject.Named;
import model.Order;
import model.OrderStatus;
import model.Product;
import service.OrderService;
import service.ProductService;

import java.io.Serializable;
import java.util.List;

/**
 * Managed bean для работы с заказами.
 * Область видимости @ViewScoped: бин живёт, пока пользователь на странице orders.xhtml,
 * и переживает AJAX-обновления (кнопки «Создать», «Обновить», «Удалить»).
 */
@Named("orderBean")
@ViewScoped
public class OrderBean implements Serializable {

    private static final long serialVersionUID = 1L;

    @EJB
    private OrderService orderService;

    @EJB
    private ProductService productService;

    /** Список заказов для отображения в таблице. */
    private List<Order> orders;

    /** Список изделий для выпадающего списка в форме создания. */
    private List<Product> products;

    // Поля формы создания заказа
    private String customerName;
    private Long selectedProductId;
    private Integer quantity = 1;

    @PostConstruct
    public void init() {
        products = productService.findAll();
        loadOrders();
    }

    private void loadOrders() {
        orders = orderService.findAll();
    }

    /** Создать новый заказ из данных формы. */
    public void create() {
        try {
            orderService.createOrder(customerName, selectedProductId, quantity);
            customerName = null;
            selectedProductId = null;
            quantity = 1;
            loadOrders();
            addInfo("Заказ создан");
        } catch (Exception e) {
            addError("Ошибка создания заказа: " + e.getMessage());
        }
    }

    /**
     * Обновить статус заказа.
     * Привязывается к кнопке в строке таблицы. Значение order.status
     * уже изменено пользователем через h:selectOneMenu в фазе Update Model Values.
     */
    public void updateStatus(Order order) {
        try {
            orderService.updateStatus(order.getId(), order.getStatus());
            loadOrders();
            addInfo("Статус заказа обновлён");
        } catch (Exception e) {
            addError("Ошибка обновления статуса: " + e.getMessage());
        }
    }

    /** Удалить заказ. */
    public void delete(Order order) {
        try {
            orderService.delete(order.getId());
            loadOrders();
            addInfo("Заказ удалён");
        } catch (Exception e) {
            addError("Ошибка удаления: " + e.getMessage());
        }
    }

    private void addInfo(String msg) {
        FacesContext.getCurrentInstance().addMessage(null,
                new FacesMessage(FacesMessage.SEVERITY_INFO, msg, null));
    }

    private void addError(String msg) {
        FacesContext.getCurrentInstance().addMessage(null,
                new FacesMessage(FacesMessage.SEVERITY_ERROR, msg, null));
    }

    // ------------------------------------------------------------
    // Геттеры и сеттеры
    // ------------------------------------------------------------

    public List<Order> getOrders() {
        return orders;
    }

    public List<Product> getProducts() {
        return products;
    }

    public String getCustomerName() {
        return customerName;
    }

    public void setCustomerName(String customerName) {
        this.customerName = customerName;
    }

    public Long getSelectedProductId() {
        return selectedProductId;
    }

    public void setSelectedProductId(Long selectedProductId) {
        this.selectedProductId = selectedProductId;
    }

    public Integer getQuantity() {
        return quantity;
    }

    public void setQuantity(Integer quantity) {
        this.quantity = quantity;
    }

    /** Массив всех статусов для h:selectOneMenu. */
    public OrderStatus[] getStatuses() {
        return OrderStatus.values();
    }
}