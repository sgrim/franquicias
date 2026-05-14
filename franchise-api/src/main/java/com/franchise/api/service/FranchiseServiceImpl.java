package com.franchise.api.service;

import com.franchise.api.dto.FranchiseDtos.*;
import com.franchise.api.exception.BranchNotFoundException;
import com.franchise.api.exception.FranchiseNotFoundException;
import com.franchise.api.exception.ProductNotFoundException;
import com.franchise.api.model.Branch;
import com.franchise.api.model.Franchise;
import com.franchise.api.model.Product;
import com.franchise.api.repository.FranchiseRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.util.Comparator;
import java.util.UUID;
import java.util.function.Predicate;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class FranchiseServiceImpl implements FranchiseService {

    private final FranchiseRepository franchiseRepository;

    // ─── Franchise operations ────────────────────────────────────────────────────

    @Override
    public Mono<FranchiseResponse> createFranchise(CreateFranchiseRequest request) {
        log.debug("Creating franchise with name: {}", request.getName());
        var franchise = Franchise.builder()
                .name(request.getName())
                .build();
        return franchiseRepository.save(franchise)
                .map(this::toFranchiseResponse)
                .doOnSuccess(f -> log.info("Franchise created with id: {}", f.getId()));
    }

    @Override
    public Mono<FranchiseResponse> getFranchise(String franchiseId) {
        return findFranchiseById(franchiseId)
                .map(this::toFranchiseResponse);
    }

    @Override
    public Flux<FranchiseResponse> getAllFranchises() {
        return franchiseRepository.findAll()
                .map(this::toFranchiseResponse);
    }

    @Override
    public Mono<FranchiseResponse> updateFranchiseName(String franchiseId, UpdateNameRequest request) {
        log.debug("Updating franchise name for id: {}", franchiseId);
        return findFranchiseById(franchiseId)
                .map(franchise -> {
                    franchise.setName(request.getName());
                    return franchise;
                })
                .flatMap(franchiseRepository::save)
                .map(this::toFranchiseResponse);
    }

    // ─── Branch operations ────────────────────────────────────────────────────────

    @Override
    public Mono<FranchiseResponse> addBranch(String franchiseId, CreateBranchRequest request) {
        log.debug("Adding branch '{}' to franchise id: {}", request.getName(), franchiseId);
        return findFranchiseById(franchiseId)
                .map(franchise -> {
                    var branch = Branch.builder()
                            .id(UUID.randomUUID().toString())
                            .name(request.getName())
                            .build();
                    franchise.getBranches().add(branch);
                    return franchise;
                })
                .flatMap(franchiseRepository::save)
                .map(this::toFranchiseResponse);
    }

    @Override
    public Mono<FranchiseResponse> updateBranchName(String franchiseId, String branchId, UpdateNameRequest request) {
        log.debug("Updating branch name for branchId: {} in franchiseId: {}", branchId, franchiseId);
        return findFranchiseById(franchiseId)
                .map(franchise -> {
                    findBranch(franchise, branchId).setName(request.getName());
                    return franchise;
                })
                .flatMap(franchiseRepository::save)
                .map(this::toFranchiseResponse);
    }

    // ─── Product operations ───────────────────────────────────────────────────────

    @Override
    public Mono<FranchiseResponse> addProduct(String franchiseId, String branchId, CreateProductRequest request) {
        log.debug("Adding product '{}' to branch id: {}", request.getName(), branchId);
        return findFranchiseById(franchiseId)
                .map(franchise -> {
                    var branch = findBranch(franchise, branchId);
                    var product = Product.builder()
                            .id(UUID.randomUUID().toString())
                            .name(request.getName())
                            .stock(request.getStock())
                            .build();
                    branch.getProducts().add(product);
                    return franchise;
                })
                .flatMap(franchiseRepository::save)
                .map(this::toFranchiseResponse);
    }

    @Override
    public Mono<FranchiseResponse> deleteProduct(String franchiseId, String branchId, String productId) {
        log.debug("Deleting product id: {} from branch id: {}", productId, branchId);
        return findFranchiseById(franchiseId)
                .map(franchise -> {
                    var branch = findBranch(franchise, branchId);
                    boolean removed = branch.getProducts().removeIf(productById(productId));
                    if (!removed) throw new ProductNotFoundException(productId);
                    return franchise;
                })
                .flatMap(franchiseRepository::save)
                .map(this::toFranchiseResponse);
    }

    @Override
    public Mono<FranchiseResponse> updateProductStock(String franchiseId, String branchId, String productId,
                                                       UpdateStockRequest request) {
        log.debug("Updating stock for productId: {} to {}", productId, request.getStock());
        return findFranchiseById(franchiseId)
                .map(franchise -> {
                    findProduct(franchise, branchId, productId).setStock(request.getStock());
                    return franchise;
                })
                .flatMap(franchiseRepository::save)
                .map(this::toFranchiseResponse);
    }

    @Override
    public Mono<FranchiseResponse> updateProductName(String franchiseId, String branchId, String productId,
                                                      UpdateNameRequest request) {
        log.debug("Updating product name for productId: {}", productId);
        return findFranchiseById(franchiseId)
                .map(franchise -> {
                    findProduct(franchise, branchId, productId).setName(request.getName());
                    return franchise;
                })
                .flatMap(franchiseRepository::save)
                .map(this::toFranchiseResponse);
    }

    // ─── Reports ──────────────────────────────────────────────────────────────────

    @Override
    public Flux<TopProductByBranchResponse> getTopProductPerBranch(String franchiseId) {
        log.debug("Getting top product per branch for franchiseId: {}", franchiseId);
        return findFranchiseById(franchiseId)
                .flatMapMany(franchise -> Flux.fromIterable(franchise.getBranches()))
                .flatMap(branch -> Mono.justOrEmpty(
                        branch.getProducts().stream()
                                .max(Comparator.comparingInt(Product::getStock))
                                .map(product -> TopProductByBranchResponse.builder()
                                        .branchId(branch.getId())
                                        .branchName(branch.getName())
                                        .productId(product.getId())
                                        .productName(product.getName())
                                        .stock(product.getStock())
                                        .build())
                ));
    }

    // ─── Private helpers ──────────────────────────────────────────────────────────

    private Mono<Franchise> findFranchiseById(String franchiseId) {
        return franchiseRepository.findById(franchiseId)
                .switchIfEmpty(Mono.error(new FranchiseNotFoundException(franchiseId)));
    }

    private Branch findBranch(Franchise franchise, String branchId) {
        return franchise.getBranches().stream()
                .filter(branchById(branchId))
                .findFirst()
                .orElseThrow(() -> new BranchNotFoundException(branchId));
    }

    private Product findProduct(Franchise franchise, String branchId, String productId) {
        return findBranch(franchise, branchId).getProducts().stream()
                .filter(productById(productId))
                .findFirst()
                .orElseThrow(() -> new ProductNotFoundException(productId));
    }

    private Predicate<Branch> branchById(String branchId) {
        return branch -> branch.getId().equals(branchId);
    }

    private Predicate<Product> productById(String productId) {
        return product -> product.getId().equals(productId);
    }

    // ─── Mappers ──────────────────────────────────────────────────────────────────

    private FranchiseResponse toFranchiseResponse(Franchise franchise) {
        return FranchiseResponse.builder()
                .id(franchise.getId())
                .name(franchise.getName())
                .branches(franchise.getBranches().stream()
                        .map(this::toBranchResponse)
                        .collect(Collectors.toList()))
                .build();
    }

    private BranchResponse toBranchResponse(Branch branch) {
        return BranchResponse.builder()
                .id(branch.getId())
                .name(branch.getName())
                .products(branch.getProducts().stream()
                        .map(this::toProductResponse)
                        .collect(Collectors.toList()))
                .build();
    }

    private ProductResponse toProductResponse(Product product) {
        return ProductResponse.builder()
                .id(product.getId())
                .name(product.getName())
                .stock(product.getStock())
                .build();
    }
}
