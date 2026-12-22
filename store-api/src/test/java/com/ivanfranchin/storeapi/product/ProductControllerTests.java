package com.ivanfranchin.storeapi.product;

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

import com.ivanfranchin.storeapi.product.dto.AddProductRequest;
import com.ivanfranchin.storeapi.product.dto.UpdateProductRequest;
import com.ivanfranchin.storeapi.product.exception.ProductDeletionException;
import com.ivanfranchin.storeapi.product.exception.ProductNotFoundException;
import com.ivanfranchin.storeapi.product.model.Product;
import java.math.BigDecimal;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import tools.jackson.databind.json.JsonMapper;

@WebMvcTest(ProductController.class)
class ProductControllerTests {

  private static final String API_PRODUCTS_URL = "/api/products";
  private static final String API_PRODUCT_ID_URL = "/api/products/{id}";

  @Autowired private MockMvc mockMvc;
  @Autowired private JsonMapper jsonMapper;
  @MockitoBean private ProductService productService;

  @Test
  void testGetAllProductsReturnsProducts() throws Exception {
    given(productService.getAllProducts()).willReturn(List.of(product(1L, "MacBook Pro", "2500")));

    mockMvc
        .perform(get(API_PRODUCTS_URL))
        .andExpect(status().isOk())
        .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
        .andExpect(jsonPath("$", hasSize(1)))
        .andExpect(jsonPath("$[0].id", is(1)))
        .andExpect(jsonPath("$[0].name", is("MacBook Pro")))
        .andExpect(jsonPath("$[0].price", is(2500)));
  }

  @Test
  void testGetProductReturns404WhenNotFound() throws Exception {
    given(productService.validateAndGetProductById(1L)).willThrow(new ProductNotFoundException(1L));

    mockMvc.perform(get(API_PRODUCT_ID_URL, 1L)).andExpect(status().isNotFound());
  }

  @Test
  void testAddProductReturns201WithCreatedProduct() throws Exception {
    given(productService.addProduct(any(AddProductRequest.class)))
        .willReturn(product(1L, "MacBook Pro", "2500.00"));

    AddProductRequest request = new AddProductRequest("MacBook Pro", new BigDecimal("2500.00"));
    mockMvc
        .perform(
            post(API_PRODUCTS_URL)
                .contentType(MediaType.APPLICATION_JSON)
                .content(jsonMapper.writeValueAsString(request)))
        .andExpect(status().isCreated())
        .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
        .andExpect(jsonPath("$.id", is(1)))
        .andExpect(jsonPath("$.name", is("MacBook Pro")))
        .andExpect(jsonPath("$.price", is(2500.0)));

    verify(productService).addProduct(any(AddProductRequest.class));
  }

  @Test
  void testAddProductReturns400WhenPriceIsMissing() throws Exception {
    mockMvc
        .perform(
            post(API_PRODUCTS_URL)
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"name\":\"MacBook Pro\"}"))
        .andExpect(status().isBadRequest());

    verify(productService, never()).addProduct(any(AddProductRequest.class));
  }

  @Test
  void testUpdateProductReturns200WithUpdatedProduct() throws Exception {
    Product updated = product(1L, "MacBook Air", "2450");
    given(productService.updateProduct(eq(1L), any(UpdateProductRequest.class)))
        .willReturn(updated);

    UpdateProductRequest request = new UpdateProductRequest("MacBook Air", new BigDecimal("2450"));
    mockMvc
        .perform(
            patch(API_PRODUCT_ID_URL, 1L)
                .contentType(MediaType.APPLICATION_JSON)
                .content(jsonMapper.writeValueAsString(request)))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.id", is(1)))
        .andExpect(jsonPath("$.name", is("MacBook Air")))
        .andExpect(jsonPath("$.price", is(2450)));
  }

  @Test
  void testDeleteProductReturns204WhenExistent() throws Exception {
    willDoNothing().given(productService).deleteProduct(1L);

    mockMvc
        .perform(delete(API_PRODUCT_ID_URL, 1L))
        .andExpect(status().isNoContent())
        .andExpect(content().string(""));

    verify(productService).deleteProduct(1L);
  }

  @Test
  void testDeleteProductReturns409WhenReferenced() throws Exception {
    willThrow(new ProductDeletionException(1L)).given(productService).deleteProduct(1L);

    mockMvc.perform(delete(API_PRODUCT_ID_URL, 1L)).andExpect(status().isConflict());
  }

  private Product product(Long id, String name, String price) {
    Product product = new Product();
    product.setId(id);
    product.setName(name);
    product.setPrice(price);
    return product;
  }
}
