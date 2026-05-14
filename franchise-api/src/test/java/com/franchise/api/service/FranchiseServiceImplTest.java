package com.franchise.api.service;

import com.franchise.api.dto.FranchiseDtos.*;
import com.franchise.api.exception.BranchNotFoundException;
import com.franchise.api.exception.FranchiseNotFoundException;
import com.franchise.api.exception.ProductNotFoundException;
import com.franchise.api.model.Branch;
import com.franchise.api.model.Franchise;
import com.franchise.api.model.Product;
import com.franchise.api.repository.FranchiseRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@DisplayName("FranchiseService Tests")
class FranchiseServiceImplTest {

    @Mock
    private FranchiseRepository franchiseRepository;

    @InjectMocks
    private FranchiseServiceImpl franchiseService;

    private String franchiseId;
    private String branchId;
    private String productId;
    private Franchise sampleFranchise;
    private Branch sampleBranch;
    private Product sampleProduct;

    @BeforeEach
    void setUp() {
        franchiseId = UUID.randomUUID().toString();
        branchId = UUID.randomUUID().toString();
        productId = UUID.randomUUID().toString();

        sampleProduct = Product.builder()
                .id(productId)
                .name("Test Product")
                .stock(100)
                .build();

        sampleBranch = Branch.builder()
                .id(branchId)
                .name("Test Branch")
                .products(new ArrayList<>(List.of(sampleProduct)))
                .build();

        sampleFranchise = Franchise.builder()
                .id(franchiseId)
                .name("Test Franchise")
                .branches(new ArrayList<>(List.of(sampleBranch)))
                .build();
    }

    @Nested
    @DisplayName("Franchise Operations")
    class FranchiseOperations {

        @Test
        @DisplayName("Should create franchise successfully")
        void shouldCreateFranchise() {
            var request = new CreateFranchiseRequest("New Franchise");
            var savedFranchise = Franchise.builder()
                    .id(UUID.randomUUID().toString())
                    .name("New Franchise")
                    .build();

            when(franchiseRepository.save(any(Franchise.class))).thenReturn(Mono.just(savedFranchise));

            StepVerifier.create(franchiseService.createFranchise(request))
                    .expectNextMatches(response ->
                            response.getName().equals("New Franchise"))
                    .verifyComplete();
        }

        @Test
        @DisplayName("Should get franchise by id")
        void shouldGetFranchise() {
            when(franchiseRepository.findById(franchiseId)).thenReturn(Mono.just(sampleFranchise));

            StepVerifier.create(franchiseService.getFranchise(franchiseId))
                    .expectNextMatches(response ->
                            response.getId().equals(franchiseId) &&
                            response.getName().equals("Test Franchise"))
                    .verifyComplete();
        }

        @Test
        @DisplayName("Should throw FranchiseNotFoundException when franchise not found")
        void shouldThrowWhenFranchiseNotFound() {
            when(franchiseRepository.findById("nonexistent")).thenReturn(Mono.empty());

            StepVerifier.create(franchiseService.getFranchise("nonexistent"))
                    .expectError(FranchiseNotFoundException.class)
                    .verify();
        }

        @Test
        @DisplayName("Should update franchise name")
        void shouldUpdateFranchiseName() {
            var request = new UpdateNameRequest("Updated Franchise");
            var updatedFranchise = Franchise.builder()
                    .id(franchiseId)
                    .name("Updated Franchise")
                    .branches(sampleFranchise.getBranches())
                    .build();

            when(franchiseRepository.findById(franchiseId)).thenReturn(Mono.just(sampleFranchise));
            when(franchiseRepository.save(any(Franchise.class))).thenReturn(Mono.just(updatedFranchise));

            StepVerifier.create(franchiseService.updateFranchiseName(franchiseId, request))
                    .expectNextMatches(response ->
                            response.getName().equals("Updated Franchise"))
                    .verifyComplete();
        }
    }

    @Nested
    @DisplayName("Branch Operations")
    class BranchOperations {

