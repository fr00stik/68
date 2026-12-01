package ru.dating;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import ru.dating.model.Photo;
import ru.dating.model.Profile;
import ru.dating.service.ConnectionGraph;
import ru.dating.service.MatchFinder;
import ru.dating.service.ProfileStorage;

import java.util.List;
import java.util.Map;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

class DatingTest {

    private ProfileStorage storage;
    private ConnectionGraph graph;
    private MatchFinder finder;

    @BeforeEach
    void setUp() {
        storage = new ProfileStorage();
        graph = new ConnectionGraph(storage);
        finder = new MatchFinder(storage);
    }

    @Test
    void testAddAndGetProfile() {
        Profile p = new Profile(1, "Иван", 20, "Москва", Set.of("спорт"), Map.of());
        storage.addProfile(p);
        assertEquals("Иван", storage.getProfile(1).getName());
    }

    @Test
    void testDuplicateProfileThrowsException() {
        Profile p1 = new Profile(1, "Иван", 20, "Москва", Set.of(), Map.of());
        Profile p2 = new Profile(1, "Петр", 22, "Москва", Set.of(), Map.of());
        storage.addProfile(p1);
        assertThrows(IllegalArgumentException.class, () -> storage.addProfile(p2));
    }

    @Test
    void testUnderageProfileThrowsException() {
        assertThrows(IllegalArgumentException.class,
                () -> new Profile(1, "Школьник", 17, "Москва", Set.of(), Map.of()));
    }

    @Test
    void testEmptyNameThrowsException() {
        assertThrows(IllegalArgumentException.class,
                () -> new Profile(1, "   ", 20, "Москва", Set.of(), Map.of()));
    }

    @Test
    void testGetNonExistentProfileThrowsException() {
        assertThrows(IllegalArgumentException.class, () -> storage.getProfile(999));
    }

    @Test
    void testAddAndCheckPhotoLikes() {
        Profile p1 = new Profile(1, "Иван", 20, "Москва", Set.of(), Map.of());
        Profile p2 = new Profile(2, "Анна", 21, "Москва", Set.of(), Map.of());
        Photo photo = new Photo(10, "Аватарка");
        p2.addPhoto(photo);

        storage.addProfile(p1);
        storage.addProfile(p2);
        storage.likePhoto(1, 2, 10);

        assertEquals(1, photo.getLikesCount());
        assertEquals(1, p2.getTotalLikes());
    }

    @Test
    void testLikeOwnPhotoThrowsException() {
        Profile p1 = new Profile(1, "Иван", 20, "Москва", Set.of(), Map.of());
        p1.addPhoto(new Photo(10, "Аватарка"));
        storage.addProfile(p1);

        assertThrows(IllegalArgumentException.class, () -> storage.likePhoto(1, 1, 10));
    }

    @Test
    void testDoubleLikeThrowsException() {
        Profile p1 = new Profile(1, "Иван", 20, "Москва", Set.of(), Map.of());
        Profile p2 = new Profile(2, "Анна", 21, "Москва", Set.of(), Map.of());
        p2.addPhoto(new Photo(10, "Аватарка"));
        storage.addProfile(p1);
        storage.addProfile(p2);

        serviceLikeHelper(storage, 1, 2, 10);
        assertThrows(IllegalStateException.class, () -> storage.likePhoto(1, 2, 10));
    }

    private void serviceLikeHelper(ProfileStorage st, long from, long to, long photo) {
        st.likePhoto(from, to, photo);
    }

    @Test
    void testLikeMissingPhotoThrowsException() {
        Profile p1 = new Profile(1, "Иван", 20, "Москва", Set.of(), Map.of());
        Profile p2 = new Profile(2, "Анна", 21, "Москва", Set.of(), Map.of());
        storage.addProfile(p1);
        storage.addProfile(p2);

        assertThrows(IllegalArgumentException.class, () -> storage.likePhoto(1, 2, 404));
    }

    @Test
    void testAddConnectionIsBidirectional() {
        storage.addProfile(new Profile(1, "Иван", 20, "Москва", Set.of(), Map.of()));
        storage.addProfile(new Profile(2, "Анна", 21, "Москва", Set.of(), Map.of()));

        graph.addConnection(1, 2);

        assertTrue(graph.getFriendIds(1).contains(2L));
        assertTrue(graph.getFriendIds(2).contains(1L));
    }

    @Test
    void testSelfConnectionThrowsException() {
        storage.addProfile(new Profile(1, "Иван", 20, "Москва", Set.of(), Map.of()));
        assertThrows(IllegalArgumentException.class, () -> graph.addConnection(1, 1));
    }

    @Test
    void testMutualFriendsFound() {
        storage.addProfile(new Profile(1, "Иван", 20, "Москва", Set.of(), Map.of()));
        storage.addProfile(new Profile(2, "Анна", 21, "Москва", Set.of(), Map.of()));
        storage.addProfile(new Profile(3, "Борис", 22, "Москва", Set.of(), Map.of()));

        graph.addConnection(1, 3);
        graph.addConnection(2, 3);

        List<Profile> mutual = graph.getMutualFriends(1, 2);
        assertEquals(1, mutual.size());
        assertEquals(3, mutual.get(0).getId());
    }

