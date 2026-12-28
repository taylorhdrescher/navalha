package io.github.taylorhdrescher.navalha.catalog;

import io.github.taylorhdrescher.navalha.config.ShopProperties;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import java.time.Clock;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Endpoints públicos do catálogo: o que a barbearia oferece e quando abre.
 *
 * As respostas usam "DTOs" (records abaixo): só os campos que o front
 * precisa, nunca a entidade do banco inteira.
 */
@RestController
@RequestMapping("/api")
@Tag(name = "Catálogo", description = "Serviços, barbeiros e horário de funcionamento")
public class CatalogController {

	private final BarberRepository barbers;
	private final OfferingRepository offerings;
	private final ShopProperties shop;
	private final Clock clock;

	public CatalogController(BarberRepository barbers, OfferingRepository offerings, ShopProperties shop, Clock clock) {
		this.barbers = barbers;
		this.offerings = offerings;
		this.shop = shop;
		this.clock = clock;
	}

	@GetMapping("/offerings")
	@Operation(summary = "Lista os serviços ativos, do mais barato ao mais caro")
	public List<OfferingResponse> offerings() {
		return offerings.findByActiveTrueOrderByPriceCentsAsc().stream().map(OfferingResponse::from).toList();
	}

	@GetMapping("/barbers")
	@Operation(summary = "Lista os barbeiros ativos")
	public List<BarberResponse> barbers() {
		return barbers.findByActiveTrueOrderByNameAsc().stream().map(BarberResponse::from).toList();
	}

	@GetMapping("/shop")
	@Operation(summary = "Horário de funcionamento e regras de agendamento")
	public ShopResponse shop() {
		return new ShopResponse(
				shop.opensAt().toString(),
				shop.closesAt().toString(),
				shop.openDays().stream().sorted().toList(),
				shop.slotMinutes(),
				shop.bookingWindowDays(),
				shop.customerCancelNoticeMinutes(),
				LocalDate.now(clock));
	}

	public record OfferingResponse(Long id, String name, String description, int durationMinutes, int priceCents) {
		static OfferingResponse from(Offering o) {
			return new OfferingResponse(o.getId(), o.getName(), o.getDescription(), o.getDurationMinutes(), o.getPriceCents());
		}
	}

	public record BarberResponse(Long id, String name, String bio) {
		static BarberResponse from(Barber b) {
			return new BarberResponse(b.getId(), b.getName(), b.getBio());
		}
	}

	public record ShopResponse(
			String opensAt,
			String closesAt,
			List<DayOfWeek> openDays,
			int slotMinutes,
			int bookingWindowDays,
			int customerCancelNoticeMinutes,
			LocalDate today) {
	}
}
