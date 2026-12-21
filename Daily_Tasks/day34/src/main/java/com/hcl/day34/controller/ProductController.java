package com.hcl.day34.controller;

import com.fasterxml.jackson.databind.node.ObjectNode;
import com.hcl.day34.dto.*;
import com.hcl.day34.service.ProductService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.web.PagedModel;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/api/products")
@RequiredArgsConstructor
public class ProductController {
    private final ProductService service;

    @GetMapping
    public ResponseEntity<List<ProductResponse>> all(@RequestParam(defaultValue = "0") int page,
                                                      @RequestParam(defaultValue = "20") int size) {
        var result = service.list(null, page, size);
        return ResponseEntity.ok().header("X-Total-Count", String.valueOf(result.getTotalElements()))
                .body(result.getContent());
    }

    @GetMapping("/page")
    public ResponseEntity<PagedModel<ProductResponse>> page(@RequestParam(defaultValue = "0") int page,
                                                            @RequestParam(defaultValue = "20") int size) {
        return ResponseEntity.ok(new PagedModel<>(service.list(null, page, size)));
    }

    @GetMapping("/search")
    public ResponseEntity<PagedModel<ProductResponse>> search(@RequestParam String q,
            @RequestParam(defaultValue = "0") int page, @RequestParam(defaultValue = "20") int size) {
        return ResponseEntity.ok(new PagedModel<>(service.list(q, page, size)));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ProductResponse> get(@PathVariable long id) {
        return ResponseEntity.ok(service.get(id));
    }

    @PostMapping
    public ResponseEntity<ProductResponse> create(@Valid @RequestBody ProductRequest input) {
        var result = service.create(input);
        return ResponseEntity.created(URI.create("/api/products/" + result.id())).body(result);
    }

    @PutMapping("/{id}")
    public ResponseEntity<ProductResponse> replace(@PathVariable long id, @Valid @RequestBody ProductRequest input) {
        return ResponseEntity.ok(service.replace(id, input));
    }

    @PatchMapping("/{id}")
    public ResponseEntity<ProductResponse> patch(@PathVariable long id, @RequestBody ObjectNode changes) {
        return ResponseEntity.ok(service.patch(id, changes));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable long id) {
        service.delete(id);
        return ResponseEntity.noContent().build();
    }
}
