package br.com.baozistore.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import br.com.baozistore.model.Pedido;

@Repository
public interface PedidoRepository extends JpaRepository<Pedido, Long> {

	// usados pra nao deixar apagar cliente/produto que ja tem pedido
	boolean existsByClienteId(Long clienteId);

	boolean existsByProdutoId(Long produtoId);
}
