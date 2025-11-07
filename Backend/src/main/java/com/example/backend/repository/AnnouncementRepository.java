package com.example.backend.repository;

import com.example.backend.model.announcement.Announcement;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface AnnouncementRepository extends JpaRepository<Announcement, Long> {
    List<Announcement> findByHouseIdOrderByTimestampDesc(String houseId);

    void removeAnnouncementsById(Long id);
}
