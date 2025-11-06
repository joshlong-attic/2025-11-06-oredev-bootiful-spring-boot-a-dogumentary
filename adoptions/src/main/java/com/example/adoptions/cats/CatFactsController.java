package com.example.adoptions.cats;

import org.springframework.resilience.annotation.ConcurrencyLimit;
import org.springframework.resilience.annotation.EnableResilientMethods;
import org.springframework.resilience.annotation.Retryable;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.service.annotation.GetExchange;
import org.springframework.web.service.registry.ImportHttpServices;

import java.util.Collection;
import java.util.concurrent.atomic.AtomicInteger;

@EnableResilientMethods
@ImportHttpServices(CatFactsClient.class)
@Controller
@ResponseBody
class CatFactsController {

    private final CatFactsClient catFactsClient;

    private final AtomicInteger counter = new AtomicInteger(0);

    CatFactsController(CatFactsClient catFactsClient) {
        this.catFactsClient = catFactsClient;
    }

    @ConcurrencyLimit(10)
    @Retryable(maxAttempts = 4, includes = IllegalStateException.class)
    @GetMapping("/cats/facts")
    Collection<CatFact> getCatFacts() {
        if (counter.incrementAndGet() < 4) {
            IO.println("oops!");
            throw new IllegalStateException("oops!");
        }
        IO.println("yay");
        return this.catFactsClient.facts().facts();
    }

}

record CatFact(String fact) {
}

record CatFacts(Collection<CatFact> facts) {
}

interface CatFactsClient {

    @GetExchange("https://www.catfacts.net/api")
    CatFacts facts();
}
