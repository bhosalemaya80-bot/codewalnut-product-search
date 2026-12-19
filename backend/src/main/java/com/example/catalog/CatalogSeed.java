package com.example.catalog;
import java.util.*;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.index.Index;
import org.springframework.data.domain.Sort.Direction;
@Component
public class CatalogSeed implements CommandLineRunner {
    private final MongoTemplate mongo;
    public CatalogSeed(MongoTemplate mongo) { this.mongo = mongo; }
    public void run(String... args) {
        var indexes = mongo.indexOps(Product.class);
        indexes.ensureIndex(new Index().on("active", Direction.ASC).on("nameKey", Direction.ASC).on("_id", Direction.ASC));
        indexes.ensureIndex(new Index().on("active", Direction.ASC).on("category", Direction.ASC).on("nameKey", Direction.ASC).on("_id", Direction.ASC));
        if (mongo.count(new org.springframework.data.mongodb.core.query.Query(), Product.class) != 0) return;
        List<Product> batch = new ArrayList<>();
        String[] categories = {"TOOLS", "OFFICE", "ELECTRONICS"};
        for (int i=1; i<=50000; i++) {
            String name = String.format(Locale.ROOT,"Item %05d", i);
            batch.add(new Product("ITEM-"+i,name,name.toLowerCase(Locale.ROOT),categories[i%3],100+i,true));
            if (batch.size()==1000) { mongo.insert(batch, Product.class); batch.clear(); }
        }
        mongo.insert(List.of(f("001","Alpha Drill","TOOLS",10000,true),f("002","Alpha Drill","TOOLS",12000,true),f("003","Alpha Driver","TOOLS",8500,true),f("004","Alpha Hidden","TOOLS",9000,false),f("005","A+B Adapter","ELECTRONICS",2500,true),f("006","AB Adapter","ELECTRONICS",2000,true),f("007","Alpha Notebook","OFFICE",1500,true)),Product.class);
    }
    private Product f(String id,String name,String category,int price,boolean active) { return new Product("FIX-"+id,name,name.toLowerCase(Locale.ROOT),category,price,active); }
}
