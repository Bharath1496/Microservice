package com.dyashin.kafkastreams.serdes;

import com.dyashin.kafkastreams.model.TransactionRequest;
import org.apache.kafka.common.errors.SerializationException;
import org.apache.kafka.common.serialization.Deserializer;

import org.rocksdb.Transaction;
import tools.jackson.databind.ObjectMapper;

public class TransactionDeserializer implements Deserializer<TransactionRequest> {
    private final ObjectMapper mapper = new ObjectMapper();

    @Override
    public TransactionRequest deserialize(String topic, byte[] bytes) {
        try {
            return mapper.readValue(bytes, TransactionRequest.class);
        } catch (Exception e) {
            throw new SerializationException("Error deserializing Transaction", e);
        }
    }
}