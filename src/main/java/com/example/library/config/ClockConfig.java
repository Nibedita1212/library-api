package com.example.library.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.time.Clock;
import java.time.ZoneId;

@Configuration
public class ClockConfig {

    /**
     * All "today" calculations use this clock, so the result does not depend on
     * the server's default timezone (EC2 and Docker usually run in UTC).
     */
    @Bean
    public Clock clock(@Value("${library.timezone}") String timezone) {
        return Clock.system(ZoneId.of(timezone));
    }
}
