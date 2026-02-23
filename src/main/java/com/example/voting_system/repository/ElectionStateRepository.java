package com.example.voting_system.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.example.voting_system.model.ElectionState;

public interface ElectionStateRepository extends JpaRepository<ElectionState, Long> {
}
