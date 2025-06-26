package com.luxuryproductsholding.api.dao;

import com.luxuryproductsholding.api.models.Retour;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface RetourRepository extends JpaRepository<Retour, Long> {
}
