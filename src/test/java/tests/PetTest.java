package tests;

import base.BaseTest;
import models.Category;
import models.Pet;
import models.PetStatus;
import models.Tag;
import org.junit.jupiter.api.*;
import services.PetService;
import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
public class PetTest extends BaseTest {

    private PetService petService;
    private static long petId;

    @BeforeEach
    void setUp() {
        petService = new PetService();
    }

    @Test
    @org.junit.jupiter.api.Order(1)
    void testCreatePet() {
        Pet pet = new Pet();
        pet.id = 12345L;
        pet.name = "Yandex";

        Category category = new Category();
        category.id = 1L;
        category.name = "Dogs";
        pet.category = category;

        pet.photoUrls = Arrays.asList("https://yastatic.net/s3/fiji-static/_/BhSOy0uVxgiuSYKBBKCi2JGQy6U.png");

        Tag tag = new Tag();
        tag.id = 1L;
        tag.name = "friendly";
        pet.tags = Arrays.asList(tag);

        pet.status = PetStatus.available;

        var response = petService.createPet(pet);

        assertEquals(200, response.getStatusCode());
        Pet createdPet = response.as(Pet.class);
        assertEquals("Yandex", createdPet.name);
        petId = createdPet.id;
    }

    @Test
    @org.junit.jupiter.api.Order(2)
    void testGetPetById() {
        var response = petService.getPetById(petId);

        assertEquals(200, response.getStatusCode());
        Pet pet = response.as(Pet.class);
        assertEquals("Yandex", pet.name);
        assertEquals(petId, pet.id);
    }

    @Test
    @org.junit.jupiter.api.Order(3)
    void testFindPetsByStatus() {
        var response = petService.findPetsByStatus(PetStatus.available);

        assertEquals(200, response.getStatusCode());
        List<Pet> pets = Arrays.asList(response.as(Pet[].class));
        assertFalse(pets.isEmpty());
    }

    @Test
    @org.junit.jupiter.api.Order(4)
    void testUpdatePet() {
        Pet pet = new Pet();
        pet.id = petId;
        pet.name = "Yandex Updated";
        pet.status = PetStatus.sold;

        var response = petService.updatePet(pet);

        assertEquals(200, response.getStatusCode());
        Pet updatedPet = response.as(Pet.class);
        assertEquals("Yandex Updated", updatedPet.name);
        assertEquals(PetStatus.sold, updatedPet.status);
    }

    @Test
    @org.junit.jupiter.api.Order(5)
    void testDeletePet() {
        var response = petService.deletePet(petId);

        assertEquals(200, response.getStatusCode());

        var getResponse = petService.getPetById(petId);
        assertEquals(404, getResponse.getStatusCode());
    }
}