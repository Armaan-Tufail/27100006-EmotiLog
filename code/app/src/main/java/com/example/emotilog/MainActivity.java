package com.example.emotilog;

import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.StateListDrawable;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.widget.Button;
import android.widget.GridLayout;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

 // Main activity of the EmotiLog application.
 // Manages the user interface for logging emotions and viewing a summary log.

public class MainActivity extends AppCompatActivity {

    // List to store all emotion records logged by the user
    private final ArrayList<EmotionRecord> logs = new ArrayList<>();
    
    // UI elements for the main menu and summary views
    private GridLayout emotionGrid;
    private LinearLayout summaryContainer;
    private ScrollView emotionScroll;
    private ScrollView summaryScroll;
    private Button btnSummaryTab;
    
    // Flag to track whether the user is currently viewing the summary
    private boolean isShowingSummary = false;

    // Data array containing emotion names and their corresponding emojis
    private final String[][] emotions = {
            {"Happy", "😊"},
            {"Sad", "😢"},
            {"Angry", "😠"},
            {"Excited", "🤩"},
            {"Surprised", "😲"},
            {"Annoyed", "😒"},
            {"Disgusted", "🤢"},
            {"Grateful", "🤲"},
            {"Hopeful", "🤞"}
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        // Set the content view from activity_main layout
        setContentView(R.layout.activity_main);

        // Initialize UI components from the layout
        emotionGrid = findViewById(R.id.emotionGrid);
        summaryContainer = findViewById(R.id.summaryContainer);
        emotionScroll = findViewById(R.id.emotionScroll);
        summaryScroll = findViewById(R.id.summaryScroll);
        btnSummaryTab = findViewById(R.id.btnSummaryTab);

        // Define visual pressed feedback for the navigation button (Dark green when pressed)
        StateListDrawable summaryBtnBg = new StateListDrawable();
        summaryBtnBg.addState(new int[]{android.R.attr.state_pressed}, new ColorDrawable(Color.parseColor("#2E7D32")));
        summaryBtnBg.addState(new int[]{}, new ColorDrawable(Color.parseColor("#4CAF50")));
        btnSummaryTab.setBackground(summaryBtnBg);
        
        // Style the navigation button text for high visibility
        btnSummaryTab.setTextSize(20);
        btnSummaryTab.setTypeface(null, Typeface.BOLD);

        // Programmatically generate and add emotion buttons to the grid
        setupEmotionButtons();

        // Set click listener for the top navigation button to toggle between views
        btnSummaryTab.setOnClickListener(v -> {
            if (isShowingSummary) {
                showEmotions();
            } else {
                showSummary();
            }
        });
    }

     // Creates custom square-ish buttons for each emotion in the data array.
     // Each button contains an emoji and a bold label.

    private void setupEmotionButtons() {
        for (String[] emotion : emotions) {
            // Container for the emoji and text to be stacked vertically
            LinearLayout btnLayout = new LinearLayout(this);
            btnLayout.setOrientation(LinearLayout.VERTICAL);
            btnLayout.setGravity(Gravity.CENTER);
            btnLayout.setPadding(10, 10, 10, 10);
            btnLayout.setClickable(true);
            btnLayout.setFocusable(true);
            
            // Visual feedback for emotion buttons (Green to Dark Green)
            StateListDrawable states = new StateListDrawable();
            states.addState(new int[]{android.R.attr.state_pressed}, new ColorDrawable(Color.parseColor("#2E7D32")));
            states.addState(new int[]{}, new ColorDrawable(Color.parseColor("#4CAF50")));
            btnLayout.setBackground(states);

            // Large Emoji display
            TextView emojiTv = new TextView(this);
            emojiTv.setText(emotion[1]);
            emojiTv.setTextSize(40);
            emojiTv.setGravity(Gravity.CENTER);
            emojiTv.setTextColor(Color.WHITE);

            // Bold Emotion name display
            TextView nameTv = new TextView(this);
            nameTv.setText(emotion[0]);
            nameTv.setTextSize(20);
            nameTv.setTypeface(null, Typeface.BOLD);
            nameTv.setGravity(Gravity.CENTER);
            nameTv.setTextColor(Color.WHITE);

            btnLayout.addView(emojiTv);
            btnLayout.addView(nameTv);

            // Configure the layout for a 3-column responsive grid
            GridLayout.LayoutParams params = new GridLayout.LayoutParams();
            params.width = 0;
            params.height = GridLayout.LayoutParams.WRAP_CONTENT;
            params.columnSpec = GridLayout.spec(GridLayout.UNDEFINED, 1f);
            params.setMargins(10, 10, 10, 10);
            btnLayout.setLayoutParams(params);
            btnLayout.setMinimumHeight(300);

            // Log the emotion and timestamp when the button is clicked
            btnLayout.setOnClickListener(v -> logEmotion(emotion[0], emotion[1]));
            emotionGrid.addView(btnLayout);
        }
    }


