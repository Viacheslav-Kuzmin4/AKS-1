package service;

import jakarta.ejb.Stateless;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.persistence.TypedQuery;
import model.Category;

import java.util.List;

@Stateless
public class CategoryService {

    @PersistenceContext(unitName = "appPU")
    private EntityManager em;

    /** Вернуть все категории, отсортированные по имени. */
    public List<Category> findAll() {
        TypedQuery<Category> query = em.createQuery(
                "SELECT c FROM Category c ORDER BY c.name", Category.class);
        return query.getResultList();
    }

    /** Найти категорию по ID. */
    public Category findById(Long id) {
        return em.find(Category.class, id);
    }

    /** Создать новую категорию или обновить существующую. */
    public Category save(Category category) {
        if (category.getId() == null) {
            em.persist(category);          // INSERT
            return category;
        } else {
            return em.merge(category);     // UPDATE
        }
    }

    /** Удалить категорию по ID. */
    public void delete(Long id) {
        Category category = em.find(Category.class, id);
        if (category != null) {
            em.remove(category);           // DELETE
        }
    }

    /** Найти категории по части названия (JPQL с параметром). */
    public List<Category> findByNameContaining(String fragment) {
        return em.createQuery(
                        "SELECT c FROM Category c WHERE LOWER(c.name) LIKE LOWER(:fragment)",
                        Category.class)
                .setParameter("fragment", "%" + fragment + "%")
                .getResultList();
    }
}