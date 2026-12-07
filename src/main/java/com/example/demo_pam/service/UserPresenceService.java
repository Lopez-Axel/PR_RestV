package com.example.demo_pam.service;

import com.example.demo_pam.dto.response.UserDirectoryResponse;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.time.Instant;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class UserPresenceService {

    private static final Duration ONLINE_WINDOW = Duration.ofSeconds(60);

    private final UserService userService;
    private final Map<Session, Instant> lastSeen = new ConcurrentHashMap<>();

    public UserPresenceService(UserService userService) {
        this.userService = userService;
    }

    public void recordActivity(UUID userId, Instant sessionStartedAt) {
        lastSeen.merge(new Session(userId, sessionStartedAt), Instant.now(),
                (previous, current) -> current.isAfter(previous) ? current : previous);
    }

    public List<UserDirectoryResponse> directory() {
        Instant cutoff = Instant.now().minus(ONLINE_WINDOW);
        Map<UUID, Session> activeSessions = new HashMap<>();
        lastSeen.forEach((session, seenAt) -> {
            if (seenAt.isAfter(cutoff)) {
                activeSessions.merge(session.userId(), session, (previous, current) ->
                        current.startedAt() != null && (previous.startedAt() == null ||
                                current.startedAt().isAfter(previous.startedAt())) ? current : previous);
            }
        });

        return userService.findAll().stream()
                .map(user -> {
                    Session session = activeSessions.get(user.id());
                    return new UserDirectoryResponse(user, session != null,
                            session == null ? null : session.startedAt());
                })
                .toList();
    }

    // Retira periódicamente las sesiones que dejaron de enviar actividad.
    @Scheduled(fixedDelay = 60_000)
    public void removeExpiredActivity() {
        Instant cutoff = Instant.now().minus(ONLINE_WINDOW);
        lastSeen.forEach((session, seenAt) -> {
            if (!seenAt.isAfter(cutoff)) {
                lastSeen.remove(session, seenAt);
            }
        });
    }

    private record Session(UUID userId, Instant startedAt) {
    }
}
