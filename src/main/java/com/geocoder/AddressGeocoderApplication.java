package com.geocoder;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.ConfigurationPropertiesScan;

@SpringBootApplication
@ConfigurationPropertiesScan
public class AddressGeocoderApplication {

    public static void main(String[] args) {
        SpringApplication.run(AddressGeocoderApplication.class, args);
    }
}
