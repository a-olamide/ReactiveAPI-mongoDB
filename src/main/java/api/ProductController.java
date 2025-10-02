package api;

import model.Product;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.util.UriComponentsBuilder;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import service.ProductService;

@RestController
@RequestMapping("/api/products")
public class ProductController {
    @Autowired
    private ProductService productService;

    @GetMapping("/__ping")
    public String ping() { return "ok"; }

    @GetMapping
    public Flux<Product> getAllProducts() {
        return productService.findAllProducts();
    }

    @GetMapping("/{id}")
    public Mono<ResponseEntity<Product>> getProductById(@PathVariable String id) {
        return productService.findProductById(id)
                .map(product -> ResponseEntity.ok().body(product))
                .defaultIfEmpty(ResponseEntity.notFound().build());
    }

    @PostMapping
    public Mono<ResponseEntity<Product>> addProduct(@RequestBody Mono<Product> productMono,
                                                    UriComponentsBuilder uriBuilder) {
        return productMono
                .flatMap(product -> productService.saveProduct(product))
                .map(saved -> {
                    var location = uriBuilder
                            .path("/api/products/{id}")
                            .build(saved.getId());
                    return ResponseEntity.created(location).body(saved);
                });
    }

    @PutMapping("/{id}")
    public Mono<ResponseEntity<Product>> updateProduct(@PathVariable String id, @RequestBody Mono<Product> productMono) {
        return productService.findProductById(id)
                .flatMap(prd -> productMono
                .map(body -> {
                    body.setId(id);
                    return body;
                })
                .flatMap(updatedPrd -> productService.updateProduct(id,updatedPrd))
                        .map(ResponseEntity::ok))
                .defaultIfEmpty(ResponseEntity.notFound().build());

    }

    @DeleteMapping("/{id}")
    public Mono<ResponseEntity<Void>> deleteProduct(@PathVariable String id) {
        return productService.findProductById(id)
                .flatMap(existing ->
                        productService.deleteProduct(id)
                                .then(Mono.just(ResponseEntity.noContent().<Void>build()))
                )
                .defaultIfEmpty(ResponseEntity.notFound().build());
    }

}
