package com.studencollabfin.server.controller;

import com.studencollabfin.server.model.Post;
import com.studencollabfin.server.service.PostService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.PageRequest; // <-- Add this import
import org.springframework.data.domain.Pageable; // <-- Add this import
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/posts")
public class PostController {

    @Autowired
    private PostService postService;
    
    private String getCurrentUserId() {
        return "anonymous-user-id"; // Placeholder
    }

    @GetMapping
    public List<Post> getAllPosts() {
        // CORRECTED: Create a default Pageable object instead of passing null.
        // This will fetch the first page with 20 posts.
        Pageable pageable = PageRequest.of(0, 20);
        return postService.getFeed(null, pageable).getContent();
    }

    @PostMapping
    public Post createPost(@RequestBody Post newPost) {
        return postService.createPost(getCurrentUserId(), newPost);
    }

    @PutMapping("/{postId}/vote/{optionId}")
    public ResponseEntity<Post> voteOnPoll(@PathVariable String postId, @PathVariable String optionId) {
        Post updatedPost = postService.voteOnPoll(postId, optionId, getCurrentUserId());
        return ResponseEntity.ok(updatedPost);
    }
}