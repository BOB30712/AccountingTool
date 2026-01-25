package org.bob.repo;


import org.bob.entity.Category;
import org.bob.dto.CategoryTotalDTO;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface CategoryRepository extends JpaRepository<Category,Long> {

    @Query("""
        select new org.bob.dto.CategoryTotalDTO(
            c.id,
            c.name,
            coalesce(sum(e.amount), 0),
            c.maxAmount
        )
        from Category c
        left join c.expenses e
        group by c.id, c.name
        order by c.id
    """)
    List<CategoryTotalDTO> findCategoryTotals();

}
