package com.example.bankcards.controller;

import com.example.bankcards.dto.request.TransferRequest;
import com.example.bankcards.entity.User;
import com.example.bankcards.security.CustomUserDetails;
import com.example.bankcards.service.TransferService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.ResponseEntity;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class TransferControllerTest {

    @Mock
    private TransferService transferService;

    @InjectMocks
    private TransferController transferController;

    @Test
    void transfer_shouldReturnOkResponse() {
        User user = new User();
        user.setId(1L);
        CustomUserDetails userDetails = new CustomUserDetails(user);
        TransferRequest request = new TransferRequest(1L, 2L, BigDecimal.valueOf(100));
        doNothing().when(transferService).transfer(userDetails.getUser(), request);
        ResponseEntity<Void> response = transferController.transfer(request, userDetails);
        assertThat(response.getStatusCode().value()).isEqualTo(200);
        verify(transferService).transfer(userDetails.getUser(), request);
    }
}
