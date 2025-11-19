package com.taxes.taxBackend.services;

import com.taxes.taxBackend.dto.UserDto;
import com.taxes.taxBackend.entities.UserEntity;
import com.taxes.taxBackend.repositories.UserRepository;
import org.apache.coyote.BadRequestException;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.util.ArrayList;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
public class UserService {

    @Autowired
    private UserRepository repo;

    @Autowired
    private ModelMapper mapper;

    private UserDto convertToDto(UserEntity entity) {
        return mapper.map(entity, UserDto.class);
    }

    private UserEntity convertToEntity(UserDto dto) {
        return mapper.map(dto, UserEntity.class);
    }

    public List<UserDto> findAllUsers() {
        var userEntityList =
                new ArrayList<>(repo.findAll());
        return userEntityList
                .stream()
                .map(this::convertToDto)
                .collect(Collectors.toList());
    }

    public UserDto findUserById(final UUID id) {
        var user = repo
                .findById(id)
                .orElseThrow(
                        () -> new NoSuchElementException("User by id " + id +
                                " was not found")
                );
        return convertToDto(user);
    }

    public UserDto createUser(UserDto userDto, String password)
            throws NoSuchAlgorithmException, BadRequestException {
        var user = convertToEntity(userDto);

        if (password.isBlank())
            throw new IllegalArgumentException("Password is required.");

        var existsEmail =
                repo.selectExistsEmail(user.getEmail());

        if (existsEmail)
            throw new BadRequestException("Email " + user.getEmail() + " taken");

        byte[] salt = createSalt();
        byte[] hashedPassword =
                createPasswordHash(password, salt);
        user.setStoredSalt(salt);
        user.setStoredHash(hashedPassword);
        repo.save(user);
        return convertToDto(user);
    }

    public UserEntity searchByEmail(String email) {
        return repo.findByEmail(email);
    }

    public void updateUser(UUID id, UserDto userDto, String password)
            throws NoSuchAlgorithmException {
        var user = findOrThrow(id);
        var userParam = convertToEntity(userDto);
        user.setEmail(userParam.getEmail());
        user.setName(userParam.getName());
        if (!password.isBlank()) {
            byte[] salt = createSalt();
            byte[] hashedPassword =
                    createPasswordHash(password, salt);
            user.setStoredSalt(salt);
            user.setStoredHash(hashedPassword);
        }
        repo.save(user);
    }

    public void removeUserById(UUID id) {
        findOrThrow(id);
        repo.deleteById(id);
    }

    private UserEntity findOrThrow(final UUID id) {
        return repo
                .findById(id)
                .orElseThrow(
                        () -> new NoSuchElementException("User by id " + id +
                                " was not found")
                );
    }

    private byte[] createPasswordHash(String password, byte[] salt)
            throws NoSuchAlgorithmException {
        var md = MessageDigest.getInstance("SHA-512");
        md.update(salt);
        return md.digest(
                password.getBytes(StandardCharsets.UTF_8));
    }

    private byte[] createSalt() {
        var random = new SecureRandom();
        var salt = new byte[128];
        random.nextBytes(salt);
        return salt;
    }
}
