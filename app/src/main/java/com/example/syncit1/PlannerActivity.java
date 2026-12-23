package com.example.syncit1;

import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.PagerSnapHelper;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.List;

public class PlannerActivity extends AppCompatActivity {

    private RecyclerView daysRecyclerView;
    private TextView txtSelectedDay;

    private DayAdapter dayAdapter;
    private LinearLayoutManager layoutManager;
    private PagerSnapHelper snapHelper;

    // נתוני הדגמה זמניים.
    // בהמשך הנתונים ייטענו מ-Firestore לאחר יצירת המסלול באמצעות AI.
    private final String[] days = {
            "יום א׳", "יום ב׳", "יום ג׳",
            "יום ד׳", "יום ה׳", "יום ו׳"
    };

    private final String[][] times = {
            {"09:00", "11:00", "14:00"},
            {"08:30", "12:00", "16:00"},
            {"09:00", "13:00", "18:00"},
            {"10:00", "12:30", "17:00"},
            {"09:00", "11:30", "15:00"},
            {"09:30", "13:00", "16:30"}
    };

    private final String[][] activities = {
            {"ארוחת בוקר", "סיור במרכז העיר", "זמן חופשי"},
            {"יציאה לאטרקציה", "ארוחת צהריים", "טיול באזור"},
            {"ביקור במוזיאון", "סיור בשווקים", "ארוחת ערב"},
            {"ארוחת בוקר", "יום טיול מחוץ לעיר", "חזרה למלון"},
            {"ביקור באתר מרכזי", "זמן חופשי", "בילוי בערב"},
            {"ארוחת בוקר", "קניות ומזכרות", "סיום הטיול"}
    };

    private final String[][] descriptions = {
            {
                    "מתחילים את היום בארוחת בוקר משותפת.",
                    "סיור והיכרות עם האזור המרכזי של היעד.",
                    "זמן למנוחה ולבחירת פעילות עצמאית."
            },
            {
                    "יוצאים לגלות מקום חדש.",
                    "עצירה לארוחה משותפת.",
                    "ממשיכים לטייל ולגלות את הסביבה."
            },
            {
                    "ביקור במוזיאון מקומי.",
                    "היכרות עם השווקים והחנויות באזור.",
                    "מסיימים את היום בארוחה משותפת."
            },
            {
                    "מתחילים את הבוקר יחד.",
                    "יום של טיול וגילוי מקומות חדשים.",
                    "חוזרים למלון למנוחה."
            },
            {
                    "ביקור באחד מאתרי החובה של היעד.",
                    "זמן חופשי לבחירת המשתתפים.",
                    "בילוי משותף בערב."
            },
            {
                    "ארוחת בוקר אחרונה בטיול.",
                    "זמן לקניות ולמזכרות.",
                    "מסיימים את החופשה."
            }
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_planner);

        ViewCompat.setOnApplyWindowInsetsListener(
                findViewById(R.id.main), (v, insets) -> {

                    Insets systemBars = insets.getInsets(
                            WindowInsetsCompat.Type.systemBars());

                    v.setPadding(
                            systemBars.left,
                            systemBars.top,
                            systemBars.right,
                            systemBars.bottom
                    );

                    return insets;
                });

        daysRecyclerView = findViewById(R.id.daysRecyclerView);
        txtSelectedDay = findViewById(R.id.txtSelectedDay);

