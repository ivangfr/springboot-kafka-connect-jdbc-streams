package com.ivanfranchin.storeapi.customer;

import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.is;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.BDDMockito.given;
import static org.mockito.BDDMockito.willDoNothing;
import static org.mockito.BDDMockito.willThrow;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.ivanfranchin.storeapi.customer.dto.AddCustomerRequest;
import com.ivanfranchin.storeapi.customer.dto.UpdateCustomerRequest;
import com.ivanfranchin.storeapi.customer.exception.CustomerDeletionException;
import com.ivanfranchin.storeapi.customer.exception.CustomerNotFoundException;
import com.ivanfranchin.storeapi.customer.model.Customer;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import tools.jackson.databind.json.JsonMapper;

@WebMvcTest(CustomerController.class)
class CustomerControllerTests {

  private static final String API_CUSTOMERS_URL = "/api/customers";
  private static final String API_CUSTOMER_ID_URL = "/api/customers/{id}";

  @Autowired private MockMvc mockMvc;
  @Autowired private JsonMapper jsonMapper;
  @MockitoBean private CustomerService customerService;

  @Test
  void testGetAllCustomersReturnsCustomers() throws Exception {
    given(customerService.getAllCustomers()).willReturn(List.of(customer(1L)));

    mockMvc
        .perform(get(API_CUSTOMERS_URL))
        .andExpect(status().isOk())
        .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
        .andExpect(jsonPath("$", hasSize(1)))
        .andExpect(jsonPath("$[0].id", is(1)))
        .andExpect(jsonPath("$[0].name", is("Ivan Franchin")));
  }

  @Test
  void testGetCustomerReturns404WhenNotFound() throws Exception {
    given(customerService.validateAndGetCustomerById(1L))
        .willThrow(new CustomerNotFoundException(1L));

    mockMvc.perform(get(API_CUSTOMER_ID_URL, 1L)).andExpect(status().isNotFound());
  }

  @Test
  void testAddCustomerReturns201WithCreatedCustomer() throws Exception {
    given(customerService.addCustomer(any(AddCustomerRequest.class))).willReturn(customer(1L));

    AddCustomerRequest request =
        new AddCustomerRequest(
            "Ivan Franchin", "ivan.franchin@test.com", "Street Brooklyn 123", "445566");
    mockMvc
        .perform(
            post(API_CUSTOMERS_URL)
                .contentType(MediaType.APPLICATION_JSON)
                .content(jsonMapper.writeValueAsString(request)))
        .andExpect(status().isCreated())
        .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
        .andExpect(jsonPath("$.id", is(1)))
        .andExpect(jsonPath("$.name", is("Ivan Franchin")))
        .andExpect(jsonPath("$.email", is("ivan.franchin@test.com")));

    verify(customerService).addCustomer(any(AddCustomerRequest.class));
  }

  @Test
  void testAddCustomerReturns400WhenRequestIsInvalid() throws Exception {
    AddCustomerRequest request = new AddCustomerRequest("", "invalid-email", "", "");

    mockMvc
        .perform(
            post(API_CUSTOMERS_URL)
                .contentType(MediaType.APPLICATION_JSON)
                .content(jsonMapper.writeValueAsString(request)))
        .andExpect(status().isBadRequest());

    verify(customerService, never()).addCustomer(any(AddCustomerRequest.class));
  }

  @Test
  void testUpdateCustomerReturns200WithUpdatedCustomer() throws Exception {
    Customer updated = customer(1L);
    updated.setName("Ivan Franchin 2");
    updated.setEmail("ivan.franchin.2@test.com");
    given(customerService.updateCustomer(eq(1L), any(UpdateCustomerRequest.class)))
        .willReturn(updated);

    UpdateCustomerRequest request =
        new UpdateCustomerRequest("Ivan Franchin 2", "ivan.franchin.2@test.com", null, null);
    mockMvc
        .perform(
            patch(API_CUSTOMER_ID_URL, 1L)
                .contentType(MediaType.APPLICATION_JSON)
                .content(jsonMapper.writeValueAsString(request)))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.id", is(1)))
        .andExpect(jsonPath("$.name", is("Ivan Franchin 2")))
        .andExpect(jsonPath("$.email", is("ivan.franchin.2@test.com")));
  }

  @Test
  void testDeleteCustomerReturns204WhenExistent() throws Exception {
    willDoNothing().given(customerService).deleteCustomer(1L);

    mockMvc
        .perform(delete(API_CUSTOMER_ID_URL, 1L))
        .andExpect(status().isNoContent())
        .andExpect(content().string(""));

    verify(customerService).deleteCustomer(1L);
  }

  @Test
  void testDeleteCustomerReturns409WhenReferenced() throws Exception {
    willThrow(new CustomerDeletionException(1L)).given(customerService).deleteCustomer(1L);

    mockMvc.perform(delete(API_CUSTOMER_ID_URL, 1L)).andExpect(status().isConflict());
  }

  private Customer customer(Long id) {
    Customer customer = new Customer();
    customer.setId(id);
    customer.setName("Ivan Franchin");
    customer.setEmail("ivan.franchin@test.com");
    customer.setAddress("Street Brooklyn 123");
    customer.setPhone("445566");
    return customer;
  }
}
