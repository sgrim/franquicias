package com.franchise.api.service;

import com.franchise.api.dto.FranchiseDtos.*;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

public interface FranchiseService {

    // Franchise operations
    Mono<FranchiseResponse> createFranchise(CreateFranchiseRequest request);
    Mono<FranchiseResponse> getFranchise(String franchiseId);
    Flux<FranchiseResponse> getAllFranchises();
    Mono<FranchiseResponse> updateFranchiseName(String franchiseId, UpdateNameRequest request);

    // Branch operations
    Mono<FranchiseResponse> addBranch(String franchiseId, CreateBranchRequest request);
    Mono<FranchiseResponse> updateBranchName(String franchiseId, String branchId, UpdateNameRequest request);

    // Product operations
    Mono<FranchiseResponse> addProduct(String franchiseId, String branchId, CreateProductRequest request);
    Mono<FranchiseResponse> deleteProduct(String franchiseId, String branchId, String productId);
    Mono<FranchiseResponse> updateProductStock(String franchiseId, String branchId, String productId, UpdateStockRequest request);
    Mono<FranchiseResponse> updateProductName(String franchiseId, String branchId, String productId, UpdateNameRequest request);

    // Reports
    Flux<TopProductByBranchResponse> getTopProductPerBranch(String franchiseId);
}
