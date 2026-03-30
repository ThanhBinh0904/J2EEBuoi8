package com.example.Bai4.service;

import com.example.Bai4.model.Product;
import com.example.Bai4.repository.ProductRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ProductService {

    @Autowired
    private ProductRepository productRepository;

    public List<Product> getAllProducts(){
        return productRepository.findAll();
    }

    public Page<Product> searchProducts(String keyword, Integer categoryId, String sortDir, int page, int size) {
        Sort sort = Sort.by("price");
        sort = "desc".equalsIgnoreCase(sortDir) ? sort.descending() : sort.ascending();
        Pageable pageable = PageRequest.of(page, size, sort);

        boolean hasKeyword = keyword != null && !keyword.trim().isEmpty();
        boolean hasCategory = categoryId != null && categoryId > 0;

        if (hasKeyword && hasCategory) {
            return productRepository.findByNameContainingIgnoreCaseAndCategory_Id(keyword.trim(), categoryId, pageable);
        }
        if (hasKeyword) {
            return productRepository.findByNameContainingIgnoreCase(keyword.trim(), pageable);
        }
        if (hasCategory) {
            return productRepository.findByCategory_Id(categoryId, pageable);
        }
        return productRepository.findAll(pageable);
    }

    public void saveProduct(Product product){
        productRepository.save(product);
    }

    public Product getProductById(Integer id){
        return productRepository.findById(id).orElse(null);
    }

    public void deleteProduct(Integer id){
        productRepository.deleteById(id);
    }
}