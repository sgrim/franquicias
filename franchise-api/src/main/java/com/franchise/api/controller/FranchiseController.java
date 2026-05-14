package com.franchise.api.controller;

import com.franchise.api.dto.FranchiseDtos.*;
import com.franchise.api.service.FranchiseService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

@RestController
@RequestMapping("/api/v1/franchises")
@RequiredArgsConstructor
public class FranchiseController {

    private final FranchiseService franchiseService;

    // ─── Franchise endpoints ─────────────────────────────────────────────────────

    /**
     * POST /api/v1/franchises
     * Create a new franchise
     */
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Mono<ApiResponse<FranchiseResponse>> createFranchise(
            @Valid @RequestBody CreateFranchiseRequest request) {
        return franchiseService.createFranchise(request)
                .map(f -> ApiResponse.success("Franchise created successfully", f));
    }

    /**
     * GET /api/v1/franchises/{franchiseId}
     * Get franchise by ID
     */
    @GetMapping("/{franchiseId}")
    public Mono<ApiResponse<FranchiseResponse>> getFranchise(@PathVariable String franchiseId) {
        return franchiseService.getFranchise(franchiseId)
                .map(ApiResponse::success);
    }

    /**
     * GET /api/v1/franchises
     * Get all franchises
     */
    @GetMapping
    public Flux<FranchiseResponse> getAllFranchises() {
        return franchiseService.getAllFranchises();
    }

    /**
     * PATCH /api/v1/franchises/{franchiseId}/name
     * Update franchise name (Plus point)
     */
    @PatchMapping("/{franchiseId}/name")
    public Mono<ApiResponse<FranchiseResponse>> updateFranchiseName(
            @PathVariable String franchiseId,
            @Valid @RequestBody UpdateNameRequest request) {
        return franchiseService.updateFranchiseName(franchiseId, request)
                .map(f -> ApiResponse.success("Franchise name updated successfully", f));
    }

    // ─── Branch endpoints ─────────────────────────────────────────────────────────

    /**
     * POST /api/v1/franchises/{franchiseId}/branches
     * Add a branch to franchise
     */
    @PostMapping("/{franchiseId}/branches")
    @ResponseStatus(HttpStatus.CREATED)
    public Mono<ApiResponse<FranchiseResponse>> addBranch(
            @PathVariable String franchiseId,
            @Valid @RequestBody CreateBranchRequest request) {
        return franchiseService.addBranch(franchiseId, request)
                .map(f -> ApiResponse.success("Branch added successfully", f));
    }

    /**
     * PATCH /api/v1/franchises/{franchiseId}/branches/{branchId}/name
     * Update branch name (Plus point)
     */
    @PatchMapping("/{franchiseId}/branches/{branchId}/name")
    public Mono<ApiResponse<FranchiseResponse>> updateBranchName(
            @PathVariable String franchiseId,
            @PathVariable String branchId,
            @Valid @RequestBody UpdateNameRequest request) {
        return franchiseService.updateBranchName(franchiseId, branchId, request)
                .map(f -> ApiResponse.success("Branch name updated successfully", f));
    }

    // ─── Product endpoints ────────────────────────────────────────────────────────

    /**
     * POST /api/v1/franchises/{franchiseId}/branches/{branchId}/products
     * Add a product to a branch
     */
    @PostMapping("/{franchiseId}/branches/{branchId}/products")
    @ResponseStatus(HttpStatus.CREATED)
    public Mono<ApiResponse<FranchiseResponse>> addProduct(
            @PathVariable String franchiseId,
            @PathVariable String branchId,
            @Valid @RequestBody CreateProductRequest request) {
        return franchiseService.addProduct(franchiseId, branchId, request)
                .map(f -> ApiResponse.success("Product added successfully", f));
    }

    /**
     * DELETE /api/v1/franchises/{franchiseId}/branches/{branchId}/products/{productId}
     * Remove a product from a branch
     */
    @DeleteMapping("/{franchiseId}/branches/{branchId}/products/{productId}")
    public Mono<ApiResponse<FranchiseResponse>> deleteProduct(
            @PathVariable String franchiseId,
            @PathVariable String branchId,
            @PathVariable String productId) {
        return franchiseService.deleteProduct(franchiseId, branchId, productId)
                .map(f -> ApiResponse.success("Product deleted successfully", f));
    }

    /**
     * PATCH /api/v1/franchises/{franchiseId}/branches/{branchId}/products/{productId}/stock
     * Update product stock
     */
    @PatchMapping("/{franchiseId}/branches/{branchId}/products/{productId}/stock")
    public Mono<ApiResponse<FranchiseResponse>> updateProductStock(
            @PathVariable String franchiseId,
            @PathVariable String branchId,
            @PathVariable String productId,
            @Valid @RequestBody UpdateStockRequest request) {
        return franchiseService.updateProductStock(franchiseId, branchId, productId, request)
                .map(f -> ApiResponse.success("Product stock updated successfully", f));
    }

    /**
     * PATCH /api/v1/franchises/{franchiseId}/branches/{branchId}/products/{productId}/name
     * Update product name (Plus point)
     */
    @PatchMapping("/{franchiseId}/branches/{branchId}/products/{productId}/name")
    public Mono<ApiResponse<FranchiseResponse>> updateProductName(
            @PathVariable String franchiseId,
            @PathVariable String branchId,
            @PathVariable String productId,
            @Valid @RequestBody UpdateNameRequest request) {
        return franchiseService.updateProductName(franchiseId, branchId, productId, request)
                .map(f -> ApiResponse.success("Product name updated successfully", f));
    }

    // ─── Report endpoints ─────────────────────────────────────────────────────────

    /**
     * GET /api/v1/franchises/{franchiseId}/top-products
     * Get the product with highest stock per branch for a franchise
     */
    @GetMapping("/{franchiseId}/top-products")
    public Flux<TopProductByBranchResponse> getTopProductPerBranch(@PathVariable String franchiseId) {
        return franchiseService.getTopProductPerBranch(franchiseId);
    }
}
