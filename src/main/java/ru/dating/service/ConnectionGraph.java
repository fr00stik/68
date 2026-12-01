package ru.dating.service;

import ru.dating.model.Profile;

import java.util.*;
import java.util.stream.Collectors;

public class ConnectionGraph {
    private final ProfileStorage storage;
    private final Map<Long, Set<Long>> connections = new HashMap<>();

    public ConnectionGraph(ProfileStorage storage) {
        this.storage = storage;
    }

    public void addConnection(long firstId, long secondId) {
        if (firstId == secondId) {
            throw new IllegalArgumentException("Нельзя добавить самого себя в знакомые");
        }
        storage.getProfile(firstId);
        storage.getProfile(secondId);

        connections.computeIfAbsent(firstId, k -> new HashSet<>()).add(secondId);
        connections.computeIfAbsent(secondId, k -> new HashSet<>()).add(firstId);
    }

    public Set<Long> getFriendIds(long profileId) {
        storage.getProfile(profileId);
        return Collections.unmodifiableSet(connections.getOrDefault(profileId, Collections.emptySet()));
    }

    public List<Profile> getMutualFriends(long firstId, long secondId) {
        storage.getProfile(firstId);
        storage.getProfile(secondId);

        Set<Long> firstFriends = connections.getOrDefault(firstId, Collections.emptySet());
        Set<Long> secondFriends = connections.getOrDefault(secondId, Collections.emptySet());

        return firstFriends.stream()
                .filter(secondFriends::contains)
                .map(storage::getProfile)
                .sorted(Comparator.comparing(Profile::getName))
                .toList();
    }

    public List<Profile> recommendPeopleYouMayKnow(long profileId) {
        storage.getProfile(profileId);
        Set<Long> myFriends = connections.getOrDefault(profileId, Collections.emptySet());

        Map<Long, Long> candidateMutualCounts = myFriends.stream()
                .flatMap(friendId -> connections.getOrDefault(friendId, Collections.emptySet()).stream())
                .filter(candidateId -> candidateId != profileId && !myFriends.contains(candidateId))
                .collect(Collectors.groupingBy(id -> id, Collectors.counting()));

        Comparator<Long> byMutualCountDesc = Comparator
                .comparingLong((Long id) -> candidateMutualCounts.get(id))
                .reversed()
                .thenComparing(id -> storage.getProfile(id).getName());

        return candidateMutualCounts.keySet().stream()
                .sorted(byMutualCountDesc)
                .map(storage::getProfile)
                .toList();
    }
}
