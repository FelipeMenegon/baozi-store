package br.com.baozistore.controller;

import java.util.List;
import java.util.Optional;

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

import br.com.baozistore.model.Cliente;
import br.com.baozistore.model.Pedido;
import br.com.baozistore.model.Produto;
import br.com.baozistore.repository.ClienteRepository;
import br.com.baozistore.repository.PedidoRepository;
import br.com.baozistore.repository.ProdutoRepository;

@RestController
@RequestMapping("/pedidos")
public class PedidoController {

	private final PedidoRepository pedidoRepository;
	private final ClienteRepository clienteRepository;
	private final ProdutoRepository produtoRepository;

	public PedidoController(PedidoRepository pedidoRepository, ClienteRepository clienteRepository,
			ProdutoRepository produtoRepository) {
		this.pedidoRepository = pedidoRepository;
		this.clienteRepository = clienteRepository;
		this.produtoRepository = produtoRepository;
	}

	/*
	 * Exemplo de JSON:
	 * { "cliente": { "id": 1 }, "produto": { "id": 1 }, "quantidade": 6 }
	 */
	@PostMapping
	public ResponseEntity<?> criar(@RequestBody Pedido pedido) {
		String erro = validar(pedido);
		if (erro != null) {
			return ResponseEntity.badRequest().body(erro);
		}

		Optional<Cliente> cliente = clienteRepository.findById(pedido.getCliente().getId());
		Optional<Produto> produto = produtoRepository.findById(pedido.getProduto().getId());
		if (cliente.isEmpty()) {
			return ResponseEntity.badRequest().body("Cliente nao encontrado");
		}
		if (produto.isEmpty()) {
			return ResponseEntity.badRequest().body("Produto nao encontrado");
		}

		pedido.setId(null);
		pedido.setCliente(cliente.get());
		pedido.setProduto(produto.get());
		Pedido salvo = pedidoRepository.save(pedido);
		return ResponseEntity.status(HttpStatus.CREATED).body(salvo);
	}

	@GetMapping
	public List<Pedido> listarTodos() {
		return pedidoRepository.findAll();
	}

	@GetMapping("/{id}")
	public ResponseEntity<Pedido> buscarPorId(@PathVariable Long id) {
		return pedidoRepository.findById(id)
				.map(ResponseEntity::ok)
				.orElse(ResponseEntity.notFound().build());
	}

	@PutMapping("/{id}")
	public ResponseEntity<?> atualizar(@PathVariable Long id, @RequestBody Pedido dados) {
		Optional<Pedido> existente = pedidoRepository.findById(id);
		if (existente.isEmpty()) {
			return ResponseEntity.notFound().build();
		}
		String erro = validar(dados);
		if (erro != null) {
			return ResponseEntity.badRequest().body(erro);
		}

		Optional<Cliente> cliente = clienteRepository.findById(dados.getCliente().getId());
		Optional<Produto> produto = produtoRepository.findById(dados.getProduto().getId());
		if (cliente.isEmpty() || produto.isEmpty()) {
			return ResponseEntity.badRequest().body("Cliente ou produto nao encontrado");
		}

		Pedido pedido = existente.get();
		pedido.setCliente(cliente.get());
		pedido.setProduto(produto.get());
		pedido.setQuantidade(dados.getQuantidade());
		return ResponseEntity.ok(pedidoRepository.save(pedido));
	}

	@DeleteMapping("/{id}")
	public ResponseEntity<Void> apagar(@PathVariable Long id) {
		if (!pedidoRepository.existsById(id)) {
			return ResponseEntity.notFound().build();
		}
		pedidoRepository.deleteById(id);
		return ResponseEntity.noContent().build();
	}

	private String validar(Pedido pedido) {
		if (pedido.getCliente() == null || pedido.getCliente().getId() == null) {
			return "Informe o id do cliente";
		}
		if (pedido.getProduto() == null || pedido.getProduto().getId() == null) {
			return "Informe o id do produto";
		}
		if (pedido.getQuantidade() == null || pedido.getQuantidade() <= 0) {
			return "Quantidade precisa ser maior que zero";
		}
		return null;
	}
}
