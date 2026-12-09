package br.com.baozistore.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import br.com.baozistore.model.Produto;
import br.com.baozistore.repository.PedidoRepository;
import br.com.baozistore.repository.ProdutoRepository;

@RestController
@RequestMapping("/produtos")
public class ProdutoController {

	private final ProdutoRepository produtoRepository;
	private final PedidoRepository pedidoRepository;

	public ProdutoController(ProdutoRepository produtoRepository, PedidoRepository pedidoRepository) {
		this.produtoRepository = produtoRepository;
		this.pedidoRepository = pedidoRepository;
	}

	@PostMapping
	public ResponseEntity<Produto> criar(@RequestBody Produto produto) {
		produto.setId(null);
		if (produto.getEstoque() == null) {
			produto.setEstoque(true);
		}
		Produto salvo = produtoRepository.save(produto);
		return ResponseEntity.status(HttpStatus.CREATED).body(salvo);
	}

	@GetMapping
	public List<Produto> listarTodos() {
		return produtoRepository.findAll();
	}

	@GetMapping("/{id}")
	public ResponseEntity<Produto> buscarPorId(@PathVariable Long id) {
		return produtoRepository.findById(id)
				.map(ResponseEntity::ok)
				.orElse(ResponseEntity.notFound().build());
	}

	@PutMapping("/{id}")
	public ResponseEntity<Produto> atualizar(@PathVariable Long id, @RequestBody Produto dados) {
		return produtoRepository.findById(id).map(produto -> {
			produto.setNome(dados.getNome());
			produto.setPreco(dados.getPreco());
			produto.setEstoque(dados.getEstoque());
			return ResponseEntity.ok(produtoRepository.save(produto));
		}).orElse(ResponseEntity.notFound().build());
	}

	@DeleteMapping("/{id}")
	public ResponseEntity<String> apagar(@PathVariable Long id) {
		if (!produtoRepository.existsById(id)) {
			return ResponseEntity.notFound().build();
		}
		if (pedidoRepository.existsByProdutoId(id)) {
			return ResponseEntity.status(HttpStatus.CONFLICT)
					.body("Produto ja foi usado em pedidos, apague os pedidos antes.");
		}
		produtoRepository.deleteById(id);
		return ResponseEntity.noContent().build();
	}
}
