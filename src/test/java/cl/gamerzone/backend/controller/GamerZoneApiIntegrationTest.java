package cl.gamerzone.backend.controller;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
class GamerZoneApiIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void flujoCompletoTiendaYAdmin() throws Exception {
        // 1. Catálogo público disponible sin autenticación (15 juegos sembrados)
        MvcResult prodResult = mockMvc.perform(get("/api/productos"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(15))
                .andReturn();

        JsonNode productos = objectMapper.readTree(prodResult.getResponse().getContentAsString());
        long primerProductoId = productos.get(0).get("id").asLong();

        // 2. Cliente no autenticado no puede acceder a endpoints admin
        mockMvc.perform(get("/api/usuarios"))
                .andExpect(status().isForbidden());

        // 3. Login como cliente semilla
        String loginClienteJson = """
                {
                  "identificador": "carlos.mendoza@gmail.com",
                  "password": "Cliente123!"
                }
                """;
        MvcResult loginClienteRes = mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(loginClienteJson))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.token").isNotEmpty())
                .andExpect(jsonPath("$.usuario.rol").value("usuario"))
                .andReturn();

        String tokenCliente = objectMapper.readTree(loginClienteRes.getResponse().getContentAsString())
                .get("token").asText();

        // 4. Cliente realiza una compra -> emite boleta y descuenta stock
        String compraJson = """
                {
                  "items": [
                    { "productoId": %d, "cantidad": 2 }
                  ],
                  "datosEntrega": {
                    "direccion": "Av. Providencia 1234",
                    "region": "Región Metropolitana de Santiago",
                    "provincia": "Santiago",
                    "comuna": "Providencia"
                  }
                }
                """.formatted(primerProductoId);

        MvcResult boletaRes = mockMvc.perform(post("/api/boletas")
                        .header("Authorization", "Bearer " + tokenCliente)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(compraJson))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.estado").value("Emitida"))
                .andReturn();

        long boletaId = objectMapper.readTree(boletaRes.getResponse().getContentAsString()).get("id").asLong();

        // 5. Login como administrador y devolución de boleta
        String loginAdminJson = """
                {
                  "identificador": "admin@gamerzone.cl",
                  "password": "admin123"
                }
                """;
        MvcResult loginAdminRes = mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(loginAdminJson))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.usuario.esAdmin").value(true))
                .andReturn();

        String tokenAdmin = objectMapper.readTree(loginAdminRes.getResponse().getContentAsString())
                .get("token").asText();

        mockMvc.perform(patch("/api/boletas/" + boletaId + "/devolver")
                        .header("Authorization", "Bearer " + tokenAdmin))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.estado").value("Devuelta"));

        mockMvc.perform(get("/api/reportes/resumen")
                        .header("Authorization", "Bearer " + tokenAdmin))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalProductos").value(15));
    }
}
