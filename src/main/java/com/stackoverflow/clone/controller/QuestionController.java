package com.stackoverflow.clone.controller;

import com.stackoverflow.clone.dto.CommentDto;
import com.stackoverflow.clone.dto.QuestionRequestDto;
import com.stackoverflow.clone.dto.QuestionResponseDto;
import com.stackoverflow.clone.entity.User;
import com.stackoverflow.clone.service.CommentService;
import com.stackoverflow.clone.service.PostService;
import com.stackoverflow.clone.service.SavePostService;
import com.stackoverflow.clone.service.UserService;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;

import java.security.Principal;
import java.util.List;

@Controller
@AllArgsConstructor
@RequestMapping("/post")
public class QuestionController {
    private final PostService postService;
    private final CommentService commentService;
    private final UserService userService;
    private final SavePostService savePostService;

    @RequestMapping("/askQuestion")
    public String showCreateForm(Model model) {
        model.addAttribute("question", new QuestionRequestDto());
        return "post/ask";
    }

    @RequestMapping("/view/{id}")
    public String viewQuestions(Model model, @PathVariable Long id, Principal principal) {
        String userEmail = (principal != null) ? principal.getName() : null;

        QuestionResponseDto question = postService.getQuestionById(id, userEmail);
        List<CommentDto> comments = commentService.getCommentsByPostId(question.getId(), userEmail);

        model.addAttribute("question", question);
        model.addAttribute("answers", question.getAnswers());
        model.addAttribute("questionCommentList", comments);

        if (principal != null) {
            User user = userService.getUserByEmail(principal.getName());

            if (user != null) {
                model.addAttribute("currentUserId", user.getId());
                model.addAttribute("isLoggedIn", true);

                boolean isOwner = question.getAuthor() != null && question.getAuthor().getId().equals(user.getId());
                model.addAttribute("isOwner", isOwner);

                boolean isSaved = savePostService.isSaved(id, user);
                question.setSaved(isSaved);
            } else {
                model.addAttribute("currentUserId", -1L);
                model.addAttribute("isLoggedIn", false);
            }
        } else {
            model.addAttribute("currentUserId", -1L);
            model.addAttribute("isLoggedIn", false);
        }

        return "post/view";
    }

    @RequestMapping("/create")
    public String createQuestion(@ModelAttribute("question") QuestionRequestDto question,
                                 Principal principal, Model model) {
        boolean isDuplicate = postService.isDuplicateQuestion(question);
        if(isDuplicate){
            model.addAttribute("isDuplicate" , true);
            model.addAttribute("question", question);
            return "post/ask";

        }
        else{
            postService.createQuestion(question, principal.getName());
            return "redirect:/";
        }
    }

    @RequestMapping(value = "/edit/{id}", method = RequestMethod.GET)
    public String showEditQuestionForm(@PathVariable Long id,
                                       Model model,
                                       Principal principal) {
        QuestionResponseDto existingQuestion = postService.getQuestionById(id, principal.getName());

        QuestionRequestDto formDto = new QuestionRequestDto();
        formDto.setId(existingQuestion.getId());
        formDto.setTitle(existingQuestion.getTitle());
        formDto.setBody(existingQuestion.getBody());

        if (existingQuestion.getTags() != null) {
            formDto.setTags(String.join(", ", existingQuestion.getTags()));
        }

        model.addAttribute("question", formDto);
        return "post/ask";
    }

    @RequestMapping(value = "/edit/{id}", method = RequestMethod.POST)
    public String processEditQuestionForm(@PathVariable Long id,
                                          @ModelAttribute QuestionRequestDto questionRequestDto,
                                          Model model,
                                          Principal principal) {
        questionRequestDto.setId(id);
        postService.updateQuestion(questionRequestDto);
        return "redirect:/post/view/" + id;
    }

    @RequestMapping("/delete/{id}")
    public String deleteQuestion(@PathVariable Long id) {
        postService.deleteQuestionById(id);
        return "redirect:/";
    }

    @RequestMapping("/close/{id}")
    public String closeQuestion(@PathVariable Long id) {
        postService.closeQuestion(id);
        return "redirect:/post/view/" + id;
    }

//    private void markCommentOwnershipRecursive(CommentDto comment,
//                                               String loggedInUser) {
//        boolean isOwner = loggedInUser != null &&
//                comment.getAuthorEmail().equalsIgnoreCase(loggedInUser);
//
//        comment.setCommentOwner(isOwner);
//
//        if (comment.getReplies() != null) {
//            for (CommentDto reply : comment.getReplies()) {
//                markCommentOwnershipRecursive(reply, loggedInUser);
//            }
//        }
//    }
}
