package ru.dating.model;

import java.util.Collections;
import java.util.HashSet;
import java.util.Set;

public class Photo {
    private final long id;
    private final String description;
    private final Set<Long> likedByProfileIds = new HashSet<>();

    public Photo(long id, String description) {
        if (id <= 0) {
            throw new IllegalArgumentException("ID фото должен быть положительным");
        }
        if (description == null || description.isBlank()) {
            throw new IllegalArgumentException("Описание фото не может быть пустым");
        }
        this.id = id;
        this.description = description;
    }

    public void addLike(long profileId) {
        if (!likedByProfileIds.add(profileId)) {
            throw new IllegalStateException("Лайк от этого пользователя уже стоит");
        }
    }

    public long getId() {
        return id;
    }

    public String getDescription() {
        return description;
    }

    public int getLikesCount() {
        return likedByProfileIds.size();
    }

    public Set<Long> getLikedByProfileIds() {
        return Collections.unmodifiableSet(likedByProfileIds);
    }
}
