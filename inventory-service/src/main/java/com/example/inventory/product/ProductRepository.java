package com.example.inventory.product;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface ProductRepository extends JpaRepository<Product, Long> {

    @Modifying
    @Query("update Product p set p.available = p.available - :qty "
            + "where p.id = :id and p.available >= :qty")
    int reserve(@Param("id") Long id, @Param("qty") int qty);
}