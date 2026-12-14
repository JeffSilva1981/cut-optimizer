package com.cutoptimizer.controller;

import com.cutoptimizer.config.SecurityConfig;
import com.cutoptimizer.infrastructure.pdf.PdfGenerator;
import com.cutoptimizer.service.CuttingPlanService;
import org.junit.jupiter.api.Test;
import org.openpdf.text.pdf.PdfReader;
import org.openpdf.text.pdf.parser.PdfTextExtractor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.context.bean.override.mockito.MockitoSpyBean;
import org.springframework.test.web.servlet.MockMvc;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(CuttingPlanController.class)
@Import({
        SecurityConfig.class,
        CuttingPlanControllerTest.SecurityTestConfiguration.class,
        CuttingPlanService.class,
        PdfGenerator.class
})
class CuttingPlanControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoSpyBean
    private CuttingPlanService service;

    @MockitoSpyBean
    private PdfGenerator pdfGenerator;

    @MockitoBean
    private JwtDecoder jwtDecoder;

    @Test
    void generatePlanReturnsUnauthorizedWhenTokenIsMissing() throws Exception {
        mockMvc.perform(post("/api/cutting-plans")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "bars": [{"length": 6000, "quantity": 1}],
                                  "pieces": [{"length": 2500, "quantity": 1, "label": "Travessa"}],
                                  "kerf": 2
                                }
                                """))
                .andExpect(status().isUnauthorized());

        verifyNoInteractions(service, pdfGenerator);
    }

    @Test
    void generatePlanReturnsBadRequestWhenPieceLabelIsMissing() throws Exception {
        // Arrange
        String token = "token-de-teste";
        Jwt jwt = Jwt.withTokenValue(token)
                .header("alg", "HS256")
                .subject("1")
                .claim("role", "USER")
                .build();

        when(jwtDecoder.decode(token)).thenReturn(jwt);

        // Act e Assert
        mockMvc.perform(post("/api/cutting-plans")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "bars": [{"length": 6000, "quantity": 1}],
                                  "pieces": [{"length": 2500, "quantity": 1}],
                                  "kerf": 2
                                }
                                """))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(service, pdfGenerator);
    }

    @Test
    void generatePlanReturnsPdfWhenRequestIsValid() throws Exception {
        // Arrange
        String token = "token-de-teste";
        Jwt jwt = Jwt.withTokenValue(token)
                .header("alg", "HS256")
                .subject("1")
                .claim("role", "USER")
                .build();

        when(jwtDecoder.decode(token)).thenReturn(jwt);

        // Act
        byte[] pdf = mockMvc.perform(post("/api/cutting-plans")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .accept(MediaType.APPLICATION_PDF)
                        .content("""
                                {
                                  "bars": [{"length": 6000, "quantity": 2}],
                                  "pieces": [{"length": 2500, "quantity": 2, "label": "Travessa"}],
                                  "kerf": 2
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_PDF))
                .andExpect(header().string(
                        HttpHeaders.CONTENT_DISPOSITION,
                        "attachment; filename=\"plano-de-corte.pdf\""
                ))
                .andReturn()
                .getResponse()
                .getContentAsByteArray();

        // Assert
        PdfReader reader = new PdfReader(pdf);
        try {
            String text = new PdfTextExtractor(reader).getTextFromPage(1);

            assertThat(text)
                    .contains("Barras usadas", "Barra 1  |  6.000 mm", "2 / 2")
                    .contains("1. Travessa  |  2.500 mm")
                    .contains("Sobra física", "Sobra: 996 mm")
                    .contains("Nenhuma peça pendente.");
        } finally {
            reader.close();
        }
    }

    @TestConfiguration
    @EnableWebSecurity
    static class SecurityTestConfiguration {
    }
}