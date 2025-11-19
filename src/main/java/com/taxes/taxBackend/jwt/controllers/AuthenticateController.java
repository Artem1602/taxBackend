package com.taxes.taxBackend.jwt.controllers;

import com.taxes.taxBackend.entities.UserEntity;
import com.taxes.taxBackend.jwt.models.AuthenticationRequest;
import com.taxes.taxBackend.jwt.models.AuthenticationResponse;
import com.taxes.taxBackend.jwt.services.ApplicationUserDetailsService;
import com.taxes.taxBackend.jwt.util.JwtUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class AuthenticateController {
	private final AuthenticationManager authenticationManager;
	private final JwtUtil jwtUtil;
	private final ApplicationUserDetailsService userDetailsService;

	@Autowired
    public AuthenticateController(AuthenticationManager authenticationManager, JwtUtil jwtUtil, ApplicationUserDetailsService userDetailsService) {
        this.authenticationManager = authenticationManager;
        this.jwtUtil = jwtUtil;
        this.userDetailsService = userDetailsService;
    }

    @RequestMapping("/authenticate")
	@ResponseStatus(HttpStatus.CREATED)
	public AuthenticationResponse authenticate(@RequestBody AuthenticationRequest request) throws Exception {
		UserEntity user;
		try {
			user = userDetailsService.authenticate(request.getEmail(), request.getPassword());
		} catch (BadCredentialsException e) {
			throw new Exception("Incorrect username or password", e);
		}
		var userDetails = userDetailsService.loadUserByUsername(user.getEmail());
		System.out.println(userDetails);
		var jwt = jwtUtil.generateToken(userDetails);
		return new AuthenticationResponse(jwt, user.getId().toString());
	}

}
