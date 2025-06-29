package com.luxuryproductsholding.api.dao;

import com.luxuryproductsholding.api.dto.RetourDTO;
import com.luxuryproductsholding.api.models.Retour;
import com.luxuryproductsholding.api.dao.RetourRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class RetourDAO {

    private final RetourRepository retourRepository;

    public RetourDAO(RetourRepository retourRepository) {
        this.retourRepository = retourRepository;
    }

    public List<Retour> getAllRetours() {
        return retourRepository.findAll();
    }

    public Retour getRetourById(Long id) {
        return retourRepository.findById(id).orElse(null);
    }

    public void createRetour(RetourDTO dto) {
        Retour retour = new Retour();
        retour.setOrderId(dto.getOrderId());
        retour.setName(dto.getName());
        retour.setEmail(dto.getEmail());
        retour.setDescription(dto.getDescription());
        retour.setDateofRetour(dto.getDateofRetour());
        retour.setDateofArrival(dto.getDateofArrival());

        retourRepository.save(retour);
    }
}
