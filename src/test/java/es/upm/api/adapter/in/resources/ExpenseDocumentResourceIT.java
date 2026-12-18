package es.upm.api.adapter.in.resources;

import es.upm.api.domain.ports.out.support.DocumentStorage;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.UUID;

import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc(addFilters = false)
@ActiveProfiles("test")
class ExpenseDocumentResourceIT {
    @Autowired
    private MockMvc mvc;
    @MockitoBean
    private DocumentStorage storage;

    @Test
    @WithMockUser(roles = "operator")
    void createAttachAndReadWithoutTrustingClientPath() throws Exception {
        String body = """
                {"series":"2026","number":42,"invoiceNumber":"C:/jbb/work-space/webStorm/goa-front/src/app/0005","issueDate":"2026-01-01",
                 "supplier":{"name":"Proveedor","identity":"B12345678"},"baseAmount":10,"vatRate":21,
                 "taxCategory":"OTROS","depreciationRate":100,"documentPath":"another/document.pdf"}
                """;
        String json = mvc.perform(post("/expenses").contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isOk()).andReturn().getResponse().getContentAsString();
        UUID id = UUID.fromString(json.replace("\"", ""));
        String endpoint = "/expenses/" + id + "/document";
        mvc.perform(get(endpoint)).andExpect(status().isNotFound());
        verifyNoInteractions(storage);

        String path = "billing/2026/expense-2026-0042.pdf";
        byte[] bytes = {1, 2, 3};
        var file = new MockMultipartFile("file", "scan.PDF", "application/pdf", bytes);
        when(storage.upload(path, bytes)).thenReturn(path);
        mvc.perform(multipart(endpoint).file(file)).andExpect(status().isOk());
        mvc.perform(multipart(endpoint).file(file)).andExpect(status().isConflict());
        verify(storage, times(1)).upload(path, bytes);
        mvc.perform(get("/expenses/{id}", id)).andExpect(status().isOk())
                .andExpect(jsonPath("$.invoiceNumber").value("C:/jbb/work-space/webStorm/goa-front/src/app/0005"))
                .andExpect(jsonPath("$.documentPath").value(path));
        when(storage.read(path)).thenReturn(new DocumentStorage.Content("expense-2026-0042.pdf", "application/pdf", bytes));
        mvc.perform(get(endpoint)).andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_PDF)).andExpect(content().bytes(bytes));
    }

    @Test
    @WithMockUser(roles = "customer")
    void rejectsCustomers() throws Exception {
        mvc.perform(get("/expenses/{id}/document", UUID.randomUUID())).andExpect(status().isUnauthorized());
        verifyNoInteractions(storage);
    }
}
