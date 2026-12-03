package com.platform.chat.presence.repository;

import com.platform.chat.presence.model.UserPresence;
import org.springframework.data.repository.CrudRepository;

import java.util.UUID;

public interface UserPresenceRepository extends CrudRepository<UserPresence, UUID> {
}
