package com.jbilling.catalog.service;

import com.jbilling.catalog.dto.*;
import com.jbilling.catalog.entity.*;
import com.jbilling.catalog.repository.*;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class ProductService {
    
    private final ProductRepository productRepository;
    private final ItemPriceRepository itemPriceRepository;
    private final ItemTypeRepository itemTypeRepository;
    private final ItemDependencyRepository itemDependencyRepository;
    private final AssetStatusRepository assetStatusRepository;
    
    @PersistenceContext
    private EntityManager entityManager;
    
    @Transactional(readOnly = true)
    public List<ProductResponseDTO> getAllProducts() {
        List<ProductResponseDTO> productList =  productRepository.findAllActive().stream()
            .map(this::toResponseDTO)
            .collect(Collectors.toList());
            log.info("Retrieved {} products", productList.size());
            System.out.println("Retrieved " + productList.size() + " products");
        return productList;
    }
    
    @Transactional(readOnly = true)
    public ProductResponseDTO getProductById(Integer id) {
        Product product = productRepository.findActiveById(id)
            .orElseThrow(() -> new RuntimeException("Product not found"));
        return toResponseDTO(product);
    }
    
    @Transactional
    public Product createProduct(ProductDTO dto) {
        Product product = new Product();
        mapDtoToEntity(dto, product);
        product.setDeleted(0);
        product = productRepository.save(product);
        
        if (dto.getCategoryIds() != null) {
            updateProductCategories(product, dto.getCategoryIds());
        }
        if (dto.getExcludedCategoryIds() != null) {
            updateExcludedCategories(product, dto.getExcludedCategoryIds());
        }
        if (dto.getDependencies() != null) {
            updateDependencies(product.getId(), dto.getDependencies());
        }
        
        return productRepository.save(product);
    }
    
    @Transactional
    public Product updateProduct(Integer id, ProductDTO dto) {
        Product product = productRepository.findActiveById(id)
            .orElseThrow(() -> new RuntimeException("Product not found"));
        mapDtoToEntity(dto, product);
        
        if (dto.getCategoryIds() != null) {
            updateProductCategories(product, dto.getCategoryIds());
        }
        if (dto.getExcludedCategoryIds() != null) {
            updateExcludedCategories(product, dto.getExcludedCategoryIds());
        }
        if (dto.getDependencies() != null) {
            itemDependencyRepository.deleteByItemId(id);
            updateDependencies(id, dto.getDependencies());
        }
        
        return productRepository.save(product);
    }
    
    @Transactional
    public void deleteProduct(Integer id) {
        Product product = productRepository.findActiveById(id)
            .orElseThrow(() -> new RuntimeException("Product not found"));
        product.setDeleted(1);
        productRepository.save(product);
    }
    
    @Transactional
    public Product copyProduct(Integer id) {
        Product original = productRepository.findActiveById(id)
            .orElseThrow(() -> new RuntimeException("Product not found"));
        Product copy = new Product();
        
        // Copy basic fields
        copy.setInternalNumber(original.getInternalNumber() + "_COPY");
        copy.setEntityId(original.getEntityId());
        copy.setHasDecimals(original.getHasDecimals());
        copy.setPercentage(original.getPercentage());
        copy.setPriceManual(original.getPriceManual());
        copy.setGlCode(original.getGlCode());
        copy.setStandardAvailability(original.getStandardAvailability());
        copy.setAssetManagementEnabled(original.getAssetManagementEnabled());
        copy.setGlobal(original.getGlobal());
        copy.setStandardPartnerPercentage(original.getStandardPartnerPercentage());
        copy.setMasterPartnerPercentage(original.getMasterPartnerPercentage());
        copy.setActiveSince(original.getActiveSince());
        copy.setActiveUntil(original.getActiveUntil());
        copy.setReservationDuration(original.getReservationDuration());
        copy.setDeleted(0);
        
        copy = productRepository.save(copy);
        
        // Copy categories
        copy.setItemTypes(new HashSet<>(original.getItemTypes()));
        copy.setExcludedTypes(new HashSet<>(original.getExcludedTypes()));
        copy = productRepository.save(copy);
        
        // Copy prices
        List<ItemPrice> originalPrices = itemPriceRepository.findByItemId(id);
        for (ItemPrice originalPrice : originalPrices) {
            ItemPrice newPrice = new ItemPrice();
            newPrice.setItemId(copy.getId());
            newPrice.setCurrencyId(originalPrice.getCurrencyId());
            newPrice.setPrice(originalPrice.getPrice());
            //newPrice.setPrecedence(originalPrice.getPrecedence());
            itemPriceRepository.save(newPrice);
        }
        
        // Copy dependencies
        List<ItemDependency> originalDeps = itemDependencyRepository.findByItemId(id);
        for (ItemDependency originalDep : originalDeps) {
            ItemDependency newDep = new ItemDependency();
            newDep.setItemId(copy.getId());
            newDep.setDependentItemId(originalDep.getDependentItemId());
            newDep.setDependentItemTypeId(originalDep.getDependentItemTypeId());
            newDep.setMinimum(originalDep.getMinimum());
            newDep.setMaximum(originalDep.getMaximum());
            newDep.setDtype(originalDep.getDtype());
            itemDependencyRepository.save(newDep);
        }
        
        return copy;
    }
    
    @Transactional(readOnly = true)
    public List<Product> getProductsByEntity(Integer entityId) {
        return productRepository.findByEntityId(entityId);
    }
    
    @Transactional(readOnly = true)
    public List<Product> getGlobalProducts() {
        return productRepository.findGlobalProducts();
    }
    
    @Transactional(readOnly = true)
    public List<ProductResponseDTO> getProductsByType(Integer typeId) {
        return productRepository.findByTypeId(typeId).stream()
            .map(this::toResponseDTO)
            .collect(Collectors.toList());
    }
    
    @Transactional(readOnly = true)
    public List<Product> searchProducts(String search) {
        return productRepository.searchProducts(search);
    }
    
    @Transactional(readOnly = true)
    public List<ProductResponseDTO> searchProductsWithFilters(ProductSearchDTO filters) {
        return productRepository.findAllActive().stream()
            .filter(product -> matchesFilters(product, filters))
            .map(this::toResponseDTO)
            .collect(Collectors.toList());
    }
    
    private boolean matchesFilters(Product product, ProductSearchDTO filters) {
        if (filters.getDescription() != null && !filters.getDescription().isEmpty()) {
            String desc = product.getDescription() != null ? product.getDescription().toLowerCase() : "";
            if (!desc.contains(filters.getDescription().toLowerCase())) {
                return false;
            }
        }
        if (filters.getInternalNumber() != null && !filters.getInternalNumber().isEmpty()) {
            String num = product.getInternalNumber() != null ? product.getInternalNumber().toLowerCase() : "";
            if (!num.contains(filters.getInternalNumber().toLowerCase())) {
                return false;
            }
        }
        if (filters.getGlCode() != null && !filters.getGlCode().isEmpty()) {
            String code = product.getGlCode() != null ? product.getGlCode().toLowerCase() : "";
            if (!code.contains(filters.getGlCode().toLowerCase())) {
                return false;
            }
        }
        if (filters.getHasDecimals() != null) {
            if (!filters.getHasDecimals().equals(product.getHasDecimals())) {
                return false;
            }
        }
        return true;
    }
    
    @Transactional(readOnly = true)
    public List<ItemPrice> getProductPrices(Integer productId) {
        return itemPriceRepository.findByItemId(productId);
    }
    
    @Transactional(readOnly = true)
    public List<ItemDependency> getProductDependencies(Integer productId) {
        return itemDependencyRepository.findByItemId(productId);
    }
    
    @Transactional(readOnly = true)
    public List<ItemType> getProductCategories(Integer productId) {
        try {
            String sql = "SELECT it.id, it.entity_id, it.description, it.order_line_type_id, " +
                        "it.internal, it.global, it.allow_asset_management, it.asset_identifier_label, " +
                        "it.one_per_order, it.one_per_customer, it.parent_id " +
                        "FROM item_type it " +
                        "INNER JOIN item_type_map itm ON it.id = itm.type_id " +
                        "WHERE itm.item_id = :productId";
            
            @SuppressWarnings("unchecked")
            List<Object[]> results = entityManager.createNativeQuery(sql)
                .setParameter("productId", productId)
                .getResultList();
            
            List<ItemType> categories = new ArrayList<>();
            for (Object[] row : results) {
                ItemType category = new ItemType();
                category.setId((Integer) row[0]);
                category.setEntityId((Integer) row[1]);
                category.setDescription((String) row[2]);
                category.setOrderLineTypeId((Integer) row[3]);
                category.setInternal(row[4] != null ? ((Boolean) row[4]) : false);
                category.setGlobal(row[5] != null ? ((Boolean) row[5]) : false);
                category.setAllowAssetManagement(row[6] != null ? ((Number) row[6]).intValue() : 0);
                category.setAssetIdentifierLabel((String) row[7]);
                category.setOnePerOrder(row[8] != null ? ((Boolean) row[8]) : false);
                category.setOnePerCustomer(row[9] != null ? ((Boolean) row[9]) : false);
                category.setParentId((Integer) row[10]);
                categories.add(category);
            }
            
            log.info("Found {} categories for product {}", categories.size(), productId);
            return categories;
        } catch (Exception e) {
            log.error("Error fetching categories for product {}", productId, e);
            return new ArrayList<>();
        }
    }
    
    @Transactional(readOnly = true)
    public List<ItemType> getAllCategories(Integer entityId) {
        return itemTypeRepository.findByEntityIdOrGlobal(entityId);
    }
    
    @Transactional(readOnly = true)
    public List<ItemType> getRootCategories(Integer entityId) {
        return itemTypeRepository.findRootCategories(entityId);
    }
    
    @Transactional
    public ItemType createCategory(CategoryDTO dto) {
        ItemType category = new ItemType();
        mapCategoryDtoToEntity(dto, category);
        return itemTypeRepository.save(category);
    }
    
    @Transactional
    public ItemType updateCategory(Integer id, CategoryDTO dto) {
        ItemType category = itemTypeRepository.findById(id)
            .orElseThrow(() -> new RuntimeException("Category not found"));
        mapCategoryDtoToEntity(dto, category);
        return itemTypeRepository.save(category);
    }
    
    @Transactional
    public void deleteCategory(Integer id) {
        itemTypeRepository.deleteById(id);
    }
    
    @Transactional(readOnly = true)
    public List<AssetStatus> getCategoryAssetStatuses(Integer categoryId) {
        return assetStatusRepository.findActiveByItemTypeId(categoryId);
    }
    
    @Transactional
    public AssetStatus createAssetStatus(AssetStatusDTO dto) {
        AssetStatus status = new AssetStatus();
        status.setItemTypeId(dto.getItemTypeId());
        status.setIsDefault(dto.getIsDefault());
        status.setIsAvailable(dto.getIsAvailable());
        status.setIsOrderSaved(dto.getIsOrderSaved());
        status.setDeleted(0);
        return assetStatusRepository.save(status);
    }
    
    @Transactional(readOnly = true)
    public List<MetaFieldValue> getMetaFieldsByEntity(Integer entityId) {
        return List.of();
    }
    
    private void updateProductCategories(Product product, Integer[] categoryIds) {
        Set<ItemType> categories = Arrays.stream(categoryIds)
            .map(id -> itemTypeRepository.findById(id).orElse(null))
            .filter(Objects::nonNull)
            .collect(Collectors.toSet());
        product.setItemTypes(categories);
    }
    
    private void updateExcludedCategories(Product product, Integer[] categoryIds) {
        Set<ItemType> categories = Arrays.stream(categoryIds)
            .map(id -> itemTypeRepository.findById(id).orElse(null))
            .filter(Objects::nonNull)
            .collect(Collectors.toSet());
        product.setExcludedTypes(categories);
    }
    
    private void updateDependencies(Integer productId, List<DependencyDTO> dependencies) {
        for (DependencyDTO dto : dependencies) {
            ItemDependency dep = new ItemDependency();
            dep.setItemId(productId);
            dep.setDependentItemId(dto.getDependentItemId());
            dep.setDependentItemTypeId(dto.getDependentItemTypeId());
            dep.setMinimum(dto.getMinimum());
            dep.setMaximum(dto.getMaximum());
            dep.setDtype(dto.getDtype());
            itemDependencyRepository.save(dep);
        }
    }
    
    private void mapDtoToEntity(ProductDTO dto, Product product) {
        product.setInternalNumber(dto.getInternalNumber());
        product.setEntityId(dto.getEntityId());
        product.setHasDecimals(dto.getHasDecimals());
        product.setPercentage(dto.getPercentage());
        product.setPriceManual(dto.getPriceManual());
        product.setGlCode(dto.getGlCode());
        product.setStandardAvailability(dto.getStandardAvailability());
        product.setAssetManagementEnabled(dto.getAssetManagementEnabled());
        product.setGlobal(dto.getGlobal());
        product.setStandardPartnerPercentage(dto.getStandardPartnerPercentage());
        product.setMasterPartnerPercentage(dto.getMasterPartnerPercentage());
        product.setActiveSince(dto.getActiveSince());
        product.setActiveUntil(dto.getActiveUntil());
        product.setReservationDuration(dto.getReservationDuration());
    }
    
    private ProductResponseDTO toResponseDTO(Product product) {
        ProductResponseDTO dto = new ProductResponseDTO();
        dto.setId(product.getId());
        dto.setInternalNumber(product.getInternalNumber());
        dto.setDescription(product.getDescription());
        dto.setEntityId(product.getEntityId());
        dto.setHasDecimals(product.getHasDecimals());
        dto.setPercentage(product.getPercentage());
        dto.setPriceManual(product.getPriceManual());
        dto.setGlCode(product.getGlCode());
        dto.setStandardAvailability(product.getStandardAvailability());
        dto.setAssetManagementEnabled(product.getAssetManagementEnabled());
        dto.setGlobal(product.getGlobal());
        dto.setStandardPartnerPercentage(product.getStandardPartnerPercentage());
        dto.setMasterPartnerPercentage(product.getMasterPartnerPercentage());
        dto.setActiveSince(product.getActiveSince());
        dto.setActiveUntil(product.getActiveUntil());
        dto.setReservationDuration(product.getReservationDuration());
        
        // Fetch company name from entity table
        if (product.getEntityId() != null) {
            dto.setCompanyName(getCompanyNameByEntityId(product.getEntityId()));
        }
        
        return dto;
    }
    
    private void mapCategoryDtoToEntity(CategoryDTO dto, ItemType category) {
        category.setEntityId(dto.getEntityId());
        category.setDescription(dto.getDescription());
        category.setOrderLineTypeId(dto.getOrderLineTypeId());
        category.setInternal(dto.getInternal());
        category.setGlobal(dto.getGlobal());
        category.setAllowAssetManagement(dto.getAllowAssetManagement());
        category.setAssetIdentifierLabel(dto.getAssetIdentifierLabel());
        category.setOnePerOrder(dto.getOnePerOrder());
        category.setOnePerCustomer(dto.getOnePerCustomer());
        category.setParentId(dto.getParentId());
    }
    
    private String getCompanyNameByEntityId(Integer entityId) {
        try {
            String sql = "SELECT description FROM entity WHERE id = :entityId";
            Object result = entityManager.createNativeQuery(sql)
                .setParameter("entityId", entityId)
                .getSingleResult();
            return result != null ? result.toString() : "Company";
        } catch (Exception e) {
            log.error("Error fetching company name for entityId: {}", entityId, e);
            return "Company";
        }
    }
}
