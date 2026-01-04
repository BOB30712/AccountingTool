package org.bob.repo;

import jakarta.persistence.EntityManager;
import jakarta.persistence.TypedQuery;
import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.CriteriaQuery;
import jakarta.persistence.criteria.Predicate;
import jakarta.persistence.criteria.Root;
import org.bob.entity.Expense;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;

import java.util.ArrayList;
import java.util.List;

public class ExpenseRepositoryCustomImpl implements ExpenseRepositoryCustom{

    private final EntityManager em;

    // 透過建構子注入 EntityManager
    public ExpenseRepositoryCustomImpl(EntityManager em) {
        this.em = em;
    }
    @Override
    public Page<Expense> searchWithCriteria(String keyword, Double minAmount, Pageable pageable) {
        CriteriaBuilder cb = em.getCriteriaBuilder();

        // 1. 建構計數查詢（用於取得總筆數）
        CriteriaQuery<Long> countQuery = cb.createQuery(Long.class);
        Root<Expense> countRoot = countQuery.from(Expense.class);
        countQuery.select(cb.count(countRoot));
        List<Predicate> countPredicates = buildPredicates(keyword, minAmount, cb, countRoot);

        countQuery.where(countPredicates.toArray(new Predicate[0]));
        Long total = em.createQuery(countQuery).getSingleResult();

        // 2. 建構資料查詢（取得當前頁內容）
        CriteriaQuery<Expense> dataQuery = cb.createQuery(Expense.class);
        Root<Expense> dataRoot = dataQuery.from(Expense.class);
        dataQuery.select(dataRoot);
        List<Predicate> dataPredicates = buildPredicates(keyword, minAmount, cb, dataRoot);
        dataQuery.where(dataPredicates.toArray(new Predicate[0]));

        // 應用排序（若 Pageable 有指定 sort）
//        if (pageable.getSort().isSorted()) {
//            dataQuery.orderBy(buildOrders(pageable.getSort(), cb, dataRoot));
//        }

        TypedQuery<Expense> typedQuery = em.createQuery(dataQuery);

        // 設定分頁參數
        typedQuery.setFirstResult((int) pageable.getOffset());
        typedQuery.setMaxResults(pageable.getPageSize());

        List<Expense> content = typedQuery.getResultList();

        // 3. 封裝成 Page 物件返回
        return new PageImpl<>(content, pageable, total);
    }

    // 抽出條件建構邏輯
    private List<Predicate> buildPredicates(String keyword, Double minAmount,
                                            CriteriaBuilder cb, Root<Expense> root) {
        List<Predicate> predicates = new ArrayList<>();

        if (keyword != null && !keyword.isBlank()) {
            predicates.add(cb.like(cb.lower(root.get("description")),
                    "%" + keyword.toLowerCase() + "%"));
        }
        if (minAmount != null) {
            predicates.add(cb.greaterThanOrEqualTo(root.get("amount"), minAmount));
        }
        return predicates;
    }

    // 處理排序
//    private List<javax.persistence.criteria.Order> buildOrders(
//            org.springframework.data.domain.Sort sort, CriteriaBuilder cb, Root<Expense> root) {
//        List<javax.persistence.criteria.Order> orders = new ArrayList<>();
//        sort.forEach(order -> {
//            if (order.isAscending()) {
//                orders.add(cb.asc(root.get(order.getProperty())));
//            } else {
//                orders.add(cb.desc(root.get(order.getProperty())));
//            }
//        });
//        return orders;
//    }
}
