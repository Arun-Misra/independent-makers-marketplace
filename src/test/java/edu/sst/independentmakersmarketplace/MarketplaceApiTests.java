package edu.sst.independentmakersmarketplace;

import com.jayway.jsonpath.JsonPath;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;

import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.request;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@DirtiesContext(classMode = DirtiesContext.ClassMode.BEFORE_EACH_TEST_METHOD)
class MarketplaceApiTests {

    private static final String PROFILE = """
            {"shopName": "Clay Studio", "email": "clay@example.test",
             "description": "Makes ceramic kitchenware", "tags": ["ceramics"]}""";

    @Autowired
    private MockMvc mvc;

    @Test
    void profileCanBeCreatedReadReplacedAndPatched() throws Exception {
        int id = createProfile();

        mvc.perform(get("/api/profiles")).andExpect(status().isOk()).andExpect(jsonPath("$", hasSize(1)));
        mvc.perform(get("/api/profiles/" + id))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.shopName").value("Clay Studio"))
                .andExpect(jsonPath("$.email").value("clay@example.test"))
                .andExpect(jsonPath("$.tags[0]").value("ceramics"));

        // Only the supplied field changes, explicit null counts as not supplied
        send(HttpMethod.PATCH, "/api/profiles/" + id, "{\"shopName\": \"Clay House\", \"email\": null}")
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.shopName").value("Clay House"))
                .andExpect(jsonPath("$.email").value("clay@example.test"))
                .andExpect(jsonPath("$.description").value("Makes ceramic kitchenware"))
                .andExpect(jsonPath("$.tags[0]").value("ceramics"));

        // A profile can keep its own email
        send(HttpMethod.PUT, "/api/profiles/" + id, PROFILE.replace("ceramics", "pottery"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(id))
                .andExpect(jsonPath("$.shopName").value("Clay Studio"))
                .andExpect(jsonPath("$.tags", hasSize(1)))
                .andExpect(jsonPath("$.tags[0]").value("pottery"));
    }

    @Test
    void listingCanBeCreatedReadReplacedAndPatched() throws Exception {
        int ownerId = createProfile();
        int id = createListing(ownerId, "\"drinkware\"");

        mvc.perform(get("/api/listings")).andExpect(status().isOk()).andExpect(jsonPath("$", hasSize(1)));
        mvc.perform(get("/api/listings/" + id))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Glazed tea mug"))
                .andExpect(jsonPath("$.ownerId").value(ownerId));

        send(HttpMethod.PATCH, "/api/listings/" + id, "{\"tags\": [\"mugs\"], \"name\": null}")
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Glazed tea mug"))
                .andExpect(jsonPath("$.description").value("Handmade blue stoneware mug"))
                .andExpect(jsonPath("$.tags[0]").value("mugs"));

        send(HttpMethod.PUT, "/api/listings/" + id,
                "{\"name\": \"Bowl\", \"description\": \"Deep bowl\", \"tags\": []}")
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(id))
                .andExpect(jsonPath("$.name").value("Bowl"))
                .andExpect(jsonPath("$.tags", hasSize(0)))
                .andExpect(jsonPath("$.ownerId").value(ownerId));
    }

    @Test
    void tagSearchIgnoresCaseAndMatchesTheWholeTagOnce() throws Exception {
        int ownerId = createProfile();
        createListing(ownerId, "\"Drinkware\", \"drinkware\"");

        mvc.perform(get("/api/profiles/search?tag=CeRaMiCs")).andExpect(jsonPath("$", hasSize(1)));
        mvc.perform(get("/api/listings/search?tag=DRINKware")).andExpect(jsonPath("$", hasSize(1)));
        mvc.perform(get("/api/listings/search?tag=drink"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(0)));
        mvc.perform(get("/api/profiles/search?tag= ")).andExpect(status().isBadRequest());
        mvc.perform(get("/api/listings/search")).andExpect(status().isBadRequest());
    }

    @Test
    void listingsAreFoundByOwner() throws Exception {
        int ownerId = createProfile();
        mvc.perform(get("/api/listings/by-owner/" + ownerId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(0)));

        createListing(ownerId, "\"drinkware\"");
        mvc.perform(get("/api/listings/by-owner/" + ownerId)).andExpect(jsonPath("$", hasSize(1)));
        mvc.perform(get("/api/listings/by-owner/999")).andExpect(status().isNotFound());
    }

    @Test
    void duplicateEmailIsAConflict() throws Exception {
        createProfile();
        String upperCase = PROFILE.replace("clay@example.test", "CLAY@example.test");
        send(HttpMethod.POST, "/api/profiles", upperCase).andExpect(status().isConflict());

        int other = idOf(send(HttpMethod.POST, "/api/profiles", PROFILE.replace("clay@", "wood@")));
        send(HttpMethod.PUT, "/api/profiles/" + other, upperCase).andExpect(status().isConflict());
        send(HttpMethod.PATCH, "/api/profiles/" + other, "{\"email\": \"Clay@Example.test\"}")
                .andExpect(status().isConflict());
    }

    @Test
    void invalidInputIsABadRequest() throws Exception {
        int id = createProfile();
        send(HttpMethod.POST, "/api/profiles", "{}").andExpect(status().isBadRequest());
        send(HttpMethod.POST, "/api/profiles", PROFILE.replace("clay@example.test", "clay"))
                .andExpect(status().isBadRequest());
        send(HttpMethod.PUT, "/api/profiles/" + id, "{\"shopName\": \"Only a name\"}")
                .andExpect(status().isBadRequest());
        send(HttpMethod.PATCH, "/api/profiles/" + id, "{\"email\": \"\"}").andExpect(status().isBadRequest());
        send(HttpMethod.PATCH, "/api/profiles/" + id, "{\"tags\": [null]}").andExpect(status().isBadRequest());
        send(HttpMethod.POST, "/api/listings", "{\"name\": \"No owner\"}").andExpect(status().isBadRequest());
        mvc.perform(get("/api/profiles/abc")).andExpect(status().isBadRequest());
    }

    @Test
    void missingRecordsAreNotFound() throws Exception {
        String listing = "{\"name\": \"Mug\", \"description\": \"Blue\", \"tags\": [], \"ownerId\": 999}";
        send(HttpMethod.POST, "/api/listings", listing).andExpect(status().isNotFound());
        for (String path : new String[] {"/api/profiles/999", "/api/listings/999"}) {
            mvc.perform(get(path)).andExpect(status().isNotFound());
            send(HttpMethod.PATCH, path, "{}").andExpect(status().isNotFound());
        }
        send(HttpMethod.PUT, "/api/profiles/999", PROFILE).andExpect(status().isNotFound());
        send(HttpMethod.PUT, "/api/listings/999", listing).andExpect(status().isNotFound());
    }

    private int createProfile() throws Exception {
        return idOf(send(HttpMethod.POST, "/api/profiles", PROFILE));
    }

    private int createListing(int ownerId, String tags) throws Exception {
        return idOf(send(HttpMethod.POST, "/api/listings", """
                {"name": "Glazed tea mug", "description": "Handmade blue stoneware mug",
                 "tags": [%s], "ownerId": %d}""".formatted(tags, ownerId)));
    }

    private int idOf(ResultActions result) throws Exception {
        String body = result.andExpect(status().isCreated()).andReturn().getResponse().getContentAsString();
        return JsonPath.read(body, "$.id");
    }

    private ResultActions send(HttpMethod method, String path, String body) throws Exception {
        return mvc.perform(request(method, path).contentType(MediaType.APPLICATION_JSON).content(body));
    }
}
