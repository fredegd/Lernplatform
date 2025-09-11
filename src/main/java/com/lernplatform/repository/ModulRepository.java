package com.lernplatform.repository;

import com.lernplatform.model.modul.Modul;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface ModulRepository extends JpaRepository<Modul, Long> {
    boolean existsByIdAndOwner_Id(Long id, Long ownerId);
    boolean existsByIdAndOwner_Email(Long id, String ownerEmail);
}
