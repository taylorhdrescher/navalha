package io.github.taylorhdrescher.navalha.appointment;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface AppointmentRepository extends JpaRepository<Appointment, Long> {

	/** Horários confirmados do barbeiro que encostam no intervalo [from, to). */
	@Query("""
			select a from Appointment a
			where a.barber.id = :barberId
			  and a.status = io.github.taylorhdrescher.navalha.appointment.AppointmentStatus.CONFIRMED
			  and a.startsAt < :to
			  and a.endsAt > :from
			""")
	List<Appointment> findConfirmedOverlapping(
			@Param("barberId") Long barberId,
			@Param("from") LocalDateTime from,
			@Param("to") LocalDateTime to);

	/** Busca pelo código público, já trazendo barbeiro e serviço junto. */
	@Query("""
			select a from Appointment a
			join fetch a.barber
			join fetch a.offering
			where a.code = :code
			""")
	Optional<Appointment> findByCode(@Param("code") String code);

	/** A agenda inteira de um período, para o painel do dono. */
	@Query("""
			select a from Appointment a
			join fetch a.barber
			join fetch a.offering
			where a.startsAt >= :from and a.startsAt < :to
			order by a.startsAt, a.barber.name
			""")
	List<Appointment> findAgenda(@Param("from") LocalDateTime from, @Param("to") LocalDateTime to);
}
