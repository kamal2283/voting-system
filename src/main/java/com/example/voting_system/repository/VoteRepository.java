package com.example.voting_system.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import com.example.voting_system.model.Vote;

public interface VoteRepository extends JpaRepository<Vote, Long> {

    boolean existsByUserId(Long userId);

    boolean existsByCandidateId(Long candidateId);

    @Query("""
            select v.candidate.id, v.candidate.name, v.candidate.party, count(v)
            from Vote v
            group by v.candidate.id, v.candidate.name, v.candidate.party
            order by count(v) desc
            """)
    List<Object[]> countVotesByCandidate();
}
