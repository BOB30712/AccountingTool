package org.bob.service;

import jakarta.transaction.Transactional;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.CriteriaQuery;
import jakarta.persistence.criteria.Expression;
import jakarta.persistence.criteria.Join;
import jakarta.persistence.criteria.JoinType;
import jakarta.persistence.criteria.Root;
import org.bob.dto.CategoryTotalDTO;
import org.bob.entity.Category;
import org.bob.entity.Expense;
import org.bob.repo.CategoryRepository;
import org.bob.repo.ExpenseRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.List;

@Service
public class CategoryService {

    @Autowired
    public ExpenseRepository expenseRepository;

    @Autowired
    public CategoryRepository categoryRepository;

    @PersistenceContext
    private EntityManager entityManager;

    @Transactional
    public void create(){

        Category category = new Category();
        category.setName("test");
        category.setMaxAmount(new BigDecimal("100.1"));

        categoryRepository.save(category);
    }

    @Transactional
    public List<CategoryTotalDTO> getCategoryTotals() {
        return categoryRepository.findCategoryTotals();
    }

    @Transactional
    public List<CategoryTotalDTO> getCategoryTotals_v2() {
        CriteriaBuilder cb = entityManager.getCriteriaBuilder();
        CriteriaQuery<CategoryTotalDTO> cq = cb.createQuery(CategoryTotalDTO.class);

        Root<Category> category = cq.from(Category.class);
        Join<Category, Expense> expense = category.join("expenses", JoinType.LEFT);

        Expression<BigDecimal> totalAmount =
                cb.coalesce(cb.sum(expense.get("amount")), BigDecimal.ZERO);

        cq.select(cb.construct(
                CategoryTotalDTO.class,
                category.get("id"),
                category.get("name"),
                totalAmount,
                category.get("maxAmount")
        ));

        cq.groupBy(category.get("id"), category.get("name"));
        cq.orderBy(cb.asc(category.get("id")));

        return entityManager.createQuery(cq).getResultList();
    }

}
