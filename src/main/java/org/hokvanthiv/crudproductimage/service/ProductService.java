package org.hokvanthiv.crudproductimage.service;

import org.hokvanthiv.crudproductimage.model.Product;
import org.hokvanthiv.crudproductimage.repository.ProductRpository;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.util.List;
import java.util.UUID;

@Service
public class ProductService {
    private final ProductRpository repository;

    public ProductService(ProductRpository repository){
        this.repository = repository;
    }

    // GET ALL PRODUCTS
    public List<Product> getProduct(){
        return repository.findAll();
    }

    // GET BY ID
    public Product getProductById(Integer id){
        return repository.findById(id).orElse(null);
    }

    // SAVE PRODUCT WITH IMAGE
    public Product saveProduct(String name,
                               String description,
                               Double price,
                               Integer qty,
                               MultipartFile image
    ) throws Exception{
        String uploadDir = System.getProperty("user.dir") + "/uploads/";

        File dir = new File(uploadDir);
        if(!dir.exists()){
            dir.mkdirs();
        }

        String fileName = UUID.randomUUID() + "_" + image.getOriginalFilename();
        image.transferTo(new File(uploadDir + fileName));

        Product product = new Product();
        product.setName(name);
        product.setDescription(description);
        product.setPrice(price);
        product.setQty(qty);
        product.setImageUrl("http://localhost:8080/uploads/" + fileName);

        return repository.save(product);
    }

    // UPDATE PRODUCT + HANDLE IMAGE
    public Product updateProduct(Integer id, Product updatedProduct, MultipartFile newImage) throws Exception {
        Product existingProduct = repository.findById(id).orElse(null);

        if(existingProduct == null){
            return null;
        }

        // DELETE OLD IMAGE IF NEW IMAGE IS PROVIDED
        if(newImage != null && !newImage.isEmpty()){
            String oldImageUrl = existingProduct.getImageUrl(); // http://localhost:8080/uploads/xxxx.png
            if(oldImageUrl != null && !oldImageUrl.isEmpty()){
                String oldFileName = oldImageUrl.substring(oldImageUrl.lastIndexOf("/") + 1);
                File oldFile = new File(System.getProperty("user.dir") + "/uploads/" + oldFileName);
                if(oldFile.exists()){
                    oldFile.delete(); // delete old image file
                }
            }

            // SAVE NEW IMAGE
            String uploadDir = System.getProperty("user.dir") + "/uploads/";
            String fileName = UUID.randomUUID() + "_" + newImage.getOriginalFilename();
            newImage.transferTo(new File(uploadDir + fileName));
            existingProduct.setImageUrl("http://localhost:8080/uploads/" + fileName);
        }

        // UPDATE OTHER FIELDS
        existingProduct.setName(updatedProduct.getName());
        existingProduct.setDescription(updatedProduct.getDescription());
        existingProduct.setPrice(updatedProduct.getPrice());
        existingProduct.setQty(updatedProduct.getQty());

        return repository.save(existingProduct);
    }

    // DELETE PRODUCT + IMAGE
    public void deleteProduct(Integer id){
        Product product = repository.findById(id).orElse(null);
        if(product != null){
            // Delete image file
            String imageUrl = product.getImageUrl();
            if(imageUrl != null && !imageUrl.isEmpty()){
                String fileName = imageUrl.substring(imageUrl.lastIndexOf("/") + 1);
                File file = new File(System.getProperty("user.dir") + "/uploads/" + fileName);
                if(file.exists()){
                    file.delete();
                }
            }
            // Delete product from DB
            repository.deleteById(id);
        }
    }
}