     // Records a new emotion event with the current system date and time.
     // Accuracy is maintained up to the second.

    private void logEmotion(String name, String emoji) {
        String timestamp = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault()).format(new Date());
        logs.add(new EmotionRecord(name, emoji, timestamp));
    }


     // Switches the UI to the Summary view.
     // Displays daily totals and a detailed chronological log for the current day.

    private void showSummary() {
        summaryContainer.removeAllViews();
        String today = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(new Date());
        
        // Add header for the summary view
        TextView title = new TextView(this);
        title.setText("Summary for " + today);
        title.setTextColor(Color.WHITE);
        title.setTextSize(22);
        title.setPadding(0, 10, 0, 40);
        summaryContainer.addView(title);

        Map<String, Integer> counts = new HashMap<>();
        ArrayList<EmotionRecord> todaysLogs = new ArrayList<>();
        
        // Filter logs for the current day and calculate frequency counts
        for (EmotionRecord record : logs) {
            if (record.getTimestamp().startsWith(today)) {
                todaysLogs.add(record);
                String key = record.getEmoji() + " " + record.getName();
                counts.put(key, counts.getOrDefault(key, 0) + 1);
            }
        }

        if (todaysLogs.isEmpty()) {
            TextView empty = new TextView(this);
            empty.setText("No emotions logged for today yet.");
            empty.setTextColor(Color.GRAY);
            summaryContainer.addView(empty);
        } else {
            // Display Section: Daily Totals
            TextView countsHeader = new TextView(this);
            countsHeader.setText("Totals:");
            countsHeader.setTextColor(Color.parseColor("#4CAF50"));
            countsHeader.setTextSize(18);
            countsHeader.setPadding(0, 0, 0, 10);
            summaryContainer.addView(countsHeader);

            for (Map.Entry<String, Integer> entry : counts.entrySet()) {
                TextView countTv = new TextView(this);
                countTv.setText(entry.getKey() + ": " + entry.getValue());
                countTv.setTextColor(Color.WHITE);
                countTv.setTextSize(16);
                countTv.setPadding(20, 5, 0, 5);
                summaryContainer.addView(countTv);
            }

            // Display Section: Chronological Log with en dash formatting
            TextView logsHeader = new TextView(this);
            logsHeader.setText("\nDaily Log for " + today);
            logsHeader.setTextColor(Color.parseColor("#4CAF50"));
            logsHeader.setTextSize(18);
            logsHeader.setPadding(0, 20, 0, 10);
            summaryContainer.addView(logsHeader);

            for (EmotionRecord record : todaysLogs) {
                TextView tv = new TextView(this);
                tv.setText(record.toString());
                tv.setTextColor(Color.WHITE);
                tv.setTextSize(14);
                tv.setPadding(20, 8, 0, 8);
                summaryContainer.addView(tv);
            }
        }
        
        // Update visibility and button text for the summary view
        emotionScroll.setVisibility(View.GONE);
        summaryScroll.setVisibility(View.VISIBLE);
        btnSummaryTab.setText("Back to Main Menu");
        isShowingSummary = true;
    }


     // Reverts the UI back to the main menu (Emotion Selection) view.
    private void showEmotions() {
        summaryScroll.setVisibility(View.GONE);
        emotionScroll.setVisibility(View.VISIBLE);
        btnSummaryTab.setText("View Emotion Log");
        isShowingSummary = false;
    }
}
