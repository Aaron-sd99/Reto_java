package com.reto.customers;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.given;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(CustomerController.class)
class CustomerEndpointTest {
    @Autowired MockMvc mvc;
    @MockitoBean CustomerService service;

    @Test
    void createsCustomerThroughEndpoint() throws Exception {
        Customer saved = new Customer();
        saved.setCustomerId(1L); saved.setName("Jose Lema"); saved.setIdentification("0101"); saved.setPassword("1234"); saved.setActive(true);
        given(service.create(any(Customer.class))).willReturn(saved);

        mvc.perform(post("/api/clientes").contentType(MediaType.APPLICATION_JSON)
                .content("{\"name\":\"Jose Lema\",\"identification\":\"0101\",\"password\":\"1234\",\"active\":true}"))
            .andExpect(status().isCreated())
            .andExpect(jsonPath("$.customerId").value(1))
            .andExpect(jsonPath("$.name").value("Jose Lema"));
    }
}
