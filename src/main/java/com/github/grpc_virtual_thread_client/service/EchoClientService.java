package com.github.grpc_virtual_thread_client.service;

import com.github.grpc_virtual_thread_client.grpc.EchoReply;
import com.github.grpc_virtual_thread_client.grpc.EchoRequest;
import com.github.grpc_virtual_thread_client.grpc.EchoServiceGrpc;
import com.github.grpc_virtual_thread_client.model.EchoRequestDto;
import com.github.grpc_virtual_thread_client.model.EchoResponseDto;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Slf4j
@Service
public class EchoClientService {

    @Autowired
    private EchoServiceGrpc.EchoServiceBlockingStub echoStub;

    public EchoResponseDto echo(EchoRequestDto dto) {
        Thread current = Thread.currentThread();
        log.info("EchoClientService :: calling gRPC echo message='{}' delay={}ms on thread='{}' virtual={}",
                dto.getMessage(), dto.getDelayMillis(), current.getName(), current.isVirtual());

        EchoReply reply = echoStub.echo(EchoRequest.newBuilder()
                .setMessage(dto.getMessage())
                .setDelayMillis(dto.getDelayMillis())
                .build());

        EchoResponseDto response = new EchoResponseDto();
        response.setMessage(reply.getMessage());
        response.setServerThreadName(reply.getThreadName());
        response.setServerVirtualThread(reply.getVirtualThread());
        response.setDelayMillis(reply.getDelayMillis());
        response.setClientThreadName(current.getName());
        response.setClientVirtualThread(current.isVirtual());
        return response;
    }
}
