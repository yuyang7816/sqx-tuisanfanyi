package com.maxd.respository.word;
import com.maxd.model.WordInfo;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface WordJpaRepository extends JpaRepository<WordInfo, Long> {



}
