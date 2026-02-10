package com.example.emotilog;

import java.io.Serializable;

 // Data model class representing a single logged emotion entry.
 // Implements Serializable to allow for potential data passing or storage.

public class EmotionRecord implements Serializable {
    private final String name;
    private final String emoji;
    private final String timestamp;

    // Constructor for creating a new emotion log entry.
    // @param name: The name of the emotion (e.g., "Happy").
    // @param emoji: The visual emoji representation.
    // @param timestamp: The exact date and time the emotion was logged.

    public EmotionRecord(String name, String emoji, String timestamp) {
        this.name = name;
        this.emoji = emoji;
        this.timestamp = timestamp;
    }

    // Getter methods for accessing private fields
    public String getName() { return name; }
    public String getEmoji() { return emoji; }
    public String getTimestamp() { return timestamp; }


     // Formats the log entry for display in the summary list.

    @Override
    public String toString() {
        return emoji + " " + name + " – " + timestamp;
    }
}
