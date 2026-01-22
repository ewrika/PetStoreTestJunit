package services;

import io.restassured.response.Response;
import models.Pet;
import models.PetStatus;

import static io.restassured.RestAssured.given;

public class PetService {

    private static final String PET_ENDPOINT = "/v2/pet";

    public Response createPet(Pet pet) {
        return given()
                .contentType("application/json")
                .body(pet)
                .when()
                .post(PET_ENDPOINT);
    }

    public Response getPetById(long petId) {
        return given()
                .when()
                .get(PET_ENDPOINT + "/{petId}", petId);
    }

    public Response updatePet(Pet pet) {
        return given()
                .contentType("application/json")
                .body(pet)
                .when()
                .put(PET_ENDPOINT);
    }

    public Response deletePet(long petId) {
        return given()
                .when()
                .delete(PET_ENDPOINT + "/{petId}", petId);
    }

    public Response findPetsByStatus(PetStatus status) {
        return given()
                .queryParam("status", status)
                .when()
                .get(PET_ENDPOINT + "/findByStatus");
    }
}