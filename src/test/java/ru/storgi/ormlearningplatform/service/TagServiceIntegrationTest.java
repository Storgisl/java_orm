package ru.storgi.ormlearningplatform.service;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import ru.storgi.ormlearningplatform.dto.api.TagResponse;
import ru.storgi.ormlearningplatform.exception.ResourceNotFoundException;
import ru.storgi.ormlearningplatform.repository.TagRepository;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@Transactional
class TagServiceIntegrationTest {

    @Autowired
    private TagService tagService;

    @Autowired
    private TagRepository tagRepository;

    @Test
    void createsAndRetrievesTag() {
        String name = uniqueName();

        TagResponse created = tagService.createTag(name);

        assertNotNull(created.id());
        assertEquals(name, created.name());

        TagResponse retrieved = tagService.getTag(created.id());

        assertEquals(created.id(), retrieved.id());
        assertEquals(name, retrieved.name());
        assertTrue(tagRepository.existsById(created.id()));
    }

    @Test
    void returnsAllTags() {
        TagResponse created = tagService.createTag(uniqueName());

        assertTrue(tagService.getAllTags().stream()
                .anyMatch(tag -> tag.id().equals(created.id())));
    }

    @Test
    void updatesTag() {
        TagResponse created = tagService.createTag(uniqueName());
        String updatedName = uniqueName();

        TagResponse updated = tagService.updateTag(
                created.id(), updatedName);

        assertEquals(updatedName, updated.name());

        assertEquals(updatedName,
                tagRepository.findById(created.id())
                        .orElseThrow()
                        .getName());
    }

    @Test
    void rejectsDuplicateTagName() {
        String name = uniqueName();

        tagService.createTag(name);

        assertThrows(IllegalStateException.class,
                () -> tagService.createTag(name));
    }

    @Test
    void deletesTag() {
        TagResponse created = tagService.createTag(uniqueName());

        tagService.deleteTag(created.id());

        assertFalse(tagRepository.existsById(created.id()));
        assertThrows(ResourceNotFoundException.class,
                () -> tagService.getTag(created.id()));
    }

    @Test
    void reportsMissingTag() {
        assertThrows(ResourceNotFoundException.class,
                () -> tagService.getTag(-999L));
    }

    private String uniqueName() {
        return "Tag " + UUID.randomUUID();
    }
}
