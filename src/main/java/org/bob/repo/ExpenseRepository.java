package org.bob.repo;

import org.bob.entity.Expense;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface ExpenseRepository extends JpaRepository<Expense,Long>,ExpenseRepositoryCustom{


    // 查詢所有資料並支援分頁
    //Page<Expense> findAlltoPage(Pageable pageable);

    // 示例：根據名稱模糊查詢並分頁
    //Page<Expense> findByNameContainingIgnoreCase(String name, Pageable pageable);

}
