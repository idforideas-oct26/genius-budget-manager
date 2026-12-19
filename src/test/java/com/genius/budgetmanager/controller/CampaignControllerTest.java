package com.genius.budgetmanager.controller;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.annotation.DirtiesContext;
import com.genius.budgetmanager.model.Campaign;
import com.genius.budgetmanager.repository.CampaignRepository;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
class CampaignControllerTest {

        @Autowired
        private MockMvc mockMvc;

        @Autowired
        private CampaignRepository campaignRepository;

        @Test
        void getCampaigns_returnsAllCampaigns() throws Exception {
                mockMvc.perform(get("/api/campaigns"))
                                .andExpect(status().isOk())
                                .andExpect(jsonPath("$.length()").value(6));
        }

        @Test
        void getCampaignById_existingId_returnsCampaign() throws Exception {
                mockMvc.perform(get("/api/campaigns/3"))
                                .andExpect(status().isOk())
                                .andExpect(jsonPath("$.id").value(3))
                                .andExpect(jsonPath("$.name").value("Social Ads Q1 2026"))
                                .andExpect(jsonPath("$.client").value("SuenoSimple"))
                                .andExpect(jsonPath("$.status").value("active"));

        }

        @Test
        void getCampaignById_nonExistingId_returns404() throws Exception {
                mockMvc.perform(get("/api/campaigns/999"))
                                .andExpect(status().isNotFound())
                                .andExpect(jsonPath("$.error").exists());
        }

        @Test
        void getBudgetSummary_existingCampaign_returnsCorrectFields() throws Exception {
                mockMvc.perform(get("/api/campaigns/3/summary"))
                                .andExpect(status().isOk())
                                .andExpect(jsonPath("$.campaignId").value(3))
                                .andExpect(jsonPath("$.client").value("SuenoSimple"))
                                .andExpect(jsonPath("$.totalBudget").value(120000.0))
                                .andExpect(jsonPath("$.spent").value(67800.0))
                                .andExpect(jsonPath("$.remaining").value(52200.0))
                                .andExpect(jsonPath("$.percentageUsed").exists());
        }

        @Test
        @DirtiesContext
        void getBudgetSummary_campaignWithoutExpenses_returnsFullBudget() throws Exception {
                Campaign campaign = campaignRepository.saveCampaign(new Campaign(
                                null, "Prueba BM-06", "SuenoSimple", "display", "draft",
                                25000.0, 0.0, "ARS", null, null));

                mockMvc.perform(get("/api/campaigns/{id}/summary", campaign.getId()))
                                .andExpect(status().isOk())
                                .andExpect(jsonPath("$.spent").value(0.0))
                                .andExpect(jsonPath("$.remaining").value(25000.0));
        }

        @Test
        @DirtiesContext
        void getBudgetSummary_campaignWithFullySpentBudget_returnsZeroRemaining() throws Exception {
                Campaign campaign = campaignRepository.saveCampaign(new Campaign(
                                null, "Prueba BM-06 - consumo total", "SuenoSimple", "display", "active",
                                40000.0, 40000.0, "ARS", null, null));

                mockMvc.perform(get("/api/campaigns/{id}/summary", campaign.getId()))
                                .andExpect(status().isOk())
                                .andExpect(jsonPath("$.totalBudget").value(40000.0))
                                .andExpect(jsonPath("$.spent").value(40000.0))
                                .andExpect(jsonPath("$.remaining").value(0.0));
        }

        @Test
        void getBudgetSummary_nonExistingCampaign_returns404() throws Exception {
                mockMvc.perform(get("/api/campaigns/999/summary"))
                                .andExpect(status().isNotFound());
        }

        @Test
        void getExpenses_existingCampaign_returnsExpenseList() throws Exception {
                mockMvc.perform(get("/api/campaigns/3/expenses"))
                                .andExpect(status().isOk())
                                .andExpect(jsonPath("$.length()").value(3));
        }

        @Test
        void getExpenses_campaignWithNoExpenses_returnsEmptyList() throws Exception {
                mockMvc.perform(get("/api/campaigns/6/expenses"))
                                .andExpect(status().isOk())
                                .andExpect(jsonPath("$.length()").value(0));
        }

        @Test
        void getExpenses_nonExistingCampaign_returns404() throws Exception {
                mockMvc.perform(get("/api/campaigns/999/expenses"))
                                .andExpect(status().isNotFound());
        }

        @Test
        void addExpense_validExpense_returnsCreatedWithCorrectData() throws Exception {
                String body = """
                                {
                                  "description": "TikTok Ads Abril",
                                  "amount": 18000.0,
                                  "category": "ads_spend",
                                  "date": "2026-04-10"
                                }
                                """;

                mockMvc.perform(post("/api/campaigns/2/expenses")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(body))
                                .andExpect(status().isCreated())
                                .andExpect(jsonPath("$.campaignId").value(2))
                                .andExpect(jsonPath("$.description").value("TikTok Ads Abril"))
                                .andExpect(jsonPath("$.amount").value(18000.0))
                                .andExpect(jsonPath("$.id").exists());
        }

        @Test
        void addExpense_nonExistingCampaign_returns404() throws Exception {
                String body = """
                                {
                                  "description": "Gasto sin campana",
                                  "amount": 5000.0,
                                  "category": "tools",
                                  "date": "2026-04-10"
                                }
                                """;

                mockMvc.perform(post("/api/campaigns/999/expenses")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(body))
                                .andExpect(status().isNotFound());
        }

