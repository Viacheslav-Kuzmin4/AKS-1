package service;

import jakarta.ejb.Stateless;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.persistence.TypedQuery;
import model.Category;
import model.Product;

import java.math.BigDecimal;
import java.util.List;

@Stateless
public class ProductService {

    @PersistenceContext(unitName = "appPU")
    private EntityManager em;

    public List<Product> findAll() {
        return em.createQuery(
                        "SELECT p FROM Product p JOIN FETCH p.category ORDER BY p.name",
                        Product.class)
                .getResultList();
    }

    public Product findById(Long id) {
        return em.find(Product.class, id);
    }

    public Product save(Product product) {
        if (product.getId() == null) {
            em.persist(product);
            return product;
        } else {
            return em.merge(product);
        }
    }

    public void delete(Long id) {
        Product product = em.find(Product.class, id);
        if (product != null) {
            em.remove(product);
        }
    }

    /** Найти все изделия заданной категории. */
    public List<Product> findByCategory(Long categoryId) {
        return em.createQuery(
                        "SELECT p FROM Product p WHERE p.category.id = :catId",
                        Product.class)
                .setParameter("catId", categoryId)
                .getResultList();
    }

    /** Найти изделия дешевле указанной цены. */
    public List<Product> findByPriceLessThan(BigDecimal maxPrice) {
        return em.createQuery(
                        "SELECT p FROM Product p WHERE p.price < :maxPrice",
                        Product.class)
                .setParameter("maxPrice", maxPrice)
                .getResultList();
    }
}