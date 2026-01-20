package com.dyashin.kafkastreams.service;

import com.dyashin.kafkastreams.model.TransactionItem;
import com.dyashin.kafkastreams.model.TransactionRequest;
import com.dyashin.kafkastreams.serdes.TransactionSerde;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.kafka.common.serialization.Serde;
import org.apache.kafka.common.serialization.Serdes;
import org.apache.kafka.connect.json.JsonDeserializer;
import org.apache.kafka.connect.json.JsonSerializer;
import org.apache.kafka.streams.KeyValue;
import org.apache.kafka.streams.StreamsBuilder;
import org.apache.kafka.streams.kstream.Consumed;
import org.apache.kafka.streams.kstream.KStream;
import org.springframework.context.annotation.Bean;
import org.springframework.kafka.annotation.EnableKafkaStreams;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;
import org.springframework.web.servlet.function.ServerResponse;
import tools.jackson.databind.annotation.JsonDeserialize;

import java.util.ArrayList;
import java.util.List;

import static org.apache.logging.log4j.ThreadContext.peek;

@Service
@Slf4j
@RequiredArgsConstructor
@EnableKafkaStreams
public class StreamsService {

    private final KafkaTemplate<String, TransactionRequest> kafkaTemplate;

    public void producer(TransactionRequest messages) {
        kafkaTemplate.send("sourcetopic", 0, null, messages);

    }

//    @KafkaListener(topics = "sourcetopic",groupId = "gr-a")
//    public void  consumer(TransactionRequest messages){
//        System.out.println(messages);
//    }
// Setting the 'addTypeHeaders' flag to false


    @Bean
    public KStream<String, TransactionRequest> getStream(StreamsBuilder builder) {
        KStream<String, TransactionRequest> stream =
                builder.stream("sourcetopic", Consumed.with(Serdes.String(), new TransactionSerde()));

//        stream
//                .filter((key,tx) ->tx.getAmount()>20000)
//                .filterNot((key, tx) -> tx.getAmount() < 10000)
//                .peek((key,tx) ->log.info("foraud alert for {}" ,tx ))
//                .to("sinktopic");
//
//        stream
//                .map((key, tx) ->
//                        KeyValue.pair(tx.getUserId(), tx.getAmount())
//                ).peek((key, value) ->
//                        log.info(" Key: {}, Value: {}", key, value)
//                )
//                .to("sinktopic");
//
//        stream.mapValues(tx -> "Transaction of ₹" + tx.getAmount() + " by user " + tx.getUserId())
//                .peek((key, tx) ->
//                        log.info("User Transaction Summary Value Only: Key: {}, Value: {}", key, tx)
//                );
//
//        stream.flatMap((key,tx)->{
//            List<KeyValue<String, TransactionItem>> result=new ArrayList<>();
//            for(TransactionItem item:tx.getItems()){
//                result.add(KeyValue.pair(tx.getTransactionId(), item));
//            }
//            return result;
//        }).peek((key, item) ->
//                log.info("flatMap ---- Item Purchased: Transaction ID: {}, Item: {}", key, item));


        stream
                .groupBy((key, tx) -> tx.getLocation())
                .count()
                .toStream()
                .peek((loc, count) ->
                        log.info("Location {} has {} transactions", loc, count)
                );

            return stream;


    }


}
