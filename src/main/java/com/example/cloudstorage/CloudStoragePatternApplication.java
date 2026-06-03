package com.example.cloudstorage;

import com.example.cloudstorage.config.XmlPropertySourceFactory;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.ConfigurationPropertiesScan;
import org.springframework.context.annotation.PropertySource;

@SpringBootApplication
@ConfigurationPropertiesScan
@PropertySource(value = "classpath:application.xml", factory = XmlPropertySourceFactory.class)
public class CloudStoragePatternApplication {

    public static void main(String[] args) {
        SpringApplication.run(CloudStoragePatternApplication.class, args);
    }
}
