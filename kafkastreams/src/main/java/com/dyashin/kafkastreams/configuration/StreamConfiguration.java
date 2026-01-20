package com.dyashin.kafkastreams.configuration;

import org.apache.kafka.clients.admin.NewTopic;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;


@Configuration
public class StreamConfiguration {

    @Bean
    public NewTopic topic(){
        return new NewTopic("sourcetopic",1,(short) 1);
    }

    @Bean
    public NewTopic sinktopic(){
        return new NewTopic("sinktopic",1,(short) 1);
    }
}
