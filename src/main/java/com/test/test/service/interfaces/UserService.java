package com.test.test.service.interfaces;

import com.test.test.modul.User;
import com.test.test.modul.enums.Role;

public interface UserService {
    User save(User user);

    User getByUserName(String userName);

    User getByEmail(String email);

    User getCurrentUser();

    User getCurrentUserOrNull();

    boolean existsByRole(Role role);

    boolean existsByUserName(String userName);

    boolean existsByEmail(String email);
}
