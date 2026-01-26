package tests;

import base.BaseTest;
import models.Category;
import models.Pet;
import models.PetStatus;
import models.Tag;
import org.junit.jupiter.api.*;
import services.PetService;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

public class PetTest extends BaseTest {

    private PetService petService;
    private final Set<Long> createdPetIds = new HashSet<>();

    @BeforeEach
    void setUp() {
        petService = new PetService();
        createdPetIds.clear();
    }

    @AfterEach
    void tearDown() {
        for (Long petId : createdPetIds) {
            var response = petService.deletePet(petId);
            if (response.getStatusCode() == 200) {
                System.out.println("Удален pet с ID: " + petId);
            }
        }
        createdPetIds.clear();
    }

    private Pet createPet(Long id, String name, PetStatus status) {
        Pet pet = new Pet();

        pet.id = Objects.requireNonNullElse(id, 12345L);
        pet.name = Objects.requireNonNullElse(name, "Yandex");

        Category category = new Category();
        category.id = 1L;
        category.name = "Dogs";
        pet.category = category;

        pet.photoUrls = Arrays.asList(
                "https://yastatic.net/s3/fiji-static/_/BhSOy0uVxgiuSYKBBKCi2JGQy6U.png"
        );

        Tag tag = new Tag();
        tag.id = 1L;
        tag.name = "friendly";
        pet.tags = Arrays.asList(tag);

        pet.status = Objects.requireNonNullElse(status, PetStatus.available);

        return pet;
    }


    private long createAndSavePet(Pet pet) {
        var response = petService.createPet(pet);
        assertEquals(200, response.getStatusCode(), "Ожидался статус код 200 при создании питомца");
        createdPetIds.add(pet.id);
        return pet.id;
    }

    @Test
    void testCreatePet() {
        Pet pet = createPet(null, null, null);
        long petId = createAndSavePet(pet);
        var response = petService.getPetById(petId);
        Pet createdPet = response.as(Pet.class);
        assertEquals("Yandex", createdPet.name);
    }

    @Test
    void testGetPetById() {
        long petId = 12346L;
        Pet pet = createPet(petId, null, null);
        createAndSavePet(pet);
        
        var response = petService.getPetById(petId);

        assertEquals(200, response.getStatusCode());
        Pet retrievedPet = response.as(Pet.class);
        assertEquals("Yandex", retrievedPet.name);
        assertEquals(petId, retrievedPet.id);
    }

    @Test
    void testFindPetsByStatus() {
        var response = petService.findPetsByStatus(PetStatus.available);

        assertEquals(200, response.getStatusCode());
        List<Pet> pets = Arrays.asList(response.as(Pet[].class));
        assertFalse(pets.isEmpty());
    }

    @Test
    void testUpdatePet() {
        long petId = 12347L;
        Pet pet = createPet(petId, null, null);
        createAndSavePet(pet);
        
        Pet updatedPetData = createPet(petId, "YandexUpdate", PetStatus.sold);

        var response = petService.updatePet(updatedPetData);

        assertEquals(200, response.getStatusCode());
        Pet updatedPet = response.as(Pet.class);
        assertEquals("YandexUpdate", updatedPet.name);
        assertEquals(PetStatus.sold, updatedPet.status);
    }

    @Test
    void testDeletePet() {
        long petId = 12348L;
        Pet pet = createPet(petId, null, null);
        createAndSavePet(pet);
        
        var response = petService.deletePet(petId);

        assertEquals(200, response.getStatusCode());

        var getResponse = petService.getPetById(petId);
        assertEquals(404, getResponse.getStatusCode());
        createdPetIds.remove(petId);
    }
}