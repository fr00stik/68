package ru.dating.model;

import java.util.*;

public class Profile {
    private final long id;
    private final String name;
    private final int age;
    private final String city;
    private final Set<String> interests;
    private final Map<String, String> socialContacts;
    private final List<Photo> photos;

    public Profile(long id, String name, int age, String city,
                   Set<String> interests, Map<String, String> socialContacts) {
        if (id <= 0) {
            throw new IllegalArgumentException("ID должен быть положительным");
        }
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Имя не может быть пустым");
        }
        if (age < 18 || age > 120) {
            throw new IllegalArgumentException("Возраст должен быть от 18 до 120 лет");
        }
        if (city == null || city.isBlank()) {
            throw new IllegalArgumentException("Город не может быть пустым");
        }

        this.id = id;
        this.name = name;
        this.age = age;
        this.city = city;
        this.interests = new HashSet<>();
        if (interests != null) {
            for (String interest : interests) {
                this.interests.add(interest.toLowerCase().trim());
            }
        }
        this.socialContacts = socialContacts == null ? new HashMap<>() : new HashMap<>(socialContacts);
        this.photos = new ArrayList<>();
    }

    public void addPhoto(Photo photo) {
        if (photo == null) {
            throw new IllegalArgumentException("Фото не может быть null");
        }
        boolean exists = photos.stream().anyMatch(p -> p.getId() == photo.getId());
        if (exists) {
            throw new IllegalArgumentException("Фото с таким ID уже есть в профиле");
        }
        photos.add(photo);
    }

    public int getTotalLikes() {
        return photos.stream()
                .mapToInt(Photo::getLikesCount)
                .sum();
    }

    public long getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public int getAge() {
        return age;
    }

    public String getCity() {
        return city;
    }

    public Set<String> getInterests() {
        return Collections.unmodifiableSet(interests);
    }

    public Map<String, String> getSocialContacts() {
        return Collections.unmodifiableMap(socialContacts);
    }

    public List<Photo> getPhotos() {
        return Collections.unmodifiableList(photos);
    }

    @Override
    public String toString() {
        return name + " (" + age + ", " + city + "), интересы=" + interests + ", лайков=" + getTotalLikes();
    }
}
