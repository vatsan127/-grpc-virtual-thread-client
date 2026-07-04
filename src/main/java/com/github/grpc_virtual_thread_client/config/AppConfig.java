package com.github.grpc_virtual_thread_client.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

@Data
@Configuration
@ConfigurationProperties(prefix = "grpc.client")
public class AppConfig {

    private String echoServerHost = "localhost";
    private int echoServerPort = 9090;

    private boolean grpcDirectExecutorEnabled = false;
    private boolean grpcVirtualThreadEnabled = false;
    private int grpcThreadCount = 8;

    private long clientKeepAliveTimeout = 5000;
    private long grpcShutdownAwaitSeconds = 30;
}
