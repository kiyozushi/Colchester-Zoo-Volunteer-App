package com.example.colchesterzoo.authdemo;

public class Message {
    public String text;
    public String sender;
    public long timestamp;

    public Message(String text, String sender, long timestamp) {
        this.text = text;
        this.sender = sender;
        this.timestamp = timestamp;
    }
}