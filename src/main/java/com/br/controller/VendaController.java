package com.br.controller;

import com.br.model.Cliente;
import com.br.model.ProdutoPrata;
import com.br.model.Venda;
import com.br.repository.ClienteRepository;
import com.br.repository.ProdutoPrataRepository;
import com.br.repository.VendaRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/vendas")
public class VendaController {

    @Autowired
    private VendaRepository vendaRepository;

    @Autowired
    private ProdutoPrataRepository produtoRepository;

    @Autowired
    private ClienteRepository clienteRepository;

    // LISTAR TODAS AS VENDAS
    @GetMapping
    public List<Venda> listar() {
        return vendaRepository.findAll();
    }

    // BUSCAR VENDA POR ID
    @GetMapping("/{id}")
    public Venda buscar(@PathVariable Long id) {
        return vendaRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Venda não encontrada"));
    }
    @GetMapping("/quantidade")
    public long quantidadeVendas() {
        return vendaRepository.count();
    }
    // REALIZAR VENDA (COM REGRA DE NEGÓCIO)
    @PostMapping
    public Venda realizarVenda(@RequestBody Venda venda) {

        // Validação básica (evita NullPointer)
        if (venda.getProduto() == null || venda.getCliente() == null) {
            throw new RuntimeException("Produto e Cliente são obrigatórios");
        }

        // Buscar produto no banco
        ProdutoPrata produto = produtoRepository.findById(venda.getProduto().getId())
                .orElseThrow(() -> new RuntimeException("Produto não encontrado"));

        // Buscar cliente no banco
        Cliente cliente = clienteRepository.findById(venda.getCliente().getId())
                .orElseThrow(() -> new RuntimeException("Cliente não encontrado"));

        // Verificar estoque
        if (produto.getEstoque() <= 0) {
            throw new RuntimeException("Produto sem estoque");
        }

        // Diminuir estoque
        produto.setEstoque(produto.getEstoque() - 1);
        produtoRepository.save(produto);

        // Garantir dados corretos na venda
        venda.setProduto(produto);
        venda.setCliente(cliente);

        // Salvar venda
        return vendaRepository.save(venda);
    }

    // ATUALIZAR VENDA
    @PutMapping("/{id}")
    public Venda atualizar(@PathVariable Long id, @RequestBody Venda venda) {

        vendaRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Venda não encontrada"));

        venda.setId(id);
        return vendaRepository.save(venda);
    }

    // DELETAR VENDA
    @DeleteMapping("/{id}")
    public void deletar(@PathVariable Long id) {

        vendaRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Venda não encontrada"));

        vendaRepository.deleteById(id);
    }

    // TESTE RÁPIDO
    @GetMapping("/teste")
    public String teste() {
        return "OK";
    }
}