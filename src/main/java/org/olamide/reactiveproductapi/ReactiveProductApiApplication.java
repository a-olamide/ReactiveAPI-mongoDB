package org.olamide.reactiveproductapi;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.data.mongodb.repository.config.EnableReactiveMongoRepositories;

@SpringBootApplication(scanBasePackages = {
        "org.olamide.reactiveproductapi",  // main app package
        "api", "service", "repo", "model"  // your sibling packages
})
@EnableReactiveMongoRepositories(basePackages = { "repo" })
public class ReactiveProductApiApplication {

    public static void main(String[] args) {
        SpringApplication.run(ReactiveProductApiApplication.class, args);
    }

}