        @Test
        void updateBudget_validAmount_returnsUpdatedCampaign() throws Exception {
                mockMvc.perform(put("/api/campaigns/6/budget")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content("{\"budget\": 75000.0}"))
                                .andExpect(status().isOk())
                                .andExpect(jsonPath("$.id").value(6))
                                .andExpect(jsonPath("$.budget").value(75000.0));
        }

        @Test
        void updateBudget_nonExistingCampaign_returns404() throws Exception {
                mockMvc.perform(put("/api/campaigns/999/budget")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content("{\"budget\": 50000.0}"))
                                .andExpect(status().isNotFound());
        }

        @Test
        @DirtiesContext
        void createCampaign_emptyBody_returnsCreatedWithExistingDefaults() throws Exception {
                mockMvc.perform(post("/api/campaigns")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content("{}"))
                                .andExpect(status().isCreated())
                                .andExpect(jsonPath("$.id").exists())
                                .andExpect(jsonPath("$.name").value(org.hamcrest.Matchers.nullValue()))
                                .andExpect(jsonPath("$.client").value(org.hamcrest.Matchers.nullValue()))
                                .andExpect(jsonPath("$.type").value(org.hamcrest.Matchers.nullValue()))
                                .andExpect(jsonPath("$.budget").value(org.hamcrest.Matchers.nullValue()))
                                .andExpect(jsonPath("$.status").value("draft"))
                                .andExpect(jsonPath("$.spent").value(0.0))
                                .andExpect(jsonPath("$.currency").value("ARS"));
        }

        @Test
        @DirtiesContext
        void createCampaign_nullFields_returnsCreatedWithExistingDefaults() throws Exception {
                mockMvc.perform(post("/api/campaigns")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content("""
                                                {
                                                  "name": null,
                                                  "client": null,
                                                  "type": null,
                                                  "budget": null,
                                                  "currency": null,
                                                  "startDate": null,
                                                  "endDate": null
                                                }
                                                """))
                                .andExpect(status().isCreated())
                                .andExpect(jsonPath("$.name").value(org.hamcrest.Matchers.nullValue()))
                                .andExpect(jsonPath("$.client").value(org.hamcrest.Matchers.nullValue()))
                                .andExpect(jsonPath("$.type").value(org.hamcrest.Matchers.nullValue()))
                                .andExpect(jsonPath("$.budget").value(org.hamcrest.Matchers.nullValue()))
                                .andExpect(jsonPath("$.status").value("draft"))
                                .andExpect(jsonPath("$.spent").value(0.0))
                                .andExpect(jsonPath("$.currency").value("ARS"));
        }

        @Test
        @DirtiesContext
        void getCampaigns_filterByClient_handlesCampaignWithoutClient() throws Exception {
                mockMvc.perform(post("/api/campaigns")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content("{}"))
                                .andExpect(status().isCreated());

                mockMvc.perform(get("/api/campaigns").param("client", "SuenoSimple"))
                                .andExpect(status().isOk())
                                .andExpect(jsonPath("$.length()").value(4));
        }

        @Test
        @DirtiesContext
        void getBudgetSummary_campaignWithoutBudget_returnsNullDerivedValues() throws Exception {
                mockMvc.perform(post("/api/campaigns")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content("{}"))
                                .andExpect(status().isCreated());

                mockMvc.perform(get("/api/campaigns/7/summary"))
                                .andExpect(status().isOk())
                                .andExpect(jsonPath("$.totalBudget").value(org.hamcrest.Matchers.nullValue()))
                                .andExpect(jsonPath("$.spent").value(0.0))
                                .andExpect(jsonPath("$.remaining").value(org.hamcrest.Matchers.nullValue()))
                                .andExpect(jsonPath("$.percentageUsed").value(org.hamcrest.Matchers.nullValue()));
        }

        @Test
        @DirtiesContext
        void getGlobalBudgetSummary_activeCampaignWithoutBudget_returnsNullBudgetTotals() throws Exception {
                campaignRepository.saveCampaign(new Campaign(
                                null,
                                "Campaña sin presupuesto",
                                "SuenoSimple",
                                "display",
                                "active",
                                null,
                                0.0,
                                "ARS",
                                null,
                                null));

                mockMvc.perform(get("/api/campaigns/summary"))
                                .andExpect(status().isOk())
                                .andExpect(jsonPath("$.activeCampaigns").value(4))
                                .andExpect(jsonPath("$.totalSpent").value(275800.0))
                                .andExpect(jsonPath("$.totalBudget").value(org.hamcrest.Matchers.nullValue()))
                                .andExpect(jsonPath("$.totalAvailable").value(org.hamcrest.Matchers.nullValue()))
                                .andExpect(jsonPath("$.consumptionPercentage")
                                                .value(org.hamcrest.Matchers.nullValue()));
        }

        @Test
        @DirtiesContext
        void createCampaign_completeRequest_preservesExistingBehavior() throws Exception {
                mockMvc.perform(post("/api/campaigns")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content("""
                                                {
                                                  "name": "Campaña de prueba",
                                                  "client": "SuenoSimple",
                                                  "type": "display",
                                                  "budget": 50000.0,
                                                  "startDate": "2026-05-01",
                                                  "endDate": "2026-05-31"
                                                }
                                                """))
                                .andExpect(status().isCreated())
                                .andExpect(jsonPath("$.name").value("Campaña de prueba"))
                                .andExpect(jsonPath("$.client").value("SuenoSimple"))
                                .andExpect(jsonPath("$.type").value("display"))
                                .andExpect(jsonPath("$.budget").value(50000.0))
                                .andExpect(jsonPath("$.status").value("draft"))
                                .andExpect(jsonPath("$.spent").value(0.0))
                                .andExpect(jsonPath("$.currency").value("ARS"));
        }
}
