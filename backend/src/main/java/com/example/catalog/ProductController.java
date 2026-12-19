package com.example.catalog;
import org.springframework.web.bind.annotation.*;
@RestController
@RequestMapping("/api/products")
public class ProductController {
    private final ProductService service;
    public ProductController(ProductService service) { this.service = service; }
    @GetMapping("/search")
    public SearchResponse search(@RequestParam(defaultValue="") String q, @RequestParam(defaultValue="") String category, @RequestParam(defaultValue="0") int page, @RequestParam(defaultValue="20") int size) {
        return service.search(q, category, page, size);
    }
}
