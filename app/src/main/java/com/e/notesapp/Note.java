package com.e.notesapp;

import com.google.firebase.Timestamp;

import java.util.Date;

public class Note {
    private String title;
    private String text;
    private Timestamp time;

    public Note(){
        time = new Timestamp(new Date());
    }

    public Note(String title, String text){
        time = new Timestamp(new Date());
        this.title = title;
        this.text = text;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getText() {
        return text;
    }

    public void setText(String text) {
        this.text = text;
    }

    public Timestamp getTime() {
        return time;
    }

    public void setTime(Timestamp time) {
        this.time = time;
    }
}