        setupDaysRecyclerView();
    }

    private void setupDaysRecyclerView() {

        layoutManager = new LinearLayoutManager(
                this,
                LinearLayoutManager.HORIZONTAL,
                false
        );

        daysRecyclerView.setLayoutManager(layoutManager);

        // מאפשר לכל יום להיעצר בדיוק בתחילת עמוד.
        snapHelper = new PagerSnapHelper();
        snapHelper.attachToRecyclerView(daysRecyclerView);

        dayAdapter = new DayAdapter();
        daysRecyclerView.setAdapter(dayAdapter);

        // עדכון הכותרת בהתאם ליום שמוצג כרגע.
        daysRecyclerView.addOnScrollListener(
                new RecyclerView.OnScrollListener() {

                    @Override
                    public void onScrollStateChanged(
                            RecyclerView recyclerView, int newState) {

                        super.onScrollStateChanged(recyclerView, newState);

                        if (newState == RecyclerView.SCROLL_STATE_IDLE) {
                            updateSelectedDay();
                        }
                    }
                });

        updateSelectedDay();
    }

    private void updateSelectedDay() {

        if (snapHelper == null || layoutManager == null) {
            return;
        }

        View snappedView = snapHelper.findSnapView(layoutManager);

        if (snappedView == null) {
            return;
        }

        int position = layoutManager.getPosition(snappedView);

        if (position >= 0 && position < days.length) {
            txtSelectedDay.setText("סדר היום - " + days[position]);
        }
    }

    private int dp(float value) {
        return (int) (value * getResources().getDisplayMetrics().density + 0.5f);
    }

    // Adapter שמציג יום אחד בכל עמוד.
    private class DayAdapter extends RecyclerView.Adapter<DayAdapter.DayViewHolder> {

        @Override
        public DayViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {

            ScrollView scrollView = new ScrollView(PlannerActivity.this);

            scrollView.setLayoutParams(
                    new RecyclerView.LayoutParams(
                            ViewGroup.LayoutParams.MATCH_PARENT,
                            ViewGroup.LayoutParams.MATCH_PARENT
                    )
            );

            scrollView.setFillViewport(true);
            scrollView.setVerticalScrollBarEnabled(false);
            scrollView.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);

            LinearLayout content = new LinearLayout(PlannerActivity.this);
            content.setOrientation(LinearLayout.VERTICAL);
            content.setPadding(dp(20), dp(12), dp(20), dp(24));
            content.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);

            scrollView.addView(content);

            return new DayViewHolder(scrollView, content);
        }

        @Override
        public void onBindViewHolder(DayViewHolder holder, int position) {

            holder.content.removeAllViews();

            TextView dayTitle = new TextView(PlannerActivity.this);
            dayTitle.setText(days[position]);
            dayTitle.setTextSize(21);
            dayTitle.setTypeface(null, Typeface.BOLD);
            dayTitle.setTextColor(Color.rgb(35, 91, 145));
            dayTitle.setGravity(Gravity.RIGHT);
            dayTitle.setPadding(0, dp(8), 0, dp(18));

            holder.content.addView(dayTitle);

            for (int i = 0; i < activities[position].length; i++) {
                holder.content.addView(
                        createActivityCard(
                                times[position][i],
                                activities[position][i],
                                descriptions[position][i]
                        )
                );
            }
        }

        @Override
        public int getItemCount() {
            return days.length;
        }

        class DayViewHolder extends RecyclerView.ViewHolder {

            LinearLayout content;

            DayViewHolder(View itemView, LinearLayout content) {
                super(itemView);
                this.content = content;
            }
        }
    }

    private View createActivityCard(
            String timeText,
            String activityText,
            String descriptionText) {

        LinearLayout card = new LinearLayout(this);
        card.setOrientation(LinearLayout.HORIZONTAL);
        card.setGravity(Gravity.CENTER_VERTICAL);
        card.setPadding(dp(15), dp(18), dp(15), dp(18));
        card.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);

        GradientDrawable background = new GradientDrawable();
        background.setColor(Color.WHITE);
        background.setCornerRadius(dp(20));
        background.setStroke(dp(1), Color.rgb(225, 233, 242));

        card.setBackground(background);

        LinearLayout.LayoutParams cardParams =
                new LinearLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT,
                        ViewGroup.LayoutParams.WRAP_CONTENT
                );

        cardParams.setMargins(0, 0, 0, dp(14));
        card.setLayoutParams(cardParams);

        TextView time = new TextView(this);
        time.setText(timeText);
        time.setTextSize(16);
        time.setTypeface(null, Typeface.BOLD);
        time.setTextColor(Color.rgb(35, 105, 165));
        time.setGravity(Gravity.CENTER);

        LinearLayout.LayoutParams timeParams =
                new LinearLayout.LayoutParams(
                        dp(75),
                        ViewGroup.LayoutParams.WRAP_CONTENT
                );

        card.addView(time, timeParams);

        LinearLayout details = new LinearLayout(this);
        details.setOrientation(LinearLayout.VERTICAL);
        details.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);

        TextView activityName = new TextView(this);
        activityName.setText(activityText);
        activityName.setTextSize(17);
        activityName.setTypeface(null, Typeface.BOLD);
        activityName.setTextColor(Color.rgb(30, 58, 85));

        TextView description = new TextView(this);
        description.setText(descriptionText);
        description.setTextSize(14);
        description.setTextColor(Color.rgb(110, 128, 148));
        description.setPadding(0, dp(6), 0, 0);

        details.addView(activityName);
        details.addView(description);

        LinearLayout.LayoutParams detailsParams =
                new LinearLayout.LayoutParams(
                        0,
                        ViewGroup.LayoutParams.WRAP_CONTENT,
                        1
                );

        card.addView(details, detailsParams);

        return card;
    }
}