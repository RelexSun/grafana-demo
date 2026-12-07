package com.example.demo;

import io.micrometer.core.instrument.Counter;
import io.micrometer.core.instrument.MeterRegistry;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.client.RestClient;
import org.springframework.web.server.ResponseStatusException;

import java.util.Map;
import java.util.concurrent.ThreadLocalRandom;

@RestController
@RequestMapping("/api")
public class DemoController {

    private static final Logger log = LoggerFactory.getLogger(DemoController.class);

    private final Counter ordersCreated;
    private final RestClient restClient;

    // RestClient.Builder (injected by Spring) is auto-instrumented for tracing
    public DemoController(MeterRegistry registry, RestClient.Builder builder) {
        this.ordersCreated = Counter.builder("orders.created")
                .description("Number of demo orders created")
                .register(registry);
        this.restClient = builder.baseUrl("http://localhost:8080").build();
    }

    @GetMapping("/hello")
    public Map<String, String> hello() {
        log.info("hello endpoint called");
        return Map.of("message", "hello");
    }

    @GetMapping("/slow")
    public Map<String, Object> slow() throws InterruptedException {
        long ms = ThreadLocalRandom.current().nextLong(100, 1500);
        log.info("slow endpoint sleeping for {} ms", ms);
        Thread.sleep(ms);
        return Map.of("sleptMs", ms);
    }

    @GetMapping("/error")
    public Map<String, String> error() {
        if (ThreadLocalRandom.current().nextInt(100) < 50) {
            log.error("simulated failure in /api/error");
            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "boom");
        }
        log.warn("/api/error got lucky this time");
        return Map.of("message", "lucky");
    }

    @GetMapping("/order")
    public Map<String, Object> order() {
        ordersCreated.increment();
        log.info("order created");
        return Map.of("status", "created");
    }

    // Calls itself over HTTP so you get a multi-span trace
    @GetMapping("/chain")
    public Map<String, Object> chain() {
        log.info("chain endpoint calling /api/hello and /api/slow");
        String hello = restClient.get().uri("/api/hello").retrieve().body(String.class);
        String slow = restClient.get().uri("/api/slow").retrieve().body(String.class);
        return Map.of("hello", hello, "slow", slow);
    }
}
