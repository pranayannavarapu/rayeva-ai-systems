package com.rayeva.ai.controller;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.rayeva.ai.service.AIService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/proposal")
@CrossOrigin
public class ProposalController {

    @Autowired
    private AIService aiService;

    @Autowired
    private ObjectMapper objectMapper;

    /**
     * POST /api/proposal
     * Body: { "company": "...", "requirements": "...", "budget": "..." }
     *
     * Returns a structured B2B proposal JSON with product_mix, cost_breakdown,
     * and impact_summary.
     */
    @PostMapping
    public ResponseEntity<?> generateProposal(@RequestBody Map<String, String> requestBody) {
        try {
            String company      = requestBody.getOrDefault("company", "");
            String requirements = requestBody.getOrDefault("requirements", "");
            String budget       = requestBody.getOrDefault("budget", "");

            String prompt = """
                    You are a B2B sustainable procurement specialist.

                    Generate a product sourcing proposal for the following client.
                    Respond ONLY with a valid JSON object (no markdown, no explanation):
                    {
                      "company": "<company name>",
                      "product_mix": [
                        { "product": "<name>", "quantity": "<qty>", "unit_price": "<price>", "reason": "<why>" }
                      ],
                      "cost_breakdown": {
                        "subtotal": "<amount>",
                        "logistics": "<amount>",
                        "taxes": "<amount>",
                        "total": "<amount>"
                      },
                      "impact_summary": {
                        "carbon_saved": "<value>",
                        "plastic_reduced": "<value>",
                        "sustainability_score": "<score>/10"
                      }
                    }

                    Client company: %s
                    Requirements: %s
                    Budget: %s
                    """.formatted(company, requirements, budget);

            String content = aiService.generateAndExtract(prompt);

            // Strip markdown code fences if present
            String cleanJson = content
                    .replaceAll("(?s)```json\\s*", "")
                    .replaceAll("(?s)```\\s*", "")
                    .trim();

            JsonNode proposalNode = objectMapper.readTree(cleanJson);
            return ResponseEntity.ok(proposalNode);

        } catch (Exception e) {
            return ResponseEntity
                    .internalServerError()
                    .body("Error generating proposal: " + e.getMessage());
        }
    }
}
