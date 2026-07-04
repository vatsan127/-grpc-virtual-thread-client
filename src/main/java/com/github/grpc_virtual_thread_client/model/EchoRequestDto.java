package com.github.grpc_virtual_thread_client.model;

import lombok.Data;

@Data
public class EchoRequestDto {
    private String message;
    private long delayMillis;
}
