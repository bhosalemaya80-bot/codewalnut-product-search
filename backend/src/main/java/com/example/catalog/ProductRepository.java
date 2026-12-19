package com.example.catalog;
import java.util.List;
import java.util.regex.Pattern;
import org.springframework.data.domain.Sort;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.*;
import org.springframework.stereotype.Repository;
@Repository
public class ProductRepository {
    private final MongoTemplate mongo;
    public ProductRepository(MongoTemplate mongo) { this.mongo = mongo; }
    static Query filter(String prefix, String category) {
        Query query = Query.query(Criteria.where("active").is(true));
        if (!prefix.isEmpty()) query.addCriteria(Criteria.where("nameKey").regex(Pattern.compile("^" + Pattern.quote(prefix))));
        if (!category.isEmpty()) query.addCriteria(Criteria.where("category").is(category));
        return query;
    }
    public long count(String prefix, String category) { return mongo.count(filter(prefix, category), Product.class); }
    public List<Product> search(String prefix, String category, int page, int size) {
        return mongo.find(filter(prefix, category).with(Sort.by("nameKey", "_id")).skip((long) page * size).limit(size), Product.class);
    }
}
