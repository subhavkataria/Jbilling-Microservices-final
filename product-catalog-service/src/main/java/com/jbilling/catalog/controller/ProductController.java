package com.jbilling.catalog.controller;

import com.jbilling.catalog.dto.*;
import com.jbilling.catalog.entity.*;
import com.jbilling.catalog.service.ProductService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/v1/products")
@CrossOrigin(origins = "*")
@RequiredArgsConstructor
public class ProductController {
    
    private final ProductService productService;
    
    @GetMapping
    public ResponseEntity<List<ProductResponseDTO>> getAllProducts() {
        return ResponseEntity.ok(productService.getAllProducts());
    }
    
    @GetMapping("/{id}")
    public ResponseEntity<ProductResponseDTO> getProductById(@PathVariable Integer id) {
        return ResponseEntity.ok(productService.getProductById(id));
    }
    
    @PostMapping
    public ResponseEntity<Product> createProduct(@RequestBody ProductDTO dto) {
        return ResponseEntity.ok(productService.createProduct(dto));
    }
    
    @PutMapping("/{id}")
    public ResponseEntity<Product> updateProduct(@PathVariable Integer id, @RequestBody ProductDTO dto) {
        return ResponseEntity.ok(productService.updateProduct(id, dto));
    }
    
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteProduct(@PathVariable Integer id) {
        productService.deleteProduct(id);
        return ResponseEntity.noContent().build();
    }
    
    @PostMapping("/{id}/copy")
    public ResponseEntity<Product> copyProduct(@PathVariable Integer id) {
        return ResponseEntity.ok(productService.copyProduct(id));
    }
    
    @GetMapping("/entity/{entityId}")
    public ResponseEntity<List<Product>> getProductsByEntity(@PathVariable Integer entityId) {
        return ResponseEntity.ok(productService.getProductsByEntity(entityId));
    }
    
    @GetMapping("/global")
    public ResponseEntity<List<Product>> getGlobalProducts() {
        return ResponseEntity.ok(productService.getGlobalProducts());
    }
    
    @GetMapping("/type/{typeId}")
    public ResponseEntity<List<ProductResponseDTO>> getProductsByType(@PathVariable Integer typeId) {
        return ResponseEntity.ok(productService.getProductsByType(typeId));
    }
    
    @GetMapping("/search")
    public ResponseEntity<List<Product>> searchProducts(@RequestParam String query) {
        return ResponseEntity.ok(productService.searchProducts(query));
    }
    
    @PostMapping("/search")
    public ResponseEntity<List<ProductResponseDTO>> searchProductsWithFilters(@RequestBody ProductSearchDTO filters) {
        return ResponseEntity.ok(productService.searchProductsWithFilters(filters));
    }
    
    @GetMapping("/{id}/prices")
    public ResponseEntity<List<ItemPrice>> getProductPrices(@PathVariable Integer id) {
        return ResponseEntity.ok(productService.getProductPrices(id));
    }
    
    @GetMapping("/{id}/dependencies")
    public ResponseEntity<List<ItemDependency>> getProductDependencies(@PathVariable Integer id) {
        return ResponseEntity.ok(productService.getProductDependencies(id));
    }
    
    @GetMapping("/{id}/categories")
    public ResponseEntity<List<ItemType>> getProductCategories(@PathVariable Integer id) {
        return ResponseEntity.ok(productService.getProductCategories(id));
    }
    
    @GetMapping("/categories")
    public ResponseEntity<List<ItemType>> getAllCategories(@RequestParam Integer entityId) {
        return ResponseEntity.ok(productService.getAllCategories(entityId));
    }
    
    @GetMapping("/categories/root")
    public ResponseEntity<List<ItemType>> getRootCategories(@RequestParam Integer entityId) {
        return ResponseEntity.ok(productService.getRootCategories(entityId));
    }
    
    @PostMapping("/categories")
    public ResponseEntity<ItemType> createCategory(@RequestBody CategoryDTO dto) {
        return ResponseEntity.ok(productService.createCategory(dto));
    }
    
    @PutMapping("/categories/{id}")
    public ResponseEntity<ItemType> updateCategory(@PathVariable Integer id, @RequestBody CategoryDTO dto) {
        return ResponseEntity.ok(productService.updateCategory(id, dto));
    }
    
    @DeleteMapping("/categories/{id}")
    public ResponseEntity<Void> deleteCategory(@PathVariable Integer id) {
        productService.deleteCategory(id);
        return ResponseEntity.noContent().build();
    }
    
    @GetMapping("/categories/{id}/asset-statuses")
    public ResponseEntity<List<AssetStatus>> getCategoryAssetStatuses(@PathVariable Integer id) {
        return ResponseEntity.ok(productService.getCategoryAssetStatuses(id));
    }
    
    @PostMapping("/categories/asset-statuses")
    public ResponseEntity<AssetStatus> createAssetStatus(@RequestBody AssetStatusDTO dto) {
        return ResponseEntity.ok(productService.createAssetStatus(dto));
    }
    
    @GetMapping("/meta-fields")
    public ResponseEntity<List<MetaFieldValue>> getMetaFields(@RequestParam Integer entityId) {
        return ResponseEntity.ok(productService.getMetaFieldsByEntity(entityId));
    }
}
