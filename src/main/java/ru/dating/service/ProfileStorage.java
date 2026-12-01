package ru.dating.service;

import ru.dating.model.Photo;
import ru.dating.model.Profile;

import java.util.*;
import java.util.stream.Collectors;

public class ProfileStorage {
    private final Map<Long, Profile> profiles = new HashMap<>();

    public void addProfile(Profile profile) {
        if (profile == null) {
            throw new IllegalArgumentException("Профиль не может быть null");
        }
        if (profiles.containsKey(profile.getId())) {
            throw new IllegalArgumentException("Профиль с ID " + profile.getId() + " уже существует");
        }
        profiles.put(profile.getId(), profile);
    }

    public Profile getProfile(long id) {
        Profile profile = profiles.get(id);
        if (profile == null) {
            throw new IllegalArgumentException("Профиль с ID " + id + " не найден");
        }
        return profile;
    }

    public Collection<Profile> getAllProfiles() {
        return Collections.unmodifiableCollection(profiles.values());
    }

    public void likePhoto(long fromProfileId, long targetProfileId, long photoId) {
        if (fromProfileId == targetProfileId) {
            throw new IllegalArgumentException("Нельзя лайкать свои фотографии");
        }
        getProfile(fromProfileId);
        Profile target = getProfile(targetProfileId);

        Photo photo = target.getPhotos().stream()
                .filter(p -> p.getId() == photoId)
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("Фото не найдено: " + photoId));

        photo.addLike(fromProfileId);
    }

    public Map<String, List<Profile>> groupByCity() {
        return profiles.values().stream()
                .collect(Collectors.groupingBy(Profile::getCity));
    }

    public Map<String, Double> getAverageAgeByCity() {
        return profiles.values().stream()
                .collect(Collectors.groupingBy(
                        Profile::getCity,
                        Collectors.averagingInt(Profile::getAge)
                ));
    }
}
