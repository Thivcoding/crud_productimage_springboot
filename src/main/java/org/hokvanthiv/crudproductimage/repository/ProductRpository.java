package org.hokvanthiv.crudproductimage.repository;

import org.hokvanthiv.crudproductimage.model.Product;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ProductRpository extends JpaRepository<Product,Integer> {

}
