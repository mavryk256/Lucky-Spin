package com.beans.lucky_spin.repository;

import com.beans.lucky_spin.model.Reward;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;


@Repository
public interface IRewardRepository extends JpaRepository<Reward, Long>, JpaSpecificationExecutor<Reward> {

    List<Reward> findByIsActiveTrue();

    boolean existsBySku(String sku);

    Optional<Reward> findBySku(String sku);
}