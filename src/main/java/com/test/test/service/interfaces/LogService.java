package com.test.test.service.interfaces;

import com.test.test.dto.response.LogResponse;
import com.test.test.modul.User;
import com.test.test.modul.enums.Role;

import java.util.List;
import java.util.UUID;

public interface LogService {
    void save(String message, User user);

    List<LogResponse> getAllOrderByCreatedAt(int page, int size);

    List<LogResponse> getAllByFilter(Role role, List<String> filters, int page, int size);

    LogResponse getById(UUID id);

    void update(UUID id, String message);

    void delete(UUID id);
}
