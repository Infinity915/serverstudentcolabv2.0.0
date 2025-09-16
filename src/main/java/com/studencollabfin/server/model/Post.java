package com.studencollabfin.server.model;

import lombok.Data;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;
import java.time.LocalDateTime;
import java.util.List;
import java.util.ArrayList;

@Data
@Document(collection = "posts")
public class Post {
    @Id
    private String id;
    private String title;
    private String authorId;
    private String content;
    private String postType;
    private List<String> tags;
    private List<String> likes;
    private List<Comment> comments;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private boolean isResolved;
    private List<PollOption> pollOptions;
    
    @Data
    public static class Comment {
        private String authorId;
        private String content;
        private LocalDateTime createdAt;
    }

    @Data
    public static class PollOption {
        private String id;
        private String text;
        private List<String> votes; // Stores user IDs who voted

        // A no-argument constructor is needed for deserialization
        public PollOption() {}

        public PollOption(String text) {
            this.id = java.util.UUID.randomUUID().toString(); // Generate a unique ID
            this.text = text;
            this.votes = new ArrayList<>();
        }
    }
}