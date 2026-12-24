package com.ifonz.booking_hub.booking;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.atomic.AtomicInteger;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.dao.DataIntegrityViolationException;

import com.ifonz.booking_hub.CleanDatabase;
import com.ifonz.booking_hub.TestcontainersConfiguration;
import com.ifonz.booking_hub.room.Room;
import com.ifonz.booking_hub.room.RoomRepository;

@SpringBootTest
@CleanDatabase
@Import(TestcontainersConfiguration.class)
public class BookingConcurrencyTest {

	@Autowired
	BookingService service;

	@Autowired
	RoomRepository rooms;

	@Autowired
	BookingRepository bookings;
	
	private static Room room;
	
	@Test
	void acceptsOnlyOneOfManySimultaneousBookings() throws Exception {
		room = rooms.save(new Room("Pegasus", 8));
		Long roomId = room.getId();
		var request = new CreateBookingRequest(roomId, "anna@example.com", Instant.parse("2027-01-12T10:00:00Z"),
				Instant.parse("2027-01-12T11:00:00Z"));
		var startSignal = new CountDownLatch(1);
		var accepted = new AtomicInteger();
		
		try (var executor = Executors.newVirtualThreadPerTaskExecutor()) {
			List<Future<?>> attempts = new ArrayList<>();
			for (int i = 0; i < 10; i++) {
				attempts.add(executor.submit(() -> {
					startSignal.await();
					try {
						service.create(request);
						accepted.incrementAndGet();
					} catch (Exception _) {
						
					}
					return null;
				}));
			}
			startSignal.countDown();
			for (var attempt: attempts) {
				attempt.get();
			}
		}
		assertThat(accepted.get()).isEqualTo(1);
	}
	
	@Test
	void databaseRejectsAnOverlappingBooking() {
	    var overlapping = new Booking(room, "luca@example.com",
	        at(LocalTime.of(10, 30)), at(LocalTime.of(11, 30)));

	    assertThatThrownBy(() -> bookings.saveAndFlush(overlapping))
	        .isInstanceOf(DataIntegrityViolationException.class);
	}
	
    private static Instant at(LocalTime time) {
        return LocalDate.of(2027, 1, 12).atTime(time).toInstant(ZoneOffset.UTC);
    }
}
