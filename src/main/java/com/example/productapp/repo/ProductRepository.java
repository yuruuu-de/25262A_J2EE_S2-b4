package com.example.productapp.repo;

import com.example.productapp.domain.Product;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface ProductRepository extends JpaRepository<Product, Long> {
  @Query("select p from Product p join fetch p.category order by p.id desc")
  List<Product> findAllWithCategory();

  @Query(
      "select p from Product p join fetch p.category where lower(p.name) like lower(concat('%', :q, '%')) order by p.id desc")
  List<Product> searchByName(@Param("q") String q);
}

