package builders;

import models.Category;
import models.Pet;
import models.PetStatus;
import models.Tag;
import java.util.Arrays;
import java.util.List;

public class PetBuilder {
    private long id = 12345L;
    private String name = "Yandex";
    private Category category;
    private List<String> photoUrls = Arrays.asList("https://yastatic.net/s3/fiji-static/_/BhSOy0uVxgiuSYKBBKCi2JGQy6U.png");
    private List<Tag> tags;
    private PetStatus status = PetStatus.available;

    public PetBuilder withId(long id) {
        this.id = id;
        return this;
    }

    public PetBuilder withName(String name) {
        this.name = name;
        return this;
    }

    public PetBuilder withCategory(Category category) {
        this.category = category;
        return this;
    }

    public PetBuilder withPhotoUrls(List<String> photoUrls) {
        this.photoUrls = photoUrls;
        return this;
    }

    public PetBuilder withTags(List<Tag> tags) {
        this.tags = tags;
        return this;
    }

    public PetBuilder withStatus(PetStatus status) {
        this.status = status;
        return this;
    }

    public Pet build() {
        Pet pet = new Pet();
        pet.id = id;
        pet.name = name;
        pet.category = category != null ? category : createDefaultCategory();
        pet.photoUrls = photoUrls;
        pet.tags = tags != null ? tags : Arrays.asList(createDefaultTag());
        pet.status = status;
        return pet;
    }

    private Category createDefaultCategory() {
        Category category = new Category();
        category.id = 1L;
        category.name = "Dogs";
        return category;
    }

    private Tag createDefaultTag() {
        Tag tag = new Tag();
        tag.id = 1L;
        tag.name = "friendly";
        return tag;
    }
}
