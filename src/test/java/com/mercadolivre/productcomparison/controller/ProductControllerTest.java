package com.mercadolivre.productcomparison.controller;

import com.mercadolivre.productcomparison.exception.ApiException;
import com.mercadolivre.productcomparison.exception.JsonNotExistsException;
import com.mercadolivre.productcomparison.model.ApiResponse;
import com.mercadolivre.productcomparison.model.Product;
import com.mercadolivre.productcomparison.repository.ProductJsonRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpMethod;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoSpyBean;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doThrow;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@ActiveProfiles("test")
public class ProductControllerTest {
    @Autowired private TestRestTemplate restTemplate;
    @MockitoSpyBean private ProductJsonRepository repository;

    @Test
    void shouldReturnProductListWhenGetAllProductsIsCalled() {
        var response = restTemplate.exchange(
                "/products",
                HttpMethod.GET,
                null,
                new ParameterizedTypeReference<ApiResponse<List<Product>>>() {}
        );

        assertTrue(response.getStatusCode().is2xxSuccessful());
        assertNotNull(response.getHeaders().get("X-Request-ID"));

        var apiResponse = response.getBody();
        assertNotNull(apiResponse);
        assertNotNull(apiResponse.meta());
        assertNull(apiResponse.error());
        assertNotNull(apiResponse.data());
        assertFalse(apiResponse.data().isEmpty());
        assertEquals(1, apiResponse.meta().page());
        assertEquals(10, apiResponse.meta().size());
        assertEquals(2, apiResponse.meta().totalFilteredItems());
        assertEquals(2, apiResponse.meta().totalItems());
        assertEquals(1, apiResponse.meta().totalPages());
    }

    @Test
    void shouldReturnBadRequestWhenGetAllProductsIsCalledWithInvalidQueryParams() {
        var response = restTemplate.exchange(
                "/products?page=-1&size=0&sortBy=invalidField",
                HttpMethod.GET,
                null,
                new ParameterizedTypeReference<ApiResponse<List<Product>>>() {}
        );

        assertTrue(response.getStatusCode().is4xxClientError());
        assertNotNull(response.getHeaders().get("X-Request-ID"));

        var apiResponse = response.getBody();
        assertNotNull(apiResponse);
        assertNull(apiResponse.data());
        assertNull(apiResponse.meta());
        assertNotNull(apiResponse.error());
        assertNotNull(apiResponse.error().message());
        assertNotNull(apiResponse.error().timestamp());
        assertEquals(400, apiResponse.error().status());
    }

    @Test
    void shouldReturnInternalServerErrorWhenGetAllProductsIsCalledAndRepositoryThrowsException() {
        doThrow(new JsonNotExistsException()).when(repository).findAll(any(), any(), any());

        var response = restTemplate.exchange(
                "/products",
                HttpMethod.GET,
                null,
                new ParameterizedTypeReference<ApiResponse<List<Product>>>() {}
        );

        assertTrue(response.getStatusCode().is5xxServerError());
        assertNotNull(response.getHeaders().get("X-Request-ID"));

        var apiResponse = response.getBody();
        assertNotNull(apiResponse);
        assertNull(apiResponse.data());
        assertNull(apiResponse.meta());
        assertNotNull(apiResponse.error());
        assertNotNull(apiResponse.error().message());
        assertNotNull(apiResponse.error().timestamp());
        assertEquals(500, apiResponse.error().status());
        assertEquals(ApiException.GENERIC_ERROR_MESSAGE, apiResponse.error().message());
    }

    @Test
    void shouldReturnProductWhenGetProductByIdIsCalled() {
        var response = restTemplate.exchange(
                "/products/1",
                HttpMethod.GET,
                null,
                new ParameterizedTypeReference<ApiResponse<Product>>() {}
        );

        assertTrue(response.getStatusCode().is2xxSuccessful());
        assertNotNull(response.getHeaders().get("X-Request-ID"));

        var apiResponse = response.getBody();

        assertNotNull(apiResponse);
        assertNull(apiResponse.meta());
        assertNull(apiResponse.error());
        assertNotNull(apiResponse.data());
        assertEquals("1", apiResponse.data().id());
    }

    @Test
    void shouldReturnNotFoundWhenGetProductByIdIsCalledWithNonExistentId() {
        var response = restTemplate.exchange(
                "/products/nonExistentId",
                HttpMethod.GET,
                null,
                new ParameterizedTypeReference<ApiResponse<Product>>() {}
        );

        assertTrue(response.getStatusCode().is4xxClientError());
        assertNotNull(response.getHeaders().get("X-Request-ID"));

        var apiResponse = response.getBody();
        assertNotNull(apiResponse);
        assertNull(apiResponse.data());
        assertNull(apiResponse.meta());
        assertNotNull(apiResponse.error());
        assertNotNull(apiResponse.error().message());
        assertNotNull(apiResponse.error().timestamp());
        assertEquals(404, apiResponse.error().status());
        assertEquals("Product not found", apiResponse.error().message());
    }
}
