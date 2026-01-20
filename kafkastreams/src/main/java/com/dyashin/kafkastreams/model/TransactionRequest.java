package com.dyashin.kafkastreams.model;

import lombok.*;

import java.util.List;

@Getter
@Setter
@ToString
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TransactionRequest {

    private String transactionId;
    private String userId;
    private Double amount;
    private String location;
    private String type;
    private List<TransactionItem> items;
}
