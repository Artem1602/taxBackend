package com.taxes.taxBackend.services;

import com.taxes.taxBackend.entities.TaxEntity;
import com.taxes.taxBackend.entities.UserEntity;
import com.taxes.taxBackend.jwt.util.TaxMapper;
import com.taxes.taxBackend.model.TaxModel;
import com.taxes.taxBackend.repositories.TaxRepository;
import com.taxes.taxBackend.repositories.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Service
public class TaxServiceImpl implements TaxService {
	@Autowired
	private TaxRepository taxRepository;
	@Autowired
	private UserRepository userRepository;

	public List<TaxModel> getAllTaxes(String userId) {
		List<TaxModel> taxModels = new ArrayList<>();
		UserEntity userEntity = userRepository.findById(UUID.fromString(userId)).orElseThrow(IllegalArgumentException::new);
		for (TaxEntity taxEntity : taxRepository.findByUser(userEntity)) {
			TaxModel taxModel = TaxMapper.INSTANCE.toModel(taxEntity);
			taxModel.setUserId(taxEntity.getUser().getId().toString());
			taxModels.add(taxModel);
		}
		return taxModels;
	}

	public TaxModel getTaxById(Long id) {
		TaxEntity taxEntity = taxRepository.findById(id).orElse(null);
		if ( taxEntity == null ) {
			return null;
		}
		TaxModel taxModel = TaxMapper.INSTANCE.toModel(taxEntity);
		taxModel.setUserId(taxEntity.getId().toString());
		return taxModel;
	}

	public TaxModel saveTax(TaxModel tax) {
		TaxEntity taxEntity = TaxMapper.INSTANCE.toEntity(tax);
		UserEntity user = userRepository.findById(UUID.fromString(tax.getUserId())).orElse(null);
		taxEntity.setUser(user);
		taxEntity = taxRepository.save(taxEntity); // From this line
		tax.setId(taxEntity.getId());
		return tax;
	}

	@Override
	public TaxModel updateTax(TaxModel taxDetails) {
		TaxEntity tax = taxRepository.findById(taxDetails.getId()).orElse(null);
		if ( tax != null ) {
			tax.setDate(taxDetails.getDate());
			tax.setTaxPercentage(taxDetails.getTaxPercentage());
			tax.setEsv(taxDetails.getEsv());
			tax.setSumm(taxDetails.getSumm());
			tax.setCurrency(taxDetails.getCurrency());
			tax.setEn(taxDetails.getEn());
			tax.setExchangeRate(taxDetails.getExchangeRate());
			tax.setConvertedSumm(taxDetails.getConvertedSumm());
			tax.setTotalTax(taxDetails.getTotalTax());
			TaxModel taxModel = TaxMapper.INSTANCE.toModel(tax);
			taxModel.setUserId(tax.getId().toString());
			return taxModel;
		}
		return null;
	}

	public void deleteTax(Long id) {
		taxRepository.deleteById(id);
	}
}