        @Test
        @DisplayName("Should add branch to franchise")
        void shouldAddBranch() {
            var request = new CreateBranchRequest("New Branch");

            when(franchiseRepository.findById(franchiseId)).thenReturn(Mono.just(sampleFranchise));
            when(franchiseRepository.save(any(Franchise.class))).thenReturn(Mono.just(sampleFranchise));

            StepVerifier.create(franchiseService.addBranch(franchiseId, request))
                    .expectNextCount(1)
                    .verifyComplete();
        }

        @Test
        @DisplayName("Should throw BranchNotFoundException when branch not found")
        void shouldThrowWhenBranchNotFound() {
            var request = new UpdateNameRequest("New Name");
            when(franchiseRepository.findById(franchiseId)).thenReturn(Mono.just(sampleFranchise));

            StepVerifier.create(franchiseService.updateBranchName(franchiseId, "nonexistent", request))
                    .expectError(BranchNotFoundException.class)
                    .verify();
        }
    }

    @Nested
    @DisplayName("Product Operations")
    class ProductOperations {

        @Test
        @DisplayName("Should add product to branch")
        void shouldAddProduct() {
            var request = new CreateProductRequest("New Product", 50);

            when(franchiseRepository.findById(franchiseId)).thenReturn(Mono.just(sampleFranchise));
            when(franchiseRepository.save(any(Franchise.class))).thenReturn(Mono.just(sampleFranchise));

            StepVerifier.create(franchiseService.addProduct(franchiseId, branchId, request))
                    .expectNextCount(1)
                    .verifyComplete();
        }

        @Test
        @DisplayName("Should delete product from branch")
        void shouldDeleteProduct() {
            when(franchiseRepository.findById(franchiseId)).thenReturn(Mono.just(sampleFranchise));
            when(franchiseRepository.save(any(Franchise.class))).thenReturn(Mono.just(sampleFranchise));

            StepVerifier.create(franchiseService.deleteProduct(franchiseId, branchId, productId))
                    .expectNextCount(1)
                    .verifyComplete();
        }

        @Test
        @DisplayName("Should throw ProductNotFoundException when deleting nonexistent product")
        void shouldThrowWhenProductNotFound() {
            when(franchiseRepository.findById(franchiseId)).thenReturn(Mono.just(sampleFranchise));

            StepVerifier.create(franchiseService.deleteProduct(franchiseId, branchId, "nonexistent"))
                    .expectError(ProductNotFoundException.class)
                    .verify();
        }

        @Test
        @DisplayName("Should update product stock")
        void shouldUpdateProductStock() {
            var request = new UpdateStockRequest(200);

            when(franchiseRepository.findById(franchiseId)).thenReturn(Mono.just(sampleFranchise));
            when(franchiseRepository.save(any(Franchise.class))).thenReturn(Mono.just(sampleFranchise));

            StepVerifier.create(franchiseService.updateProductStock(franchiseId, branchId, productId, request))
                    .expectNextCount(1)
                    .verifyComplete();
        }
    }

    @Nested
    @DisplayName("Report Operations")
    class ReportOperations {

        @Test
        @DisplayName("Should return top product per branch")
        void shouldReturnTopProductPerBranch() {
            when(franchiseRepository.findById(franchiseId)).thenReturn(Mono.just(sampleFranchise));

            StepVerifier.create(franchiseService.getTopProductPerBranch(franchiseId))
                    .expectNextMatches(response ->
                            response.getBranchId().equals(branchId) &&
                            response.getProductName().equals("Test Product") &&
                            response.getStock().equals(100))
                    .verifyComplete();
        }

        @Test
        @DisplayName("Should return top product considering highest stock")
        void shouldReturnProductWithHighestStock() {
            var product2 = Product.builder()
                    .id(UUID.randomUUID().toString())
                    .name("High Stock Product")
                    .stock(999)
                    .build();
            sampleBranch.getProducts().add(product2);

            when(franchiseRepository.findById(franchiseId)).thenReturn(Mono.just(sampleFranchise));

            StepVerifier.create(franchiseService.getTopProductPerBranch(franchiseId))
                    .expectNextMatches(response ->
                            response.getProductName().equals("High Stock Product") &&
                            response.getStock().equals(999))
                    .verifyComplete();
        }
    }
}
