package com.demobank.transfer.controller;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class TransferControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void submitTransfer_allFields_returnsSuccess() throws Exception {
        String json = """
                {
                    "recipientName": "Max Mustermann",
                    "iban": "DE89370400440532013000",
                    "amount": "100.50",
                    "purpose": "Invoice 12345"
                }
                """;

        mockMvc.perform(post("/api/transfers")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("SUCCESS"))
                .andExpect(jsonPath("$.message").value("Transfer to Max Mustermann submitted successfully."));
    }

    @Test
    void submitTransfer_purposeNull_returnsSuccess() throws Exception {
        String json = """
                {
                    "recipientName": "Erika Musterfrau",
                    "iban": "DE27100777770209299700",
                    "amount": "250.00",
                    "purpose": null
                }
                """;

        mockMvc.perform(post("/api/transfers")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("SUCCESS"))
                .andExpect(jsonPath("$.message").value("Transfer to Erika Musterfrau submitted successfully."));
    }

    private String body(String ibanJson) {
        return "{\"recipientName\": \"Max Mustermann\", \"iban\": " + ibanJson
                + ", \"amount\": \"10.00\", \"purpose\": \"x\"}";
    }

    @ParameterizedTest
    @ValueSource(strings = {"\"\"", "\"   \"", "null", "\"12345\"", "\"DE89\"",
            "\"DE8937040044053201300!\"", "\"1234370400440532013000\"",
            "\"DE893704004405320130\"", "\"DE89370400440532013000370400440532013\""})
    void submitTransfer_invalidIban_returns400(String ibanJson) throws Exception {
        mockMvc.perform(post("/api/transfers")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body(ibanJson)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value(org.hamcrest.Matchers.containsString("Invalid IBAN")))
                .andExpect(jsonPath("$.status").value("ERROR"));
    }

    @Test
    void submitTransfer_missingIbanField_returns400() throws Exception {
        mockMvc.perform(post("/api/transfers")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"recipientName\": \"Max\", \"amount\": \"1\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value(org.hamcrest.Matchers.containsString("Invalid IBAN")));
    }

    @ParameterizedTest
    @ValueSource(strings = {"\"DE89 3704 0044 0532 0130 00\"", "\"de89370400440532013000\"",
            "\"de89 3704 0044 0532 0130 00\"", "\"DE89\u00A03704004405320130 00\""})
    void submitTransfer_validIbanVariants_returnsSuccess(String ibanJson) throws Exception {
        mockMvc.perform(post("/api/transfers")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body(ibanJson)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("SUCCESS"));
    }
}
