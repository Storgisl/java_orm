package ru.storgi.ormlearningplatform.service;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import ru.storgi.ormlearningplatform.entity.Tag;
import ru.storgi.ormlearningplatform.dto.api.TagResponse;
import ru.storgi.ormlearningplatform.exception.ResourceNotFoundException;
import ru.storgi.ormlearningplatform.repository.TagRepository;

@Service
@Transactional
public class TagService {

    private final TagRepository tagRepository;

    public TagService(TagRepository tagRepository) {
        this.tagRepository = tagRepository;
    }

    public TagResponse createTag(String name) {
        ensureNameAvailable(name, null);
        return toResponse(tagRepository.save(new Tag(name)));
    }

    @Transactional(readOnly = true)
    public TagResponse getTag(Long id) {
        return toResponse(requireTag(id));
    }

    @Transactional(readOnly = true)
    public List<TagResponse> getAllTags() {
        return tagRepository.findAll()
                .stream()
                .map(this::toResponse)
                .toList();
    }

    public TagResponse updateTag(Long id, String name) {
        Tag tag = requireTag(id);
        ensureNameAvailable(name, id);

        tag.setName(name);
        return toResponse(tagRepository.save(tag));
    }

    public void deleteTag(Long id) {
        tagRepository.delete(requireTag(id));
    }

    private Tag requireTag(Long id) {
        return tagRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Тег с ID " + id + " не найден"));
    }

    private void ensureNameAvailable(String name, Long currentId) {
        tagRepository.findByName(name).ifPresent(existing -> {
            if (!existing.getId().equals(currentId)) {
                throw new IllegalStateException(
                        "Тег с названием " + name + " уже существует");
            }
        });
    }

    private TagResponse toResponse(Tag tag) {
        return new TagResponse(tag.getId(), tag.getName());
    }
}
