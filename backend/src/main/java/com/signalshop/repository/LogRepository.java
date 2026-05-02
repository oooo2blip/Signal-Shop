package com.signalshop.repository;

import com.signalshop.model.Log;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface LogRepository extends JpaRepository<Log, Long> {
    
    List<Log> findByRound(int round);
    
    @Query("SELECT l FROM Log l ORDER BY l.round DESC, l.timestamp DESC")
    List<Log> findAllOrderedByRecent();
    
    @Query("SELECT COUNT(l) FROM Log l WHERE l.signalType = 'DECREASE'")
    long countMisleadingSignals();
    
    @Query("SELECT COUNT(l) FROM Log l WHERE l.signalType = 'INCREASE'")
    long countHonestSignals();
}
