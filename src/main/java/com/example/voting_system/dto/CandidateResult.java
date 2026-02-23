package com.example.voting_system.dto;

public record CandidateResult(Long candidateId, String name, String party, Long voteCount) {
}
