package com.coachpad.service;

import com.coachpad.dto.client.request.CreateClientRequest;
import com.coachpad.dto.client.request.UpdateClientRequest;
import com.coachpad.dto.client.response.BirthdayResponse;
import com.coachpad.dto.client.response.ClientResponse;
import com.coachpad.exception.ApiException;
import com.coachpad.mapper.ClientMapper;
import com.coachpad.model.entity.ClientEntity;
import com.coachpad.model.entity.UserEntity;
import com.coachpad.model.enums.Gender;
import com.coachpad.repository.ClientRepository;
import com.coachpad.security.SecurityUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.time.DateTimeException;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.Comparator;
import java.util.List;

@Service
@RequiredArgsConstructor
public class ClientService {

    private final ClientRepository clientRepository;
    private final UserService userService;
    private final SecurityUtil securityUtil;
    private final ClientMapper clientMapper;
    private final FileStorageService fileStorageService;

    private static final String CACHE_KEY =
            "T(org.springframework.security.core.context.SecurityContextHolder)" +
                    ".getContext().getAuthentication().getPrincipal().id()";

    public void createClient(CreateClientRequest request) {
        Long userId = securityUtil.getCurrentUserId();
        UserEntity user = userService.getUserById(userId);

        if(clientRepository.existsByNameAndUserIdAndDeletedFalse(request.getName().trim(), userId))
            throw new ApiException("This name exists", HttpStatus.CONFLICT);


        ClientEntity client = ClientEntity.builder()
                .name(request.getName())
                .gender(Gender.valueOf(request.getGender()))
                .user(user)
                .build();

        clientRepository.save(client);
    }

    public ClientResponse getClientById(Long clientId) {
        ClientEntity client = clientRepository.findClientWithUserByIdAndDeletedFalse(clientId)
                .orElseThrow(() -> new ApiException("Client not found", HttpStatus.BAD_REQUEST));

        Long userId = securityUtil.getCurrentUserId();

        if(!client.getUser().getId().equals(userId))
            throw new ApiException("Incorrect client", HttpStatus.FORBIDDEN);

        return clientMapper.toDto(client);
    }

    public List<ClientResponse> getMyClients() {

        Long userId = securityUtil.getCurrentUserId();

        List<ClientEntity> clients = clientRepository.findByUserIdAndDeletedFalse(userId, Sort.by(Sort.Direction.ASC, "name"));

        return clientMapper.toDtoList(clients);
    }

    @Transactional
    public ClientResponse updateClient(Long clientId, UpdateClientRequest request) {
        ClientEntity client = clientRepository.findClientWithUserByIdAndDeletedFalse(clientId)
                .orElseThrow(() -> new ApiException("Client not found", HttpStatus.BAD_REQUEST));

        Long userId = securityUtil.getCurrentUserId();

        if(!client.getUser().getId().equals(userId))
            throw new ApiException("Incorrect client", HttpStatus.FORBIDDEN);

        clientMapper.updateEntity(client, request);
        clientRepository.save(client);
        return clientMapper.toDto(client);
    }

    @Transactional
    public void deleteClientById(Long clientId) {
        ClientEntity client = clientRepository.findClientWithUserByIdAndDeletedFalse(clientId)
                .orElseThrow(() -> new ApiException("Client not found", HttpStatus.BAD_REQUEST));

        Long userId = securityUtil.getCurrentUserId();

        if(!client.getUser().getId().equals(userId))
            throw new ApiException("Incorrect client", HttpStatus.FORBIDDEN);

        client.setDeleted(true);
        clientRepository.save(client);
    }

    @Transactional
    public ClientResponse uploadAvatar(Long clientId, MultipartFile file) {
        ClientEntity client = clientRepository.findClientWithUserByIdAndDeletedFalse(clientId)
                .orElseThrow(() -> new ApiException("Client not found", HttpStatus.BAD_REQUEST));

        Long userId = securityUtil.getCurrentUserId();
        if (!client.getUser().getId().equals(userId)) {
            throw new ApiException("Incorrect client", HttpStatus.FORBIDDEN);
        }

        if (client.getAvatarUrl() != null && !client.getAvatarUrl().isBlank()) {
            fileStorageService.deleteAvatar(client.getAvatarUrl());
        }

        String filename = fileStorageService.saveAvatar(file);
        client.setAvatarUrl(filename);
        clientRepository.save(client);

        return clientMapper.toDto(client);
    }

    @Transactional
    public void deleteAvatar(Long clientId) {
        ClientEntity client = clientRepository.findClientWithUserByIdAndDeletedFalse(clientId)
                .orElseThrow(() -> new ApiException("Client not found", HttpStatus.BAD_REQUEST));

        Long userId = securityUtil.getCurrentUserId();
        if (!client.getUser().getId().equals(userId)) {
            throw new ApiException("Incorrect client", HttpStatus.FORBIDDEN);
        }

        if (client.getAvatarUrl() != null && !client.getAvatarUrl().isBlank()) {
            fileStorageService.deleteAvatar(client.getAvatarUrl());
            client.setAvatarUrl(null);
            clientRepository.save(client);
        }
    }

    public List<BirthdayResponse> getUpcomingBirthdays(int daysAhead) {
        Long userId = securityUtil.getCurrentUserId();
        List<ClientEntity> clients = clientRepository.findByUserIdAndDeletedFalse(userId, Sort.by("name"));

        LocalDate today = LocalDate.now();
        LocalDate until = today.plusDays(daysAhead);

        record Row(ClientEntity c, LocalDate next, long days, int age) {}

        return clients.stream()
                .filter(c -> c.getBirthDate() != null)
                .map(c -> {
                    LocalDate bd = c.getBirthDate().toLocalDate();
                    LocalDate next = nextBirthday(bd, today);
                    long days = ChronoUnit.DAYS.between(today, next);
                    int age = next.getYear() - bd.getYear();
                    return new Row(c, next, days, age);
                })
                .filter(r -> !r.next().isAfter(until))
                .sorted(Comparator.comparing(Row::next))
                .map(r -> new BirthdayResponse(
                        r.c().getId(),
                        r.c().getName(),
                        r.c().getAvatarUrl(),
                        r.c().getBirthDate().toLocalDate(),
                        (int) r.days(),
                        r.days() == 0,
                        r.age()
                ))
                .toList();
    }

    private LocalDate nextBirthday(LocalDate bd, LocalDate today) {
        LocalDate next;
        try {
            next = bd.withYear(today.getYear());
        } catch (DateTimeException e) {
            next = LocalDate.of(today.getYear(), 2, 28);
        }
        if (next.isBefore(today)) {
            try {
                next = bd.withYear(today.getYear() + 1);
            } catch (DateTimeException e) {
                next = LocalDate.of(today.getYear() + 1, 2, 28);
            }
        }
        return next;
    }
}
