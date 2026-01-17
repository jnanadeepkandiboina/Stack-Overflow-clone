package com.stackoverflow.clone.service.impl;

import com.stackoverflow.clone.dto.PostSummaryDto;
import com.stackoverflow.clone.dto.TagResponseDto;
import com.stackoverflow.clone.entity.Post;
import com.stackoverflow.clone.entity.Tag;
import com.stackoverflow.clone.repository.TagRepository;
import com.stackoverflow.clone.service.TagService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;

@Service
public class TagServiceImpl implements TagService {
    private final TagRepository tagRepository;

    @Autowired
    public TagServiceImpl(TagRepository tagRepository){
        this.tagRepository = tagRepository;
    }

    @Override
    public List<TagResponseDto> getAllTags() {
        List<Tag> allTags = tagRepository.findAll();
        List<TagResponseDto> tagResponsesDto = new ArrayList<>();

        for(Tag tag : allTags){
            tagResponsesDto.add(toTagResponseDto(tag));
        }

        return tagResponsesDto;
    }

    public TagResponseDto toTagResponseDto(Tag tag){
        TagResponseDto tagResponseDto = new TagResponseDto();
        tagResponseDto.setName(tag.getName());
        tagResponseDto.setId(tag.getId());
        Set<Post> allTagPosts = tag.getPosts();

        List<PostSummaryDto> postSummaryDtos = new ArrayList<>();

        for(Post post : allTagPosts){
            PostSummaryDto postSummaryDto = new PostSummaryDto();

            postSummaryDto.setId(post.getId());
            postSummaryDto.setTitle(post.getTitle());
            postSummaryDto.setScore(post.getScore());
            postSummaryDto.setPostType(String.valueOf(post.getPostType()));
            postSummaryDto.setCreatedAt(post.getCreatedAt());
            postSummaryDto.setExcerpt(post.getBody()
                    .substring(0, Math.min(post.getBody().length(), 300)));

            postSummaryDtos.add(postSummaryDto);
        }
        tagResponseDto.setPosts(postSummaryDtos);

        return tagResponseDto;
    }
}
