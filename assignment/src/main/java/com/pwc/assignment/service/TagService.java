package com.pwc.assignment.service;

import com.pwc.assignment.domain.TagEntity;

import java.util.List;
import java.util.Set;

public interface TagService {
    Set<TagEntity> findOrCreateTags(List<String> tags);
}
