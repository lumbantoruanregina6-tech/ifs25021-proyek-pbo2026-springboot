package org.delcom.ifs25021springbootlaundry.domain.entity;


public record User(Long id, String username, String passwordHash, String fullName, Role role) { }
