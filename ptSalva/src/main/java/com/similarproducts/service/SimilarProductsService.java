package com.similarproducts.service;

import com.similarproducts.client.ProductClient;
import com.similarproducts.client.ProductClientException;
import com.similarproducts.model.ProductDetail;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClientResponseException;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CompletionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

@Service
public class SimilarProductsService {

    private final ProductClient productClient;
    private final ExecutorService executor = Executors.newVirtualThreadPerTaskExecutor();

    public SimilarProductsService(ProductClient productClient) {
        this.productClient = productClient;
    }

    public List<ProductDetail> getSimilarProducts(String productId) {
        List<String> similarIds = productClient.getSimilarIds(productId);

        List<CompletableFuture<ProductDetail>> futures = similarIds.stream()
                .map(id -> CompletableFuture.supplyAsync(() -> productClient.getProduct(id), executor))
                .toList();

        List<ProductDetail> result = new ArrayList<>(similarIds.size());
        for (CompletableFuture<ProductDetail> future : futures) {
            ProductDetail detail = awaitOrSkip(future);
            if (detail != null) {
                result.add(detail);
            }
        }
        return result;
    }

    private ProductDetail awaitOrSkip(CompletableFuture<ProductDetail> future) {
        try {
            return future.join();
        } catch (CompletionException e) {
            RuntimeException critical = propagateIfCritical(e.getCause());
            if (critical != null) {
                throw critical;
            }
            return null;
        }
    }

    private RuntimeException propagateIfCritical(Throwable cause) {
        if (cause instanceof ProductClientException clientException
                && (clientException.isNotFound() || clientException.isServerError())) {
            throw clientException;
        }
        if (cause instanceof WebClientResponseException responseException
                && isCriticalStatus(responseException.getStatusCode().value())) {
            int status = responseException.getStatusCode().value();
            throw new ProductClientException(status, responseException.getMessage());
        }
        return null;
    }

    private static boolean isCriticalStatus(int status) {
        return status == 404 || status >= 500;
    }
}
