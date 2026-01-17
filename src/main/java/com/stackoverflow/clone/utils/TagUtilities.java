package com.stackoverflow.clone.utils;

import com.stackoverflow.clone.entity.Tag;
import com.stackoverflow.clone.repository.TagRepository;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Component
//@AllArgsConstructor
public class TagUtilities {

    private final TagRepository tagRepository;

    public TagUtilities(TagRepository tagRepository) {
        this.tagRepository = tagRepository;
    }

    public Set<Tag> parseTagNames(String tags) {

        Set<Tag> tagEntities = new HashSet<>();

        if(tags == null || tags.isBlank()) {
            return tagEntities;
        }

        String[] splitTags = tags.split("[,#]+");

        for(String t : splitTags) {
            String tagName = t.trim().toLowerCase();

            if(tagName.isEmpty())
                continue;

            Tag tag = tagRepository.findByName(tagName)
                    .orElseGet(() -> {
                        Tag newTag = new Tag();
                        newTag.setName(tagName);
                        return tagRepository.save(newTag);
                    });

            tagEntities.add(tag);
        }
        return tagEntities;
    }

    public static List<String> extractTagNames(Set<Tag> tags) {

        List<String> names = new ArrayList<>();

        if (tags == null || tags.isEmpty()) {
            return names;
        }

        for (Tag tag : tags) {
            if (tag != null && tag.getName() != null) {
                names.add(tag.getName());
            }
        }

        return names;
    }

}