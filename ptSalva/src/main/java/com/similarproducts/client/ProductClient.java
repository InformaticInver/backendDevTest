package com.similarproducts.client;

import com.similarproducts.model.ProductDetail;

import java.util.List;

public interface ProductClient {

    List<String> getSimilarIds(String productId);

    ProductDetail getProduct(String productId);
}
