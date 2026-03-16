package com.example.instagramclone.models;

public class User {
    private String userId;
    private String email;
    private String username;
    private String fullname;
    private String bio;
    private String profileImageUrl;
    private int followersCount;
    private int followingCount;
    private int postsCount;

    public User() {
        // Required for Firebase
    }

    public User(String userId, String email, String username, String fullname) {
        this.userId = userId;
        this.email = email;
        this.username = username;
        this.fullname = fullname;
        this.bio = "";
        this.profileImageUrl = "";
        this.followersCount = 0;
        this.followingCount = 0;
        this.postsCount = 0;
    }

    // Getters and Setters
    public String getUserId() { return userId; }
    public void setUserId(String userId) { this.userId = userId; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }

    public String getFullname() { return fullname; }
    public void setFullname(String fullname) { this.fullname = fullname; }

    public String getBio() { return bio; }
    public void setBio(String bio) { this.bio = bio; }

    public String getProfileImageUrl() { return profileImageUrl; }
    public void setProfileImageUrl(String profileImageUrl) { this.profileImageUrl = profileImageUrl; }

    public int getFollowersCount() { return followersCount; }
    public void setFollowersCount(int followersCount) { this.followersCount = followersCount; }

    public int getFollowingCount() { return followingCount; }
    public void setFollowingCount(int followingCount) { this.followingCount = followingCount; }

    public int getPostsCount() { return postsCount; }
    public void setPostsCount(int postsCount) { this.postsCount = postsCount; }
}
