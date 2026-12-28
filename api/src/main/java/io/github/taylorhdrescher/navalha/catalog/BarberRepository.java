package io.github.taylorhdrescher.navalha.catalog;

import jakarta.persistence.LockModeType;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

/**
 * Acesso à tabela de barbeiros. O Spring Data cria a implementação
 * sozinho a partir do nome dos métodos.
 */
public interface BarberRepository extends JpaRepository<Barber, Long> {

	List<Barber> findByActiveTrueOrderByNameAsc();

	/**
	 * Busca o barbeiro TRAVANDO a linha dele no banco (SELECT ... FOR UPDATE)
	 * até o fim da transação.
	 *
	 * É assim que evitamos dois clientes pegarem o mesmo horário: se duas
	 * pessoas tentam agendar com o mesmo barbeiro ao mesmo tempo, a segunda
	 * espera a primeira terminar e, quando confere a agenda, já enxerga o
	 * horário ocupado.
	 */
	@Lock(LockModeType.PESSIMISTIC_WRITE)
	@Query("select b from Barber b where b.id = :id")
	Optional<Barber> findByIdForUpdate(@Param("id") Long id);
}
