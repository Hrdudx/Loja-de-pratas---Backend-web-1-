package com.br.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import com.br.model.ProdutoPrata;
import com.br.repository.ProdutoPrataRepository;

@RestController
@RequestMapping("/produtos")
public class ProdutoPrataController {

    @Autowired
    private ProdutoPrataRepository repository;

    // LISTAR TODOS OS PRODUTOS
    @GetMapping
    public List<ProdutoPrata> listar(){
        return repository.findAll();
    }

    // BUSCAR PRODUTO POR ID
    @GetMapping("/{id}")
    public ProdutoPrata buscar(@PathVariable Long id){
        return repository.findById(id)
                .orElseThrow(() -> new RuntimeException("Produto não encontrado"));
    }

    // INSERIR NOVO PRODUTO
    @PostMapping
    public ProdutoPrata salvar(@RequestBody ProdutoPrata produto){

        // Validação simples
        if(produto.getNome() == null || produto.getNome().isEmpty()){
            throw new RuntimeException("O nome do produto é obrigatório");
        }

        return repository.save(produto);
    }

    // ATUALIZAR PRODUTO EXISTENTE
    @PutMapping("/{id}")
    public ProdutoPrata atualizar(@PathVariable Long id, @RequestBody ProdutoPrata produto){

        // Verifica se o produto existe antes de atualizar
        repository.findById(id)
                .orElseThrow(() -> new RuntimeException("Produto não encontrado"));

        produto.setId(id);
        return repository.save(produto);
    }

    // DELETAR PRODUTO
    @DeleteMapping("/{id}")
    public void deletar(@PathVariable Long id){

        // Verifica se existe antes de deletar
        repository.findById(id)
                .orElseThrow(() -> new RuntimeException("Produto não encontrado"));

        repository.deleteById(id);
    }
}