package com.example.voting_system.service;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.voting_system.dto.CandidateResult;
import com.example.voting_system.model.Candidate;
import com.example.voting_system.model.ElectionState;
import com.example.voting_system.model.User;
import com.example.voting_system.model.Vote;
import com.example.voting_system.repository.CandidateRepository;
import com.example.voting_system.repository.ElectionStateRepository;
import com.example.voting_system.repository.VoteRepository;

@Service
public class ElectionService {

    private static final Long ELECTION_STATE_ID = 1L;

    private final CandidateRepository candidateRepository;
    private final VoteRepository voteRepository;
    private final ElectionStateRepository electionStateRepository;

    public ElectionService(CandidateRepository candidateRepository,
            VoteRepository voteRepository,
            ElectionStateRepository electionStateRepository) {
        this.candidateRepository = candidateRepository;
        this.voteRepository = voteRepository;
        this.electionStateRepository = electionStateRepository;
    }

    public List<Candidate> getAllCandidates() {
        return candidateRepository.findAll();
    }

    public Candidate saveCandidate(Candidate candidate) {
        return candidateRepository.save(candidate);
    }

    public Candidate getCandidate(Long id) {
        return candidateRepository.findById(id).orElse(null);
    }

    public void deleteCandidate(Long id) {
        candidateRepository.deleteById(id);
    }

    public boolean candidateHasVotes(Long candidateId) {
        return voteRepository.existsByCandidateId(candidateId);
    }

    public boolean hasUserVoted(Long userId) {
        return voteRepository.existsByUserId(userId);
    }

    public boolean isElectionActive() {
        return getOrCreateElectionState().isActive();
    }

    @Transactional
    public void setElectionActive(boolean active) {
        ElectionState state = getOrCreateElectionState();
        state.setActive(active);
        electionStateRepository.save(state);
    }

    @Transactional
    public String castVote(User user, Long candidateId) {
        if (!isElectionActive()) {
            return "Election is currently stopped.";
        }

        if (hasUserVoted(user.getId())) {
            return "You have already voted. You can vote only once.";
        }

        Candidate candidate = getCandidate(candidateId);
        if (candidate == null) {
            return "Candidate not found.";
        }

        Vote vote = new Vote();
        vote.setUser(user);
        vote.setCandidate(candidate);
        vote.setVotedAt(LocalDateTime.now());

        try {
            voteRepository.save(vote);
            return "Vote cast successfully for " + candidate.getName() + ".";
        } catch (DataIntegrityViolationException ex) {
            return "You have already voted. You can vote only once.";
        }
    }

    public List<CandidateResult> getResults() {
        return voteRepository.countVotesByCandidate().stream()
                .map(row -> new CandidateResult(
                        (Long) row[0],
                        (String) row[1],
                        (String) row[2],
                        (Long) row[3]))
                .toList();
    }

    public long getTotalVoteCount() {
        return voteRepository.count();
    }

    private ElectionState getOrCreateElectionState() {
        return electionStateRepository.findById(ELECTION_STATE_ID)
                .orElseGet(() -> {
                    ElectionState state = new ElectionState();
                    state.setId(ELECTION_STATE_ID);
                    state.setActive(false);
                    return electionStateRepository.save(state);
                });
    }
}
