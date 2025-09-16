package com.studencollabfin.server.service;

import com.studencollabfin.server.model.Post;
import com.studencollabfin.server.model.User;
import com.studencollabfin.server.repository.PostRepository;
import com.studencollabfin.server.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import java.time.LocalDateTime;
import java.util.ArrayList;

@Service
public class PostService {
    
    @Autowired
    private PostRepository postRepository;
    
    @Autowired
    private UserRepository userRepository;
    
    @Autowired
    private UserService userService; // Assuming this service exists for XP

    public Post createPost(String userId, Post post) {
        // TEMPORARILY COMMENT OUT THIS BLOCK UNTIL LOGIN IS IMPLEMENTED
        /*
        User user = userRepository.findById(userId)
            .orElseThrow(() -> new RuntimeException("User not found with id: " + userId));
        */

        post.setAuthorId(userId); // We'll still assign the placeholder ID
        post.setCreatedAt(LocalDateTime.now());
        post.setUpdatedAt(LocalDateTime.now());
        post.setLikes(new ArrayList<>());
        post.setComments(new ArrayList<>());

        if ("poll".equalsIgnoreCase(post.getPostType()) && post.getPollOptions() != null) {
            post.getPollOptions().forEach(option -> {
                option.setId(java.util.UUID.randomUUID().toString());
                option.setVotes(new ArrayList<>());
            });
        }
        
        Post savedPost = postRepository.save(post);
        
        // TEMPORARILY COMMENT OUT THIS LINE AS WELL
        // userService.awardPostXP(userId); 
        
        return savedPost;
    }
    
    public Post voteOnPoll(String postId, String optionId, String userId) {
        Post post = postRepository.findById(postId)
            .orElseThrow(() -> new RuntimeException("Post not found"));

        if (post.getPollOptions() != null) {
            post.getPollOptions().stream()
                .filter(option -> option.getId().equals(optionId))
                .findFirst()
                .ifPresent(option -> {
                    if (option.getVotes() == null) {
                        option.setVotes(new ArrayList<>());
                    }
                    if (!option.getVotes().contains(userId)) {
                        option.getVotes().add(userId);
                    }
                });
        }
        return postRepository.save(post);
    }
    
    public Post addComment(String postId, String userId, Post.Comment comment) {
        Post post = postRepository.findById(postId)
            .orElseThrow(() -> new RuntimeException("Post not found"));
            
        if (post.getComments() == null) {
            post.setComments(new ArrayList<>());
        }
        
        comment.setAuthorId(userId);
        comment.setCreatedAt(LocalDateTime.now());
        post.getComments().add(comment);

        userService.awardCommentXP(userId);
        
        return postRepository.save(post);
    }

    public Post toggleLike(String postId, String userId) {
        Post post = postRepository.findById(postId)
            .orElseThrow(() -> new RuntimeException("Post not found"));
            
        if (post.getLikes() == null) {
            post.setLikes(new ArrayList<>());
        }
        
        if (post.getLikes().contains(userId)) {
            post.getLikes().remove(userId);
        } else {
            post.getLikes().add(userId);
        }
        
        return postRepository.save(post);
    }

    public Page<Post> getFeed(String collegeId, Pageable pageable) {
        if (pageable == null) {
            throw new IllegalArgumentException("Pageable must not be null");
        }
        return postRepository.findAll(pageable);
    }

    public void deletePost(String postId, String userId) {
        Post post = postRepository.findById(postId)
            .orElseThrow(() -> new RuntimeException("Post not found"));
            
        if (!post.getAuthorId().equals(userId)) {
            throw new RuntimeException("Not authorized to delete this post");
        }
        
        postRepository.delete(post);
    }
}