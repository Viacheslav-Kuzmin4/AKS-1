package web;

import jakarta.annotation.PostConstruct;
import jakarta.ejb.EJB;
import jakarta.faces.application.FacesMessage;
import jakarta.faces.context.FacesContext;
import jakarta.faces.view.ViewScoped;
import jakarta.inject.Named;
import model.Category;
import model.Product;
import service.CategoryService;
import service.ProductService;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.List;

@Named("productBean")
@ViewScoped
public class ProductBean implements Serializable {

    private static final long serialVersionUID = 1L;

    @EJB
    private ProductService productService;

    @EJB
    private CategoryService categoryService;

    private List<Product> products;
    private List<Category> categories;
    private Product current = new Product();
    private Long selectedCategoryId;

    @PostConstruct
    public void init() {
        categories = categoryService.findAll();
        loadProducts();
    }

    private void loadProducts() {
        products = productService.findAll();
    }

    public void save() {
        try {
            Category category = categoryService.findById(selectedCategoryId);
            current.setCategory(category);
            productService.save(current);
            current = new Product();
            selectedCategoryId = null;
            loadProducts();
            addInfo("Изделие сохранено");
        } catch (Exception e) {
            addError("Ошибка: " + e.getMessage());
        }
    }

    public void edit(Product product) {
        this.current = product;
        this.selectedCategoryId = product.getCategory() != null
                ? product.getCategory().getId() : null;
    }

    public void delete(Product product) {
        try {
            productService.delete(product.getId());
            loadProducts();
            addInfo("Изделие удалено");
        } catch (Exception e) {
            addError("Ошибка: " + e.getMessage());
        }
    }

    public void cancelEdit() {
        current = new Product();
        selectedCategoryId = null;
    }

    private void addInfo(String msg) {
        FacesContext.getCurrentInstance().addMessage(null,
                new FacesMessage(FacesMessage.SEVERITY_INFO, msg, null));
    }

    private void addError(String msg) {
        FacesContext.getCurrentInstance().addMessage(null,
                new FacesMessage(FacesMessage.SEVERITY_ERROR, msg, null));
    }

    // Геттеры и сеттеры
    public List<Product> getProducts() { return products; }
    public List<Category> getCategories() { return categories; }
    public Product getCurrent() { return current; }
    public void setCurrent(Product current) { this.current = current; }
    public Long getSelectedCategoryId() { return selectedCategoryId; }
    public void setSelectedCategoryId(Long selectedCategoryId) { this.selectedCategoryId = selectedCategoryId; }
}