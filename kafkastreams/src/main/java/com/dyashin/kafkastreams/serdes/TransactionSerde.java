package com.dyashin.kafkastreams.serdes;

import com.dyashin.kafkastreams.model.TransactionRequest;
import org.apache.kafka.common.serialization.Serdes;

public class TransactionSerde  extends Serdes.WrapperSerde<TransactionRequest> {

    public TransactionSerde(){
        super(new TransactionSerializer(),new TransactionDeserializer());
    }
}
