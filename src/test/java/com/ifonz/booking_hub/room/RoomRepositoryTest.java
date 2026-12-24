package com.ifonz.booking_hub.room;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.context.annotation.Import;
import org.springframework.dao.DataIntegrityViolationException;

import com.ifonz.booking_hub.CleanDatabase;
import com.ifonz.booking_hub.TestcontainersConfiguration;

import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;

@DataJpaTest
@CleanDatabase
@Import(TestcontainersConfiguration.class)
public class RoomRepositoryTest {

	@Autowired
	RoomRepository rooms;
	
	@PersistenceContext
	EntityManager em;
	
    @Test
    void savesAndReadsBackARoom() {
        Room saved = rooms.save(new Room("Aurora", 8));

        em.flush();
        em.clear();
        
        Room found = rooms.findById(saved.getId()).orElseThrow();

        assertThat(found.getName()).isEqualTo("Aurora");
        assertThat(found.getCapacity()).isEqualTo(8);
        assertThat(found.getCreatedAt()).isNotNull();
        assertThat(found.getCreatedAt()).isEqualTo(saved.getCreatedAt());
    }
    
    @Test
    void rejectsDuplicateRoomName() {
    	rooms.saveAndFlush(new Room("Aurora", 8));
    	
        assertThatThrownBy(() -> rooms.saveAndFlush(new Room("Aurora", 4)))
        .isInstanceOf(DataIntegrityViolationException.class);
    }
}
