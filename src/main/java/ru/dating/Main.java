package ru.dating;

import ru.dating.model.Photo;
import ru.dating.model.Profile;
import ru.dating.service.ConnectionGraph;
import ru.dating.service.MatchFinder;
import ru.dating.service.ProfileStorage;

import java.util.Map;
import java.util.Set;

public class Main {
    public static void main(String[] args) {
        ProfileStorage storage = new ProfileStorage();
        ConnectionGraph graph = new ConnectionGraph(storage);
        MatchFinder finder = new MatchFinder(storage);

        Profile alex = new Profile(1, "Алексей", 23, "Москва",
                Set.of("кино", "бег", "программирование"),
                Map.of("telegram", "@alex_dev"));
        alex.addPhoto(new Photo(101, "На пробежке"));

        Profile maria = new Profile(2, "Мария", 22, "Москва",
                Set.of("кино", "бег", "путешествия"),
                Map.of("vk", "vk.com/maria"));
        maria.addPhoto(new Photo(201, "В горах"));

        Profile dmitry = new Profile(3, "Дмитрий", 25, "Москва",
                Set.of("кино", "игры"),
                Map.of("telegram", "@dima25"));
        dmitry.addPhoto(new Photo(301, "За компом"));

        Profile elena = new Profile(4, "Елена", 24, "Москва",
                Set.of("книги", "кофе"),
                Map.of("telegram", "@elena_read"));

        Profile oleg = new Profile(5, "Олег", 30, "Казань",
                Set.of("кино", "бег", "программирование"),
                Map.of("vk", "vk.com/oleg"));

        storage.addProfile(alex);
        storage.addProfile(maria);
        storage.addProfile(dmitry);
        storage.addProfile(elena);
        storage.addProfile(oleg);

        storage.likePhoto(1, 2, 201);
        storage.likePhoto(3, 2, 201);

        graph.addConnection(1, 2);
        graph.addConnection(1, 3);
        graph.addConnection(2, 4);
        graph.addConnection(3, 4);

        System.out.println("=== Подбор для Алексея (Москва, 20-26 лет) ===");
        for (Profile p : finder.findMatches(1, 20, 26, "Москва")) {
            long common = finder.countCommonInterests(alex, p);
            System.out.println(p + " | общих интересов: " + common);
        }

        System.out.println("\n=== Общие знакомые Марии и Дмитрия ===");
        graph.getMutualFriends(2, 3).forEach(System.out::println);

        System.out.println("\n=== Рекомендации «Вы можете знать» для Алексея ===");
        graph.recommendPeopleYouMayKnow(1).forEach(System.out::println);

        System.out.println("\n=== Средний возраст по городам ===");
        System.out.println(storage.getAverageAgeByCity());
    }
}
