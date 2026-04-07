package com.rayeva.ai.controller;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.rayeva.ai.model.Product;
import com.rayeva.ai.repository.ProductRepository;
import com.rayeva.ai.service.AIService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/category")
@CrossOrigin
public class CategoryController {

    @Autowired
    private AIService aiService;

    @Autowired
    private ProductRepository repo;

    @Autowired
    private ObjectMapper objectMapper;

    /**
     * POST /api/category
     * Body: { "name": "...", "description": "..." }
     *
     * Asks OpenAI to classify the product and returns the enriched Product
     * (with category, subCategory, seoTags, sustainabilityFilters) saved to H2.
     */
    @PostMapping
    public ResponseEntity<?> generateCategory(@RequestBody Product product) {
        try {
            String prompt = """
                    You are a product classification assistant for a sustainable B2B marketplace.

                    Given the product below, respond ONLY with a valid JSON object (no markdown, no explanation):
                    {
                      "category": "<main category>",
                      "sub_category": "<sub-category>",
                      "seo_tags": ["tag1", "tag2", "tag3"],
                      "sustainability_filters": ["filter1", "filter2"]
                    }

                    Product name: %s
                    Product description: %s
                    """.formatted(product.getName(), product.getDescription());

            // Call OpenAI and extract the text content
            String content = aiService.generateAndExtract(prompt);

            // Strip potential markdown code fences (```json ... ```)
            String cleanJson = content
                    .replaceAll("(?s)```json\\s*", "")
                    .replaceAll("(?s)```\\s*", "")
                    .trim();

            // Parse the JSON returned by the model
            JsonNode node = objectMapper.readTree(cleanJson);

            product.setCategory(node.path("category").asText("Unknown"));
            product.setSubCategory(node.path("sub_category").asText("Unknown"));

            // seo_tags – join array elements into a comma-separated string
            JsonNode seoArray = node.path("seo_tags");
            if (seoArray.isArray()) {
                StringBuilder sb = new StringBuilder();
                seoArray.forEach(t -> {
                    if (sb.length() > 0) sb.append(", ");
                    sb.append(t.asText());
                });
                product.setSeoTags(sb.toString());
            } else {
                product.setSeoTags(seoArray.asText(""));
            }

            // sustainability_filters – same pattern
            JsonNode filtersArray = node.path("sustainability_filters");
            if (filtersArray.isArray()) {
                StringBuilder sb = new StringBuilder();
                filtersArray.forEach(f -> {
                    if (sb.length() > 0) sb.append(", ");
                    sb.append(f.asText());
                });
                product.setSustainabilityFilters(sb.toString());
            } else {
                product.setSustainabilityFilters(filtersArray.asText(""));
            }

            Product saved = repo.save(product);
            return ResponseEntity.ok(saved);

        } catch (Exception e) {
            return ResponseEntity
                    .internalServerError()
                    .body("Error generating category: " + e.getMessage());
        }
    }

    /** GET /api/category – list all saved products */
    @GetMapping
    public ResponseEntity<?> listAll() {
        return ResponseEntity.ok(repo.findAll());
    }
}
