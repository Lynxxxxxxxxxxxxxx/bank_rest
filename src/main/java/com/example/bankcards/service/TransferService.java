package com.example.bankcards.service;

import com.example.bankcards.dto.request.TransferRequest;
import com.example.bankcards.entity.User;

public interface TransferService {
    void transfer(User user, TransferRequest request);


}
