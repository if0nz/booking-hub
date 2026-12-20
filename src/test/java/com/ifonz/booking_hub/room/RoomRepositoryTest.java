package com.ifonz.booking_hub.room;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.context.annotation.Import;
import org.springframework.dao.DataIntegrityViolationException;

import com.ifonz.booking_hub.TestcontainersConfiguration;

@DataJpaTest
@Import(TestcontainersConfiguration.class)
public class RoomRepositoryTest {

	@Autowired
	RoomRepository rooms;
	
    @Test
    void savesAndReadsBackARoom() {
        Room saved = rooms.save(new Room("Aurora", 8));

        assertThat(saved.getId()).isNotNull();
        assertThat(rooms.findById(saved.getId())).isPresent();
    }
    
    @Test
    void rejectsDuplicateRoomName() {
    	rooms.saveAndFlush(new Room("Aurora", 8));
    	
        assertThatThrownBy(() -> rooms.saveAndFlush(new Room("Aurora", 4)))
        .isInstanceOf(DataIntegrityViolationException.class);
    }
}
