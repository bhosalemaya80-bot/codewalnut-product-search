package com.example.catalog;
import org.junit.jupiter.api.Test;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import org.springframework.web.server.ResponseStatusException;
class ProductServiceTest {
    ProductRepository repo = mock(ProductRepository.class);
    ProductService service = new ProductService(repo);
    @Test void normalizesAndCalculatesPages() {
        when(repo.count("alpha","TOOLS")).thenReturn(3L);
        when(repo.search("alpha","TOOLS",0,2)).thenReturn(List.of(new Product("FIX-001","Alpha Drill","alpha drill","TOOLS",10000,true)));
        var result = service.search(" ALPHA ","TOOLS",0,2);
        assertEquals(3,result.total()); assertEquals(2,result.totalPages()); assertEquals("FIX-001",result.items().get(0).id());
    }
    @Test void rejectsInvalidInputs() {
        assertThrows(ResponseStatusException.class,()->service.search("","TO",0,20));
        assertThrows(ResponseStatusException.class,()->service.search("","",1001,20));
        assertThrows(ResponseStatusException.class,()->service.search("","",0,0));
        assertThrows(ResponseStatusException.class,()->service.search("x".repeat(81),"",0,20));
        verifyNoInteractions(repo);
    }
    @Test void emptyPageKeepsTotal() {
        when(repo.count("alpha","TOOLS")).thenReturn(3L);
        var result=service.search("alpha","TOOLS",2,2);
        assertTrue(result.items().isEmpty()); assertEquals(3,result.total());
    }
    @Test void regexIsLiteralAndActiveFilterPresent() {
        var filter=ProductRepository.filter("a+b","TOOLS").getQueryObject();
        assertEquals(true,filter.get("active")); assertEquals("TOOLS",filter.get("category"));
        var pattern=(java.util.regex.Pattern)filter.get("nameKey");
        assertTrue(pattern.matcher("a+b adapter").find()); assertFalse(pattern.matcher("ab adapter").find());
    }
}
