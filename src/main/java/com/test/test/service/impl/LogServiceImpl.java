package com.test.test.service.impl;

import com.test.test.dto.response.LogResponse;
import com.test.test.exception.NotFoundException;
import com.test.test.modul.Log;
import com.test.test.modul.User;
import com.test.test.modul.enums.Role;
import com.test.test.repository.LogRepository;
import com.test.test.service.interfaces.LogService;
import jakarta.persistence.criteria.Predicate;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class LogServiceImpl implements LogService {
    private final LogRepository logRepository;

    @Override
    public void save(String message, User user) {
        logRepository.save(Log.builder().message(message).user(user).build());
    }

    @Override
    public List<LogResponse> getAllOrderByCreatedAt(int page, int size) {
        int skip = (page - 1) * size;
        return logRepository.getAllOrderByCreatedAt(skip, size)
                .stream()
                .map(this::logToResponse)
                .toList();
    }

    @Override
    public List<LogResponse> getAllByFilter(Role role, List<String> filters, int page, int size) {
        Pageable pageable = PageRequest.of(page - 1, size);
        Specification<Log> specification = Specification.unrestricted();
        specification.and(hasRole(role));
        specification.and(hasFilter(filters));

        return logRepository.findAll(specification, pageable)
                .stream().map(this::logToResponse).toList();
    }

    private Specification<Log> hasRole(Role role) {
        if (role == null) return null;
        return (root, query, cb) -> root.get("user").get("role").in(role);
    }

    private Specification<Log> hasFilter(List<String> filters) {
        return (root, query, cb) -> {
            if (filters == null || filters.isEmpty()) {
                return cb.conjunction();
            }

            List<Predicate> orPredicates = new ArrayList<>();

            for (String filter : filters) {
                switch (filter) {
                    default -> {}
                }
            }

            if (orPredicates.isEmpty()) {
                return cb.conjunction();
            }
            return cb.or(orPredicates.toArray(new Predicate[0]));
        };
    }

    @Override
    public LogResponse getById(UUID id) {
        return logToResponse(getLogById(id));
    }

    @Override
    public void update(UUID id, String message) {
        Log log = getLogById(id);
        log.setMessage(message);
        logRepository.save(log);
    }

    @Override
    public void delete(UUID id) {
        Log log = getLogById(id);
        log.setDeletedAt(Instant.now());
        logRepository.save(log);
    }

    private Log getLogById(UUID id) {
        return logRepository.findById(id).orElseThrow(() ->
                new NotFoundException("Log not found"));
    }

    private LogResponse logToResponse(Log log) {
        User user = log.getUser();
        if (user == null)
            return new LogResponse(
                    log.getId(),
                    log.getMessage(),
                    null,
                    null,
                    null,
                    log.getDeletedAt(),
                    log.getCreatedAt(),
                    log.getUpdatedAt()
            );
        return new LogResponse(
                log.getId(),
                log.getMessage(),
                user.getId(),
                user.getUsername(),
                user.getEmail(),
                log.getDeletedAt(),
                log.getCreatedAt(),
                log.getUpdatedAt());
    }
}
