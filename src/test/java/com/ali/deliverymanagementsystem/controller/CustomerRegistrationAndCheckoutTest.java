package com.ali.deliverymanagementsystem.controller;

import com.ali.deliverymanagementsystem.dto.CheckoutQuote;
import com.ali.deliverymanagementsystem.repository.CustomerRepository;
import com.ali.deliverymanagementsystem.service.CustomerService;
import org.junit.jupiter.api.Test;
import org.springframework.dao.DataAccessResourceFailureException;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.math.BigDecimal;
import java.util.List;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

class CustomerRegistrationAndCheckoutTest {
    private final CustomerRepository repository = mock(CustomerRepository.class);
    private final CustomerController controller = new CustomerController(new CustomerService(repository));
    private final MockMvc mvc = MockMvcBuilders.standaloneSetup(controller)
            .setControllerAdvice(new AdminAccessErrors())
            .build();

    @Test
    void registrationAcceptsOmittedBirthdayAndHidesSqlFailures() throws Exception {
        String payload = """
                {"firstName":"Mona","lastName":"Ali","username":"mona","password":"Example123",
                 "email":"mona@example.test","phone":"01234567890"}
                """;
        mvc.perform(post("/api/customers/register").contentType(MediaType.APPLICATION_JSON).content(payload))
                .andExpect(status().isOk());
        verify(repository).registerCustomer("Mona", null, "Ali", "mona", "Example123", "mona@example.test", "01234567890", null);

        when(repository.registerCustomer(anyString(), isNull(), anyString(), anyString(), anyString(), anyString(), anyString(), isNull()))
                .thenThrow(new DataAccessResourceFailureException("Raw JDBC connection string"));
        mvc.perform(post("/api/customers/register").contentType(MediaType.APPLICATION_JSON).content(payload))
                .andExpect(status().isServiceUnavailable())
                .andExpect(jsonPath("$.message").value("The database request failed. Refresh and try again. If it persists, contact your administrator."));
    }

    @Test
    void returnsAnItemizedQuoteAndRejectsAnOutdatedTotal() throws Exception {
        var quote = new CheckoutQuote(List.of(
                new CheckoutQuote.BusinessCharge(1, "Green Basket", new BigDecimal("50.00"), new BigDecimal("25.00")),
                new CheckoutQuote.BusinessCharge(2, "Orange Pharmacy", new BigDecimal("25.00"), new BigDecimal("25.00"))),
                new BigDecimal("75.00"), new BigDecimal("50.00"), new BigDecimal("5.00"), new BigDecimal("120.00"));
        when(repository.getCheckoutQuote(3, 9)).thenReturn(quote);
        mvc.perform(get("/api/customers/cart/3/checkout/quote").param("voucherId", "9"))
                .andExpect(status().isOk()).andExpect(jsonPath("$.businesses[1].businessName").value("Orange Pharmacy"))
                .andExpect(jsonPath("$.deliveryFees").value(50)).andExpect(jsonPath("$.total").value(120));

        String checkout = """
                {"voucherId":9,"paymentMethod":"Cash","expectedTotal":%s}
                """;
        mvc.perform(post("/api/customers/cart/3/checkout").contentType(MediaType.APPLICATION_JSON)
                        .content(checkout.formatted("119.99")))
                .andExpect(status().isConflict());
        verify(repository, never()).checkoutCart(anyInt(), any());
        mvc.perform(post("/api/customers/cart/3/checkout").contentType(MediaType.APPLICATION_JSON)
                        .content(checkout.formatted("120")))
                .andExpect(status().isOk());
        verify(repository).checkoutCart(eq(3), argThat(request -> request.getVoucherId() == 9));
    }
}
