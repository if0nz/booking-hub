package com.ifonz.booking_hub.booking;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.ZoneOffset;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.context.annotation.Import;

import com.ifonz.booking_hub.CleanDatabase;
import com.ifonz.booking_hub.TestcontainersConfiguration;
import com.ifonz.booking_hub.room.Room;
import com.ifonz.booking_hub.room.RoomRepository;

@DataJpaTest
@CleanDatabase
@Import(TestcontainersConfiguration.class)
public class BookingOverlapQueryTest {

	@Autowired
	RoomRepository rooms;
	
	@Autowired
	BookingRepository bookings;
	
	Room room;
	Booking existing;
	
	@BeforeEach
	void bookFromTenToEleven() {
		room = rooms.save(new Room("Orion", 8));
		existing = bookings.save(new Booking(room, "anna@example.com", at(LocalTime.of(10, 0)), at(LocalTime.of(11, 0))));
	}
	
    @ParameterizedTest
    @CsvSource({
        "09:00, 10:00, false",
        "11:00, 12:00, false",
        "09:30, 10:30, true",
        "10:30, 11:30, true",
        "10:15, 10:45, true",
        "09:00, 12:00, true",
        "10:00, 11:00, true"
    })
    void detectsOverlaps(LocalTime start, LocalTime end, boolean expected) {
        assertThat(overlaps(room.getId(), start, end)).isEqualTo(expected);
    }
    
    @Test
    void ignoresOtherRooms() {
    	Room other = rooms.save(new Room("Lyra", 4));
    	assertThat(overlaps(other.getId(), LocalTime.of(10, 0), LocalTime.of(11, 0))).isFalse();
    }
    
    @Test
    void ignoresCancelledBookings() {
        existing.cancel();

        assertThat(overlaps(room.getId(), LocalTime.of(10, 0), LocalTime.of(11, 0))).isFalse();
    }
    
    private boolean overlaps(Long roomId, LocalTime start, LocalTime end) {
        return bookings.existsOverlapping(roomId, BookingStatus.CONFIRMED, at(start), at(end));
    }
    
    private static Instant at(LocalTime time) {
        return LocalDate.of(2027, 1, 12).atTime(time).toInstant(ZoneOffset.UTC);
    }
}
