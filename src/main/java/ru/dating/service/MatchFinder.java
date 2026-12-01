package ru.dating.service;

import ru.dating.model.Profile;

import java.util.Comparator;
import java.util.List;

public class MatchFinder {
    private final ProfileStorage storage;

    public MatchFinder(ProfileStorage storage) {
        this.storage = storage;
    }

    public List<Profile> findMatches(long profileId, Integer minAge, Integer maxAge, String city) {
        Profile current = storage.getProfile(profileId);
        if (minAge != null && maxAge != null && minAge > maxAge) {
            throw new IllegalArgumentException("Минимальный возраст не может быть больше максимального");
        }

        Comparator<Profile> byCommonInterests = Comparator
                .comparingLong((Profile p) -> countCommonInterests(current, p))
                .reversed();
        Comparator<Profile> byLikes = Comparator
                .comparingInt(Profile::getTotalLikes)
                .reversed();
        Comparator<Profile> byName = Comparator.comparing(Profile::getName);

        Comparator<Profile> rankingComparator = byCommonInterests
                .thenComparing(byLikes)
                .thenComparing(byName);

        return storage.getAllProfiles().stream()
                .filter(p -> p.getId() != profileId)
                .filter(p -> minAge == null || p.getAge() >= minAge)
                .filter(p -> maxAge == null || p.getAge() <= maxAge)
                .filter(p -> city == null || p.getCity().equalsIgnoreCase(city))
                .sorted(rankingComparator)
                .toList();
    }

    public long countCommonInterests(Profile first, Profile second) {
        return first.getInterests().stream()
                .filter(second.getInterests()::contains)
                .count();
    }
}
