package com.example.youtubesearchapp;

public class VideoItem {
    public String title;
    public String description;
    public String publishTime;
    public String channelTitle;
    public String thumbnailUrl;

    public VideoItem(String title, String description, String publishTime, String channelTitle, String thumbnailUrl) {
        this.title = title;
        this.description = description;
        this.publishTime = publishTime;
        this.channelTitle = channelTitle;
        this.thumbnailUrl = thumbnailUrl;
    }
}

