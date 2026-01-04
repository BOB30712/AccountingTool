package org.bob.repo;

import org.bob.entity.Expense;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface ExpenseRepositoryCustom {

    Page<Expense> searchWithCriteria(String keyword, Double minAmount, Pageable pageable);
}
