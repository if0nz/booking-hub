package com.ifonz.booking_hub.booking;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.time.Instant;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.context.annotation.Import;
import org.springframework.dao.DataIntegrityViolationException;

import com.ifonz.booking_hub.CleanDatabase;
import com.ifonz.booking_hub.TestcontainersConfiguration;
import com.ifonz.booking_hub.room.Room;
import com.ifonz.booking_hub.room.RoomRepository;

import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;

@DataJpaTest
@CleanDatabase
@Import(TestcontainersConfiguration.class)
public class BookingRepositoryTest {

	@Autowired
	RoomRepository rooms;
	
	@Autowired
	BookingRepository bookings;
	
	@PersistenceContext
	EntityManager em;
	
    @Test
    void savesBookingWithRoomAndDefaultStatus() {
        Room room = rooms.save(new Room("Aurora", 8));
        Instant start = Instant.parse("2027-01-12T09:00:00Z");
        Booking saved = bookings.save(
                new Booking(room, "anna@example.com", start, start.plusSeconds(3600)));
        em.flush();
        em.clear();
        
        Booking found = bookings.findById(saved.getId()).orElseThrow();

        assertThat(found.getStatus()).isEqualTo(BookingStatus.CONFIRMED);
        assertThat(found.getStartAt()).isEqualTo(start);
        assertThat(found.getRoom().getName()).isEqualTo("Aurora");
        assertThat(found.getCreatedAt()).isEqualTo(saved.getCreatedAt());
    }
    
    @Test
    void rejectsBookingEndingBeforeItStarts() {
    	Room room = rooms.save(new Room("Borealis", 4));
        Instant start = Instant.parse("2027-01-12T09:00:00Z");
    	
        assertThatThrownBy(() -> bookings.saveAndFlush(
                new Booking(room, "anna@example.com", start, start.minusSeconds(60))))
            .isInstanceOf(DataIntegrityViolationException.class);
    }
}
