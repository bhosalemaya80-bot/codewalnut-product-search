package com.example.catalog;
import java.util.List;
public record SearchResponse(List<Item> items, int page, int size, long total, long totalPages) {
    public record Item(String id, String name, String category, int priceCents) {}
}
