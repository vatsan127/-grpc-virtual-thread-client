package com.github.grpc_virtual_thread_client.controller;

import com.github.grpc_virtual_thread_client.model.EchoRequestDto;
import com.github.grpc_virtual_thread_client.model.EchoResponseDto;
import com.github.grpc_virtual_thread_client.service.EchoClientService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/echo")
public class EchoController {

    @Autowired
    private EchoClientService echoClientService;

    @PostMapping
    public EchoResponseDto echo(@RequestBody EchoRequestDto request) {
        return echoClientService.echo(request);
    }
}
