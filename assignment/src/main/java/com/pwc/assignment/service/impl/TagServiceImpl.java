package com.pwc.assignment.service.impl;

import com.pwc.assignment.domain.TagEntity;
import com.pwc.assignment.repository.TagRepository;
import com.pwc.assignment.service.TagService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Collections;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Service
public class TagServiceImpl implements TagService {
    private final TagRepository tagRepository;

    @Autowired
    public TagServiceImpl(TagRepository tagRepository) {
        this.tagRepository = tagRepository;
    }

    @Override
    public Set<TagEntity> findOrCreateTags(List<String> tagNames) {
        if (tagNames == null || tagNames.isEmpty()) return Collections.emptySet();

        Set<TagEntity> res = tagRepository.findByNameIn(tagNames);
        Set<String> existNames = res.stream().map(TagEntity::getName).collect(Collectors.toSet());
        List<TagEntity> newTags = tagNames.stream().filter(name -> !existNames.contains(name)).map(TagEntity::new).toList();

        if (!newTags.isEmpty()) {
            List<TagEntity> savedNewTags = tagRepository.saveAll(newTags);
            res.addAll(savedNewTags);
        }

        return res;
    }
}
