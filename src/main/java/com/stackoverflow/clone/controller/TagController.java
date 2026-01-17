package com.stackoverflow.clone.controller;

import com.stackoverflow.clone.dto.TagResponseDto;
import com.stackoverflow.clone.entity.Tag;
import com.stackoverflow.clone.service.impl.TagServiceImpl;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.stereotype.Controller;
import org.springframework.stereotype.Service;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.RequestMapping;

import java.util.List;

@Service
@Controller
@RequestMapping("/tags")
public class TagController {
    private final TagServiceImpl tagServiceImpl;

    @Autowired
    public TagController(TagServiceImpl tagServiceImpl){
        this.tagServiceImpl = tagServiceImpl;
    }

    @RequestMapping("")
    public String showAllTags(Model model){
        List<TagResponseDto> allTags = tagServiceImpl.getAllTags();
        model.addAttribute("alltags" , allTags);
        return "home/tags-page";
    }
}