    @Test
    void testNoMutualFriendsReturnsEmptyList() {
        storage.addProfile(new Profile(1, "Иван", 20, "Москва", Set.of(), Map.of()));
        storage.addProfile(new Profile(2, "Анна", 21, "Москва", Set.of(), Map.of()));

        assertTrue(graph.getMutualFriends(1, 2).isEmpty());
    }

    @Test
    void testRecommendPeopleYouMayKnowRankedByMutualConnections() {
        storage.addProfile(new Profile(1, "Я", 20, "Москва", Set.of(), Map.of()));
        storage.addProfile(new Profile(2, "Друг1", 20, "Москва", Set.of(), Map.of()));
        storage.addProfile(new Profile(3, "Друг2", 20, "Москва", Set.of(), Map.of()));
        storage.addProfile(new Profile(4, "КандидатСильный", 20, "Москва", Set.of(), Map.of()));
        storage.addProfile(new Profile(5, "КандидатСлабый", 20, "Москва", Set.of(), Map.of()));

        graph.addConnection(1, 2);
        graph.addConnection(1, 3);
        graph.addConnection(2, 4);
        graph.addConnection(3, 4);
        graph.addConnection(2, 5);

        List<Profile> recs = graph.recommendPeopleYouMayKnow(1);
        assertEquals(List.of(4L, 5L), recs.stream().map(Profile::getId).toList());
    }

    @Test
    void testFindMatchesFiltersByCityAndAge() {
        storage.addProfile(new Profile(1, "Иван", 25, "Москва", Set.of("кино"), Map.of()));
        storage.addProfile(new Profile(2, "Подходит", 24, "Москва", Set.of("кино"), Map.of()));
        storage.addProfile(new Profile(3, "НеТотГород", 24, "Тверь", Set.of("кино"), Map.of()));
        storage.addProfile(new Profile(4, "СлишкомСтарый", 40, "Москва", Set.of("кино"), Map.of()));

        List<Profile> matches = finder.findMatches(1, 20, 30, "Москва");
        assertEquals(1, matches.size());
        assertEquals(2, matches.get(0).getId());
    }

    @Test
    void testFindMatchesInvalidAgeRangeThrowsException() {
        storage.addProfile(new Profile(1, "Иван", 25, "Москва", Set.of(), Map.of()));
        assertThrows(IllegalArgumentException.class,
                () -> finder.findMatches(1, 30, 20, "Москва"));
    }

    @Test
    void testFindMatchesRankedByCommonInterestsThenLikes() {
        Profile me = new Profile(1, "Я", 25, "Москва", Set.of("кино", "музыка"), Map.of());
        Profile twoInterests = new Profile(2, "ДваИнтереса", 25, "Москва", Set.of("кино", "музыка"), Map.of());
        Profile oneInterestMoreLikes = new Profile(3, "ОдинИнтересЛайки", 25, "Москва", Set.of("кино"), Map.of());
        oneInterestMoreLikes.addPhoto(new Photo(30, "Фото"));
        Profile oneInterestNoLikes = new Profile(4, "ОдинИнтересПусто", 25, "Москва", Set.of("музыка"), Map.of());

        storage.addProfile(me);
        storage.addProfile(twoInterests);
        storage.addProfile(oneInterestMoreLikes);
        storage.addProfile(oneInterestNoLikes);
        storage.likePhoto(1, 3, 30);

        List<Profile> matches = finder.findMatches(1, null, null, null);
        assertEquals(List.of(2L, 3L, 4L), matches.stream().map(Profile::getId).toList());
    }

    @Test
    void testBoundaryAgeValues() {
        Profile p18 = new Profile(1, "Восемнадцать", 18, "Москва", Set.of(), Map.of());
        Profile p120 = new Profile(2, "СтоДвадцать", 120, "Москва", Set.of(), Map.of());
        storage.addProfile(p18);
        storage.addProfile(p120);

        assertEquals(1, finder.findMatches(1, 18, 120, null).size());
    }

    @Test
    void testGroupProfilesByCity() {
        storage.addProfile(new Profile(1, "Иван", 20, "Москва", Set.of(), Map.of()));
        storage.addProfile(new Profile(2, "Анна", 22, "Москва", Set.of(), Map.of()));
        storage.addProfile(new Profile(3, "Олег", 30, "Казань", Set.of(), Map.of()));

        Map<String, List<Profile>> grouped = storage.groupByCity();
        assertEquals(2, grouped.get("Москва").size());
        assertEquals(1, grouped.get("Казань").size());
    }

    @Test
    void testGetAverageAgeByCity() {
        storage.addProfile(new Profile(1, "Иван", 20, "Москва", Set.of(), Map.of()));
        storage.addProfile(new Profile(2, "Анна", 30, "Москва", Set.of(), Map.of()));

        Map<String, Double> avg = storage.getAverageAgeByCity();
        assertEquals(25.0, avg.get("Москва"));
    }
}
