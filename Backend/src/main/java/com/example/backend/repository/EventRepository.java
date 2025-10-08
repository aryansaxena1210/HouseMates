//EventRepository

package com.example.backend.repository;

import com.example.backend.model.event.Event;
import com.example.backend.model.user.User;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface EventRepository extends JpaRepository<Event, Long> {
    //Optional<Event> findById(Long id);

    //List<Event> findByUser(User user);

    List<Event> findAll();

    @EntityGraph(attributePaths = "user")
    Optional<Event> findById(Long id);

    @EntityGraph(attributePaths = "user")
    List<Event> findByUser(User user);
}
