package com.exemplo.apiprodutos.controller;

import com.exemplo.apiprodutos.model.Produto;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;

@RestController
@RequestMapping("/produtos")
public class ProdutoController {

    private static final List<Produto> produtos = new ArrayList<>();
    private static final AtomicInteger sequence = new AtomicInteger(0);

    static {
        produtos.add(new Produto(sequence.incrementAndGet(), "Mouse", 80.0));
        produtos.add(new Produto(sequence.incrementAndGet(), "Teclado", 150.0));
        produtos.add(new Produto(sequence.incrementAndGet(), "Monitor", 900.0));
    }

    @GetMapping
    public ResponseEntity<List<Produto>> listarProdutos() {
        return ResponseEntity.ok(produtos);
    }

    @GetMapping("/{id}")
    public ResponseEntity<Produto> buscarPorId(@PathVariable Integer id) {
        return produtos.stream()
                .filter(p -> p.getId().equals(id))
                .findFirst()
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping
    public ResponseEntity<Produto> criarProduto(@RequestBody Produto novoProduto) {
        novoProduto.setId(sequence.incrementAndGet());
        produtos.add(novoProduto);
        return ResponseEntity.status(HttpStatus.CREATED).body(novoProduto);
    }

    @PatchMapping("/{id}")
    public ResponseEntity<Produto> atualizarProduto(
            @PathVariable Integer id,
            @RequestBody Produto produtoAtualizado) {

        for (Produto p : produtos) {
            if (p.getId().equals(id)) {
                if (produtoAtualizado.getNome() != null) {
                    p.setNome(produtoAtualizado.getNome());
                }
                if (produtoAtualizado.getPreco() != null) {
                    p.setPreco(produtoAtualizado.getPreco());
                }
                return ResponseEntity.ok(p);
            }
        }
        return ResponseEntity.notFound().build();
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deletarProduto(@PathVariable Integer id) {
        boolean removido = produtos.removeIf(p -> p.getId().equals(id));

        if (removido) {
            return ResponseEntity.noContent().build();
        } else {
            return ResponseEntity.notFound().build();
        }
    }
}
