package web;

import jakarta.annotation.PostConstruct;
import jakarta.ejb.EJB;
import jakarta.faces.application.FacesMessage;
import jakarta.faces.context.FacesContext;
import jakarta.faces.view.ViewScoped;
import jakarta.inject.Named;
import model.Category;
import service.CategoryService;

import java.io.Serializable;
import java.util.List;

@Named("categoryBean")
@ViewScoped
public class CategoryBean implements Serializable {

    private static final long serialVersionUID = 1L;

    @EJB
    private CategoryService categoryService;

    private List<Category> categories;
    private Category current = new Category();

    @PostConstruct
    public void init() {
        loadCategories();
    }

    private void loadCategories() {
        categories = categoryService.findAll();
    }

    public void save() {
        try {
            categoryService.save(current);
            current = new Category();
            loadCategories();
            addInfo("Категория сохранена");
        } catch (Exception e) {
            addError("Ошибка сохранения: " + e.getMessage());
        }
    }

    public void edit(Category category) {
        this.current = category;
    }

    public void delete(Category category) {
        try {
            categoryService.delete(category.getId());
            loadCategories();
            addInfo("Категория удалена");
        } catch (Exception e) {
            addError("Ошибка удаления: " + e.getMessage());
        }
    }

    public void cancelEdit() {
        current = new Category();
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
    public List<Category> getCategories() { return categories; }
    public Category getCurrent() { return current; }
    public void setCurrent(Category current) { this.current = current; }
}