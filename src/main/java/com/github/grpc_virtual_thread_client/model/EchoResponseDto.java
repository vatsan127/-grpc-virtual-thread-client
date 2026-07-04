package com.github.grpc_virtual_thread_client.model;

import lombok.Data;

@Data
public class EchoResponseDto {
    private String message;
    private String serverThreadName;
    private boolean serverVirtualThread;
    private long delayMillis;
    private String clientThreadName;
    private boolean clientVirtualThread;
}
