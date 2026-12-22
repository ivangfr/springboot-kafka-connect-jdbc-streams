package com.ivanfranchin.storeapi.product;

import com.ivanfranchin.storeapi.product.dto.AddProductRequest;
import com.ivanfranchin.storeapi.product.dto.UpdateProductRequest;
import com.ivanfranchin.storeapi.product.exception.ProductDeletionException;
import com.ivanfranchin.storeapi.product.exception.ProductNotFoundException;
import com.ivanfranchin.storeapi.product.model.Product;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@RequiredArgsConstructor
@Service
public class ProductService {

    private final ProductRepository productRepository;

    @Transactional(readOnly = true)
    public List<Product> getAllProducts() {
        return productRepository.findAll();
    }

    @Transactional
    public Product saveProduct(Product product) {
        return productRepository.save(product);
    }

    @Transactional
    public Product addProduct(AddProductRequest addProductRequest) {
        return productRepository.save(Product.from(addProductRequest));
    }

    @Transactional
    public Product updateProduct(Long id, UpdateProductRequest updateProductRequest) {
        Product product = validateAndGetProductById(id);
        Product.updateFrom(updateProductRequest, product);
        return productRepository.save(product);
    }

    @Transactional
    public void deleteProduct(Long id) {
        Product product = validateAndGetProductById(id);
        try {
            productRepository.delete(product);
        } catch (DataIntegrityViolationException e) {
            throw new ProductDeletionException(id);
        }
    }

    @Transactional(readOnly = true)
    public Product validateAndGetProductById(Long id) {
        return productRepository.findById(id).orElseThrow(() -> new ProductNotFoundException(id));
    }
}
