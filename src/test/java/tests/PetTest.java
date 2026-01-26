package tests;

import base.BaseTest;
import builders.PetBuilder;
import models.Pet;
import models.PetStatus;
import org.junit.jupiter.api.*;
import services.PetService;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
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

    private long createAndSavePet(Pet pet) {
        var response = petService.createPet(pet);
        assertEquals(200, response.getStatusCode(), "Ожидался статус код 200 при создании питомца");
        createdPetIds.add(pet.id);
        return pet.id;
    }

    @Test
    void testCreatePet() {
        Pet pet = new PetBuilder().build();
        long petId = createAndSavePet(pet);
        var response = petService.getPetById(petId);
        Pet createdPet = response.as(Pet.class);
        assertEquals("Yandex", createdPet.name);
    }

    @Test
    void testGetPetById() {
        long petId = 12346L;
        Pet pet = new PetBuilder()
                .withId(petId)
                .build();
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
        Pet pet = new PetBuilder()
                .withId(petId)
                .build();
        createAndSavePet(pet);
        
        Pet updatedPetData = new PetBuilder()
                .withId(petId)
                .withName("YandexUpdate")
                .withStatus(PetStatus.sold)
                .build();

        var response = petService.updatePet(updatedPetData);

        assertEquals(200, response.getStatusCode());
        Pet updatedPet = response.as(Pet.class);
        assertEquals("YandexUpdate", updatedPet.name);
        assertEquals(PetStatus.sold, updatedPet.status);
    }

    @Test
    void testDeletePet() {
        long petId = 12348L;
        Pet pet = new PetBuilder()
                .withId(petId)
                .build();
        createAndSavePet(pet);
        
        var response = petService.deletePet(petId);

        assertEquals(200, response.getStatusCode());

        var getResponse = petService.getPetById(petId);
        assertEquals(404, getResponse.getStatusCode());
        createdPetIds.remove(petId);
    }
}