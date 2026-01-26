package base;

import io.restassured.RestAssured;
import org.junit.jupiter.api.BeforeAll;

import java.util.Set;

public class BaseTest {

    @BeforeAll
    static void setup() {
        RestAssured.baseURI = "https://petstore.swagger.io/";
    }
}