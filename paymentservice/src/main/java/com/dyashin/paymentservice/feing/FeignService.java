package com.dyashin.paymentservice.feing;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;

import com.dyashin.paymentservice.dto.OrderRequestDTO;
import com.dyashin.paymentservice.dto.OrderResponseDTO;


@FeignClient(name = "NOTIFICATIONSERVICE",url = "http://localhost:8080") 
public interface FeignService {

    @PostMapping("/notification/message")
    OrderResponseDTO getNotificationMessage(@RequestBody OrderRequestDTO paymentRequest,
                                                @RequestParam Long orderId);
}
