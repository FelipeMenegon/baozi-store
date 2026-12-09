package br.com.baozistore.controller;

import java.time.LocalDate;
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

import br.com.baozistore.model.Cliente;
import br.com.baozistore.repository.ClienteRepository;
import br.com.baozistore.repository.PedidoRepository;

@RestController
@RequestMapping("/clientes")
public class ClienteController {

	private final ClienteRepository clienteRepository;
	private final PedidoRepository pedidoRepository;

	public ClienteController(ClienteRepository clienteRepository, PedidoRepository pedidoRepository) {
		this.clienteRepository = clienteRepository;
		this.pedidoRepository = pedidoRepository;
	}

	@PostMapping
	public ResponseEntity<Cliente> criar(@RequestBody Cliente cliente) {
		cliente.setId(null);
		// se nao mandar a data, considera que virou cliente hoje
		if (cliente.getClienteDesde() == null) {
			cliente.setClienteDesde(LocalDate.now());
		}
		Cliente salvo = clienteRepository.save(cliente);
		return ResponseEntity.status(HttpStatus.CREATED).body(salvo);
	}

	@GetMapping
	public List<Cliente> listarTodos() {
		return clienteRepository.findAll();
	}

	@GetMapping("/{id}")
	public ResponseEntity<Cliente> buscarPorId(@PathVariable Long id) {
		return clienteRepository.findById(id)
				.map(ResponseEntity::ok)
				.orElse(ResponseEntity.notFound().build());
	}

	@PutMapping("/{id}")
	public ResponseEntity<Cliente> atualizar(@PathVariable Long id, @RequestBody Cliente dados) {
		return clienteRepository.findById(id).map(cliente -> {
			cliente.setNome(dados.getNome());
			cliente.setClienteDesde(dados.getClienteDesde());
			return ResponseEntity.ok(clienteRepository.save(cliente));
		}).orElse(ResponseEntity.notFound().build());
	}

	@DeleteMapping("/{id}")
	public ResponseEntity<String> apagar(@PathVariable Long id) {
		if (!clienteRepository.existsById(id)) {
			return ResponseEntity.notFound().build();
		}
		if (pedidoRepository.existsByClienteId(id)) {
			return ResponseEntity.status(HttpStatus.CONFLICT)
					.body("Cliente possui pedidos cadastrados, apague os pedidos antes.");
		}
		clienteRepository.deleteById(id);
		return ResponseEntity.noContent().build();
	}
}
