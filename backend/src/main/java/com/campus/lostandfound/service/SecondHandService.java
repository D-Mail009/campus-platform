package com.campus.lostandfound.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.campus.lostandfound.dto.SecondHandItemRequest;
import com.campus.lostandfound.dto.SecondHandTransactionRequest;
import com.campus.lostandfound.dto.TransactionRateRequest;
import com.campus.lostandfound.entity.SecondHandItem;
import com.campus.lostandfound.entity.SecondHandTransaction;

import java.util.List;

public interface SecondHandService {
    
    SecondHandItem createItem(Long userId, SecondHandItemRequest request);
    
    void updateItem(Long userId, Long itemId, SecondHandItemRequest request);
    
    void deleteItem(Long userId, Long itemId);
    
    SecondHandItem getItemById(Long itemId);
    
    Page<SecondHandItem> getItemList(Integer page, Integer size, String category, String keyword, 
                                      String priceMin, String priceMax, String sortBy, String status);
    
    Page<SecondHandItem> searchItems(String keyword, Integer page, Integer size);
    
    void publishItem(Long userId, Long itemId);
    
    void offShelfItem(Long userId, Long itemId);
    
    void approveItem(Long itemId);
    
    void rejectItem(Long itemId, String reason);
    
    List<String> uploadImages(Long itemId, List<byte[]> images) throws Exception;
    
    void createTransaction(Long buyerId, SecondHandTransactionRequest request);
    
    SecondHandTransaction getTransactionById(Long transactionId);
    
    void confirmTransaction(Long userId, Long transactionId);
    
    void cancelTransaction(Long userId, Long transactionId);
    
    void rateTransaction(Long userId, Long transactionId, TransactionRateRequest request, boolean isBuyer);
    
    Page<SecondHandTransaction> getBuyerTransactions(Long buyerId, Integer page, Integer size);
    
    Page<SecondHandTransaction> getSellerTransactions(Long sellerId, Integer page, Integer size);
    
    void addFavorite(Long userId, Long itemId);
    
    void removeFavorite(Long userId, Long itemId);
    
    List<Long> getUserFavorites(Long userId);
    
    boolean isFavorited(Long userId, Long itemId);
    
    Page<SecondHandItem> getFavoriteItems(Long userId, Integer page, Integer size);
}
