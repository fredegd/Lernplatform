package com.lernplatform.repository;



import com.lernplatform.model.kurs.Kurs;
import com.lernplatform.model.einheit.Einheit;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface KursRepository extends JpaRepository<Kurs, Long> {
    List<Kurs>  findByKursLeiter_IdOrderByCreatedAtDesc(Long kursLeiterId);

    // gib mir aus der tabelle kurse alle einheiten, deren kurs id mit
    // der uebergebenen kurs id uebereinstimmen
    @Query(value = "SELECT k.einheiten FROM Kurs k WHERE k.id = :kursId")
    List<Einheit> findEinheitenByKursId(@Param("kursId") Long kursId);

    @Query("SELECT k FROM Kurs k LEFT JOIN FETCH k.teilnehmende")
    List<Kurs> findAllWithTeilnehmende();

    // alternativ: JPA Query nur moeglich mit eigenem EinheitRepository
    // List<Einheit> findEinheitenByKursIdOrderByCreatedAtDesc(Long kursId);
}
