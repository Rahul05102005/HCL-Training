package com.hcl.day34.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;
import com.hcl.day34.dto.*;
import com.hcl.day34.entity.Product;
import com.hcl.day34.exception.ResourceNotFoundException;
import com.hcl.day34.repository.ProductRepository;
import jakarta.validation.ConstraintViolationException;
import jakarta.validation.Validator;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.data.domain.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class ProductService {
    private final ProductRepository products;
    private final ObjectMapper mapper;
    private final Validator validator;

    private Product require(long id) {
        return products.findById(id).orElseThrow(() -> new ResourceNotFoundException(id));
    }

    public ProductResponse get(long id) {
        return ProductResponse.from(require(id));
    }

    public Page<ProductResponse> list(String query, int page, int size) {
        if (page < 0 || size < 1 || size > 100 || (long) page * size > Integer.MAX_VALUE) {
            throw new IllegalArgumentException("Use a valid page starting at 0 and a size of 1 to 100");
        }
        Pageable request = PageRequest.of(page, size, Sort.by("id"));
        if (query == null) return products.findAll(request).map(ProductResponse::from);
        String term = query.strip();
        if (term.isEmpty()) throw new IllegalArgumentException("Enter a search term");
        return products.findByNameContainingIgnoreCaseOrCategoryContainingIgnoreCase(term, term, request)
                .map(ProductResponse::from);
    }

    private ProductResponse save(Product product, ProductRequest input) {
        String name = input.name().strip();
        boolean duplicate = product.getId() == null ? products.existsByNameIgnoreCase(name)
                : products.existsByNameIgnoreCaseAndIdNot(name, product.getId());
        if (duplicate) throw new DuplicateKeyException("Product name already exists");
        product.apply(input);
        return ProductResponse.from(products.saveAndFlush(product));
    }

    @Transactional
    public ProductResponse create(ProductRequest input) {
        return save(new Product(), input);
    }

    @Transactional
    public ProductResponse replace(long id, ProductRequest input) {
        return save(require(id), input);
    }

    @Transactional
    public ProductResponse patch(long id, ObjectNode changes) {
        Product product = require(id);
        if (changes.isEmpty()) throw new IllegalArgumentException("Supply at least one product field");
        var current = new ProductRequest(product.getName(), product.getDescription(),
                product.getCategory(), product.getPrice(), product.getQuantity());
        ObjectNode merged = mapper.valueToTree(current);
        merged.setAll(changes);
        ProductRequest input;
        try {
            input = mapper.convertValue(merged, ProductRequest.class);
        } catch (IllegalArgumentException ex) {
            throw new IllegalArgumentException("Unknown product field or invalid type");
        }
        var errors = validator.validate(input);
        if (!errors.isEmpty()) throw new ConstraintViolationException(errors);
        return save(product, input);
    }

    @Transactional
    public void delete(long id) {
        products.delete(require(id));
    }
}
