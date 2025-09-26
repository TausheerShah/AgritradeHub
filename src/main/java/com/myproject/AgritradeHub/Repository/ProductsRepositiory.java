package com.myproject.AgritradeHub.Repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.myproject.AgritradeHub.Model.Products;
import com.myproject.AgritradeHub.Model.Products.ProductStatus;
import com.myproject.AgritradeHub.Model.Users;

public interface ProductsRepositiory extends JpaRepository<Products, Long> {

	List<Products> findAllByCategory(String category);

	List<Products> findAllByCategoryAndStatus(String category, ProductStatus available);

	Object countByFarmer(Users farmer);

	List<Products> findAllByFarmer(Users farmer);

}
