package com.example.catalog;
import java.util.Locale;
import java.util.Set;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.http.HttpStatus;
@Service
public class ProductService {
    private final ProductRepository repository;
    public ProductService(ProductRepository repository) { this.repository = repository; }
    public SearchResponse search(String q, String category, int page, int size) {
        String trimmed = q.trim();
        String prefix = trimmed.toLowerCase(Locale.ROOT);
        String cat = category.trim();
        if (trimmed.length() > 80 || (!cat.isEmpty() && !Set.of("TOOLS", "OFFICE", "ELECTRONICS").contains(cat)) || page < 0 || page > 1000 || size < 1 || size > 100)
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid search parameters");
        long total = repository.count(prefix, cat);
        var items = repository.search(prefix, cat, page, size).stream().map(p -> new SearchResponse.Item(p.id(), p.name(), p.category(), p.priceCents())).toList();
        return new SearchResponse(items, page, size, total, total / size + (total % size == 0 ? 0 : 1));
    }
}
