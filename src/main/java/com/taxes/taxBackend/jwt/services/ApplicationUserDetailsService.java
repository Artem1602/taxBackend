package com.taxes.taxBackend.jwt.services;

import com.taxes.taxBackend.entities.UserEntity;
import com.taxes.taxBackend.jwt.models.UserPrincipal;
import com.taxes.taxBackend.services.UserService;
import lombok.AllArgsConstructor;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;

@Service
@AllArgsConstructor
public class ApplicationUserDetailsService implements UserDetailsService {

	private UserService userService;

	@Override
	public UserDetails loadUserByUsername(String email) throws UsernameNotFoundException {
		return new UserPrincipal(userService.searchByEmail(email));
	}

	public UserEntity authenticate(String email, String password) throws NoSuchAlgorithmException {
		if ( email.isEmpty() || password.isEmpty() )
			throw new BadCredentialsException("Unauthorized");

		var userEntity = userService.searchByEmail(email);
		if ( userEntity == null )
			throw new BadCredentialsException("Unauthorized");

		var verified = verifyPasswordHash(password, userEntity.getStoredHash(), userEntity.getStoredSalt());

		if ( !verified )
			throw new BadCredentialsException("Unauthorized");

		return userEntity;
	}

	// The method we have created accepts the password, the stored salt, and the user’s hash. We will first
	// check whether storedHash has a length of 64 and storedSalt has a size of 128 to validate whether it
	// is 64 bytes. We will get the computed hash by using the stored salt and message digest for the
	// password, and lastly, we will check whether the passwords match by seeing whether the calculated
	// hash and stored hash are equal.
	private Boolean verifyPasswordHash(String password, byte[] storedHash, byte[] storedSalt)
			throws NoSuchAlgorithmException {
		if ( password.isBlank() || password.isEmpty() )
			throw new IllegalArgumentException("Password cannot be empty or whitespace only string.");

		if ( storedHash.length != 64 )
			throw new IllegalArgumentException("Invalid length of password hash (64 bytes expected)");

		if ( storedSalt.length != 128 )
			throw new IllegalArgumentException("Invalid length of password salt (64 bytes expected).");

		var md = MessageDigest.getInstance("SHA-512");
		md.update(storedSalt);

		var computedHash = md.digest(password.getBytes(StandardCharsets.UTF_8));

		for (int i = 0; i < computedHash.length; i++) {
			if ( computedHash[i] != storedHash[i] )
				return false;
		}
		// The above for loop is the same as below
		return MessageDigest.isEqual(computedHash, storedHash);
	}
}
