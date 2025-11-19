package com.taxes.taxBackend.controller;

import com.taxes.taxBackend.model.TaxModel;
import com.taxes.taxBackend.services.TaxService;
import com.taxes.taxBackend.services.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/tax")
@PreAuthorize("isAuthenticated()")
public class TaxController {

	@Autowired
	private TaxService taxService;

	@Autowired
	private UserService userService;

	@GetMapping
	public List<TaxModel> getAllTaxes(@RequestParam String userId) {
		return taxService.getAllTaxes(userId);
	}

	@GetMapping("/{id}")
	public ResponseEntity<TaxModel> getTaxById(@RequestParam Long id) {
		TaxModel tax = taxService.getTaxById(id);
		if ( tax == null ) {
			return ResponseEntity.notFound().build();
		}
		return ResponseEntity.ok(tax);
	}

	@PostMapping
	public TaxModel createTax(@RequestBody TaxModel tax) {
		return taxService.saveTax(tax);
	}

	@PutMapping
	public ResponseEntity<TaxModel> updateTax(@RequestBody TaxModel taxDetails) {
		TaxModel updatedTax = taxService.updateTax(taxDetails);
		if ( updatedTax == null ) {
			return ResponseEntity.notFound().build();
		}
		return ResponseEntity.ok(updatedTax);
	}

	@DeleteMapping
	public ResponseEntity<Void> deleteTax(@RequestParam Long taxId, @RequestParam String userId) {
		if ( userService.findUserById(UUID.fromString(userId)) == null ) {
			throw new IllegalArgumentException();
		}
		taxService.deleteTax(taxId);
		return ResponseEntity.noContent().build();
	}
}
