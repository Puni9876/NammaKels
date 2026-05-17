package com.example.nammakelsa;

public class Conversation {
    private String id;
    private String name;
    private String lastMessage;
    private String time;
    private boolean unread;

    public Conversation(String id, String name, String lastMessage, String time, boolean unread) {
        this.id = id;
        this.name = name;
        this.lastMessage = lastMessage;
        this.time = time;
        this.unread = unread;
    }

    public String getId() { return id; }
    public String getName() { return name; }
    public String getLastMessage() { return lastMessage; }
    public String getTime() { return time; }
    public boolean isUnread() { return unread; }
}
