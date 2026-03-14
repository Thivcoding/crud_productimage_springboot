package org.hokvanthiv.crudproductimage.controller;

import org.hokvanthiv.crudproductimage.model.Product;
import org.hokvanthiv.crudproductimage.service.ProductService;
import org.hokvanthiv.crudproductimage.payload.ApiResponse;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@RestController
@RequestMapping("/api/products")
public class ProductController {

    private final ProductService productService;

    public ProductController(ProductService productService){
        this.productService = productService;
    }

    // CREATE PRODUCT WITH IMAGE
    @PostMapping
    public ResponseEntity<ApiResponse<Product>> createProduct(
            @RequestParam String name,
            @RequestParam String description,
            @RequestParam Double price,
            @RequestParam Integer qty,
            @RequestParam MultipartFile image
    ) throws Exception {

        Product product = productService.saveProduct(name, description, price, qty, image);

        ApiResponse<Product> response = new ApiResponse<>(
                HttpStatus.CREATED.value(),
                "Product created successfully",
                product
        );

        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    // READ ALL
    @GetMapping
    public ResponseEntity<ApiResponse<List<Product>>> getAll(){

        List<Product> products = productService.getProduct();

        ApiResponse<List<Product>> response = new ApiResponse<>(
                HttpStatus.OK.value(),
                "All products retrieved successfully",
                products
        );

        return ResponseEntity.ok(response);
    }

    // READ BY ID
    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<Product>> getById(@PathVariable Integer id){

        Product product = productService.getProductById(id);

        if(product == null){
            ApiResponse<Product> response = new ApiResponse<>(
                    HttpStatus.NOT_FOUND.value(),
                    "Product not found",
                    null
            );
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(response);
        }

        ApiResponse<Product> response = new ApiResponse<>(
                HttpStatus.OK.value(),
                "Product retrieved successfully",
                product
        );

        return ResponseEntity.ok(response);
    }

    // UPDATE
    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<Product>> update(
            @PathVariable Integer id,
            @RequestParam String name,
            @RequestParam String description,
            @RequestParam Double price,
            @RequestParam Integer qty,
            @RequestParam(required = false) MultipartFile image
    ) throws Exception {

        Product updated = new Product();
        updated.setName(name);
        updated.setDescription(description);
        updated.setPrice(price);
        updated.setQty(qty);

        Product result = productService.updateProduct(id, updated, image);

        if(result == null){
            ApiResponse<Product> response = new ApiResponse<>(404, "Product not found", null);
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(response);
        }

        ApiResponse<Product> response = new ApiResponse<>(200, "Product updated successfully", result);
        return ResponseEntity.ok(response);
    }

    // DELETE
    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> delete(@PathVariable Integer id){

        productService.deleteProduct(id);

        ApiResponse<Void> response = new ApiResponse<>(
                200,
                "Product deleted successfully",
                null
        );

        return ResponseEntity.ok(response);
    }
}