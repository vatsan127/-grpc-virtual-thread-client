package com.github.grpc_virtual_thread_client.config;

import com.github.grpc_virtual_thread_client.grpc.EchoServiceGrpc;
import io.grpc.ManagedChannel;
import io.grpc.ManagedChannelBuilder;
import jakarta.annotation.PreDestroy;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

@Configuration
@Slf4j
public class GrpcChannelConfig {

    @Autowired
    private AppConfig appConfig;

    private ManagedChannel echoChannel;
    private ExecutorService channelExecutor;

    private ManagedChannel build(String host, int port) {
        ManagedChannelBuilder<?> builder = ManagedChannelBuilder.forAddress(host, port)
                .usePlaintext()
                .keepAliveTimeout(appConfig.getClientKeepAliveTimeout(), TimeUnit.MILLISECONDS);

        String executorType;
        if (appConfig.isGrpcDirectExecutorEnabled()) {
            builder.directExecutor();
            executorType = "direct";
        } else if (appConfig.isGrpcVirtualThreadEnabled()) {
            channelExecutor = Executors.newVirtualThreadPerTaskExecutor();
            builder.executor(channelExecutor);
            executorType = "virtualThread";
        } else {
            channelExecutor = Executors.newFixedThreadPool(appConfig.getGrpcThreadCount());
            builder.executor(channelExecutor);
            executorType = "fixedThreadPool";
        }

        ManagedChannel channel = builder.build();
        channel.getState(true);
        log.info("GrpcChannelConfig :: initialized gRPC channel to {}:{} (executor={})", host, port, executorType);
        return channel;
    }

    @Bean
    public EchoServiceGrpc.EchoServiceBlockingStub echoStub() {
        echoChannel = build(appConfig.getEchoServerHost(), appConfig.getEchoServerPort());
        return EchoServiceGrpc.newBlockingStub(echoChannel);
    }

    @PreDestroy
    public void shutdown() {
        long awaitSeconds = appConfig.getGrpcShutdownAwaitSeconds() > 0 ? appConfig.getGrpcShutdownAwaitSeconds() : 30;
        log.info("GrpcChannelConfig :: shutting down gRPC channel, awaiting up to {}s for termination", awaitSeconds);
        if (echoChannel != null) {
            try {
                echoChannel.shutdown();
                if (!echoChannel.awaitTermination(awaitSeconds, TimeUnit.SECONDS)) {
                    log.warn("GrpcChannelConfig :: channel did not terminate within {}s, forcing shutdown", awaitSeconds);
                    echoChannel.shutdownNow();
                }
            } catch (InterruptedException e) {
                log.warn("GrpcChannelConfig :: interrupted while awaiting channel termination, forcing shutdown", e);
                echoChannel.shutdownNow();
                Thread.currentThread().interrupt();
            }
        }
        if (channelExecutor != null) {
            channelExecutor.shutdown();
            try {
                if (!channelExecutor.awaitTermination(awaitSeconds, TimeUnit.SECONDS)) {
                    channelExecutor.shutdownNow();
                }
            } catch (InterruptedException e) {
                channelExecutor.shutdownNow();
                Thread.currentThread().interrupt();
            }
        }
        log.info("GrpcChannelConfig :: gRPC channel shutdown complete");
    }
}
