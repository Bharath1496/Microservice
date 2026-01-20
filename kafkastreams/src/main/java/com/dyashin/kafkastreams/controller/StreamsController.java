package com.dyashin.kafkastreams.controller;

import com.dyashin.kafkastreams.model.TransactionRequest;
import com.dyashin.kafkastreams.service.StreamsService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/v1/streams")
@RequiredArgsConstructor
public class StreamsController {

    private final StreamsService streamsService;

    @PostMapping("/send")
    public String senMessage(@RequestBody  List<TransactionRequest> messages){
        for(TransactionRequest request : messages) {
            streamsService.producer(request);
        }
        return "success";
    }

}
