package com.dyashin.kafkastreams.model;

import lombok.*;

@Getter
@Setter
@ToString
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TransactionItem {

    private String itemId;
    private String name;
    private Double price;
    private Integer quantity;
}