package com.attendance.config;

import org.opencv.core.Core;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenCVConfig {

    private static final Logger logger = LoggerFactory.getLogger(OpenCVConfig.class);

    @Value("${app.haar-cascade.path}")
    private String haarCascadePath;

    static {
        try {
          //  System.loadLibrary("opencv_java470");
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @Bean
    public String haarCascadePath() {
        return haarCascadePath;
    }
}
