// src/main/java/com/backend/hastane/security/SessionUser.java
package com.backend.hastane.security;

import com.backend.hastane.model.Role;

public record SessionUser(Long id, Role role, String fullName) {}
