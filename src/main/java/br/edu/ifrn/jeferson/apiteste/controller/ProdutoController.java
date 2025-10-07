package br.edu.ifrn.jeferson.apiteste.controller;

import br.edu.ifrn.jeferson.apiteste.models.Produto;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicLong;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/produtos")
public class ProdutoController {
    private ArrayList<Produto> lista = new ArrayList<>();
    private AtomicLong contador = new AtomicLong(1);

    @GetMapping
    public ResponseEntity<List<Produto>> listarTodos() {
        return ResponseEntity.ok(lista);
    }

    @PostMapping
    public ResponseEntity<Produto> adicionar(@RequestBody Produto produto) {
        produto.setId(contador.getAndIncrement());
        lista.add(produto);
        return ResponseEntity.status(HttpStatus.CREATED).body(produto);
    }

    @GetMapping("/{id}")
    public ResponseEntity<Produto> listarPorId(@PathVariable long id) {
        Optional<Produto> produtoOpt = lista.stream().filter(p ->p.getId().equals(id)).findFirst();

        return produtoOpt.map(ResponseEntity::ok).orElse(ResponseEntity.notFound().build());
    }

    @PutMapping("/{id}")
    public ResponseEntity<Produto> atualizar(@PathVariable Long id, @RequestBody Produto produtoAtualizado) {
        Optional<Produto> produtoOpt = lista.stream().filter(p -> p.getId().equals(id)).findFirst();

        if (produtoOpt.isPresent()) {
            Produto produto = produtoOpt.get();
            produto.setNome(produtoAtualizado.getNome());
            produto.setPreco(produtoAtualizado.getPreco());
            produto.setQuantidade(produtoAtualizado.getQuantidade());
            return ResponseEntity.ok(produto);
        } else {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
        }
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deletar(@PathVariable Long id) {
        boolean deletado = lista.removeIf(p -> p.getId().equals(id));

        if (deletado) {
            return ResponseEntity.status(HttpStatus.NO_CONTENT).build();
        } else {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
        }
    }

    @GetMapping("/search")
    public ResponseEntity<List<Produto>> buscarProduto(@RequestParam String nome) {
        List<Produto> resultado = lista.stream()
                .filter(p -> p.getNome().toLowerCase().contains(nome.toLowerCase())).collect(Collectors.toList());
        return ResponseEntity.ok(resultado);
    }
}
