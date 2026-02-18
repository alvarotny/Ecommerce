package com.ecommerce.platform.product.application;

import com.ecommerce.platform.category.domain.port.outbound.CategoryRepository;
import com.ecommerce.platform.product.domain.model.Product;
import com.ecommerce.platform.product.domain.port.outbound.ProductRepository;
import com.ecommerce.platform.shared.domain.exception.BusinessRuleViolationException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestTemplate;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.UUID;

@Service
@Transactional
public class MercadoLibreIntegrationService {

    private static final Logger log = LoggerFactory.getLogger(MercadoLibreIntegrationService.class);

    private static final String ML_ITEMS_URL = "https://api.mercadolibre.com/items/{id}";
    private static final String ML_DESC_URL  = "https://api.mercadolibre.com/items/{id}/description";

    private final ProductRepository productRepository;
    private final CategoryRepository categoryRepository;
    private final RestTemplate restTemplate;
    private final ObjectMapper objectMapper;
    private final String mlAccessToken;

    public MercadoLibreIntegrationService(ProductRepository productRepository,
                                          CategoryRepository categoryRepository,
                                          ObjectMapper objectMapper,
                                          @Value("${app.mercadolibre.access-token:}") String mlAccessToken) {
        this.productRepository = productRepository;
        this.categoryRepository = categoryRepository;
        this.restTemplate = new RestTemplate();
        this.objectMapper = objectMapper;
        this.mlAccessToken = mlAccessToken;
    }

    public Product importProduct(String mlId, UUID categoryId) {
        categoryRepository.findById(categoryId)
                .orElseThrow(() -> new BusinessRuleViolationException("Category not found: " + categoryId));

        Map<String, Object> item = fetchItem(mlId);

        String title = (String) item.get("title");
        if (title == null || title.isBlank()) {
            throw new BusinessRuleViolationException("MercadoLibre item has no title: " + mlId);
        }

        String currencyId = (String) item.get("currency_id");
        if (currencyId != null && !currencyId.equals("PEN")) {
            log.warn("ML item {} has currency_id={}, expected PEN – importing anyway", mlId, currencyId);
        }

        double rawPrice  = ((Number) item.getOrDefault("price", 0.0)).doubleValue();
        int    stock     = ((Number) item.getOrDefault("available_quantity", 0)).intValue();
        String thumbnail = selectThumbnail(item);
        String imagesJson = extractImages(item);
        String brand      = extractAttribute(item, "BRAND");
        String description = fetchDescription(mlId, title);
        String slug        = generateUniqueSlug(title);

        Product product = Product.createEnriched(
                categoryId, title, slug, description,
                BigDecimal.valueOf(rawPrice), stock, thumbnail,
                brand, imagesJson
        );

        log.info("Importing ML item {} as slug '{}' (price={}, stock={})", mlId, slug, rawPrice, stock);
        return productRepository.save(product);
    }

    // ── ML API calls ──────────────────────────────────────────────────────────

    // Los endpoints públicos de items de ML no requieren autenticación.
    // Enviar un token TEST contra ítems de producción causa 403 (PolicyAgent).
    private static final HttpEntity<Void> PUBLIC_REQUEST = new HttpEntity<>(new HttpHeaders());

    @SuppressWarnings("unchecked")
    private Map<String, Object> fetchItem(String mlId) {
        try {
            ResponseEntity<Map> response = restTemplate.exchange(
                    ML_ITEMS_URL, HttpMethod.GET, PUBLIC_REQUEST, Map.class, mlId);
            Map<String, Object> result = response.getBody();
            if (result == null) {
                throw new BusinessRuleViolationException("Empty response from MercadoLibre for id: " + mlId);
            }
            return result;
        } catch (HttpClientErrorException e) {
            if (e.getStatusCode() == HttpStatus.NOT_FOUND) {
                throw new BusinessRuleViolationException("MercadoLibre item not found: " + mlId);
            }
            throw new BusinessRuleViolationException("MercadoLibre API error: " + e.getMessage());
        }
    }

    @SuppressWarnings("unchecked")
    private String fetchDescription(String mlId, String titleFallback) {
        try {
            ResponseEntity<Map> response = restTemplate.exchange(
                    ML_DESC_URL, HttpMethod.GET, PUBLIC_REQUEST, Map.class, mlId);
            Map<String, Object> desc = response.getBody();
            if (desc != null) {
                String text = (String) desc.get("plain_text");
                if (text != null && !text.isBlank()) return text.trim();
            }
        } catch (Exception e) {
            log.debug("Could not fetch description for ML item {}: {}", mlId, e.getMessage());
        }
        return "Imported from MercadoLibre – " + titleFallback;
    }

    // ── Field extraction helpers ──────────────────────────────────────────────

    private String selectThumbnail(Map<String, Object> item) {
        String secure = (String) item.get("secure_thumbnail");
        if (secure != null && !secure.isBlank()) return secure;
        return (String) item.get("thumbnail");
    }

    @SuppressWarnings("unchecked")
    private String extractImages(Map<String, Object> item) {
        List<Map<String, Object>> pictures = (List<Map<String, Object>>) item.get("pictures");
        if (pictures == null || pictures.isEmpty()) return null;

        List<String> urls = pictures.stream()
                .map(pic -> {
                    String secureUrl = (String) pic.get("secure_url");
                    return secureUrl != null ? secureUrl : (String) pic.get("url");
                })
                .filter(Objects::nonNull)
                .filter(url -> !url.isBlank())
                .toList();

        if (urls.isEmpty()) return null;
        try {
            return objectMapper.writeValueAsString(urls);
        } catch (Exception e) {
            log.warn("Failed to serialize image URLs", e);
            return null;
        }
    }

    @SuppressWarnings("unchecked")
    private String extractAttribute(Map<String, Object> item, String attributeId) {
        List<Map<String, Object>> attrs = (List<Map<String, Object>>) item.get("attributes");
        if (attrs == null) return null;
        return attrs.stream()
                .filter(a -> attributeId.equals(a.get("id")))
                .map(a -> (String) a.get("value_name"))
                .filter(v -> v != null && !v.isBlank())
                .findFirst()
                .orElse(null);
    }

    // ── Slug generation ───────────────────────────────────────────────────────

    private String generateUniqueSlug(String name) {
        String base = name.toLowerCase()
                .replaceAll("[^a-z0-9\\s-]", "")
                .replaceAll("\\s+", "-")
                .replaceAll("-+", "-")
                .replaceAll("^-|-$", "");

        String slug = base;
        if (productRepository.existsBySlug(slug)) {
            slug = base + "-" + UUID.randomUUID().toString().substring(0, 6);
        }
        return slug;
    }
}
