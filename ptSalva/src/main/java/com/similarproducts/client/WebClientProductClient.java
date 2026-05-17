package com.similarproducts.client;

import com.similarproducts.model.ProductDetail;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.reactive.function.client.WebClientResponseException;

import java.util.List;

@Component
public class WebClientProductClient implements ProductClient {

    private static final ParameterizedTypeReference<List<String>> SIMILAR_IDS_TYPE =
            new ParameterizedTypeReference<>() {};

    private final WebClient webClient;

    public WebClientProductClient(WebClient productWebClient) {
        this.webClient = productWebClient;
    }

    @Override
    public List<String> getSimilarIds(String productId) {
        return exchange("/product/{productId}/similarids", productId, SIMILAR_IDS_TYPE);
    }

    @Override
    public ProductDetail getProduct(String productId) {
        return exchange("/product/{productId}", productId, ProductDetail.class);
    }

    private <T> T exchange(String path, String productId, Class<T> type) {
        try {
            return webClient.get()
                    .uri(path, productId)
                    .retrieve()
                    .bodyToMono(type)
                    .block();
        } catch (WebClientResponseException e) {
            throw new ProductClientException(e.getStatusCode().value(), e.getMessage());
        }
    }

    private <T> T exchange(String path, String productId, ParameterizedTypeReference<T> type) {
        try {
            return webClient.get()
                    .uri(path, productId)
                    .retrieve()
                    .bodyToMono(type)
                    .block();
        } catch (WebClientResponseException e) {
            throw new ProductClientException(e.getStatusCode().value(), e.getMessage());
        }
    }
}
