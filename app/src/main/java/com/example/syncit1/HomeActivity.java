package com.example.syncit1;

import android.app.AlertDialog;
import android.app.DatePickerDialog;
import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.drawerlayout.widget.DrawerLayout;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.DocumentReference;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.SetOptions;
import com.google.firebase.firestore.WriteBatch;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Random;

public class HomeActivity extends AppCompatActivity {

    private FirebaseFirestore db;
    private FirebaseAuth auth;
    private DrawerLayout drawerLayout;
    private TextView tvWelcomeUser;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_home);

        db = FirebaseFirestore.getInstance();
        auth = FirebaseAuth.getInstance();

        // חיבור רכיבי המסך
        drawerLayout = findViewById(R.id.drawerLayout);
        tvWelcomeUser = findViewById(R.id.tvWelcomeUser);

        // התאמת המסך לשורת המערכת
        ViewCompat.setOnApplyWindowInsetsListener(
                findViewById(R.id.main), (v, insets) -> {

                    Insets systemBars = insets.getInsets(
                            WindowInsetsCompat.Type.systemBars()
                    );

                    v.setPadding(
                            systemBars.left,
                            systemBars.top,
                            systemBars.right,
                            systemBars.bottom
                    );

                    return insets;
                });

        // הצגת שם המשתמש
        loadUserName();

        // חזרה למסך ההתחברות
        TextView btnBack = findViewById(R.id.btnBack);

        btnBack.setOnClickListener(v -> {

            Intent intent = new Intent(
                    HomeActivity.this,
                    MainActivity.class
            );

            startActivity(intent);
            finish();
        });

        // יצירת טיול
        findViewById(R.id.btnCreateTrip).setOnClickListener(v ->
                showCreateTripDialog()
        );

        // הצטרפות לטיול
        findViewById(R.id.btnJoinTrip).setOnClickListener(v -> {

            Intent intent = new Intent(
                    HomeActivity.this,
                    JoinTripActivity.class
            );

            startActivity(intent);
        });

        // פתיחת התפריט הצדדי
        TextView btnMenu = findViewById(R.id.btnMenu);

        btnMenu.setOnClickListener(v ->
                drawerLayout.openDrawer(
                        findViewById(R.id.navigationDrawer)
                )
        );

        // מעבר לטיולים שלי
        findViewById(R.id.btnMyTrips).setOnClickListener(v -> {

            drawerLayout.closeDrawer(
                    findViewById(R.id.navigationDrawer)
            );

            Intent intent = new Intent(
                    HomeActivity.this,
                    MyTripsActivity.class
            );

            startActivity(intent);
        });

        // אלבום תמונות
        findViewById(R.id.btn_album).setOnClickListener(v -> {

            drawerLayout.closeDrawer(
                    findViewById(R.id.navigationDrawer)
            );

            Toast.makeText(
                    this,
                    "אלבום התמונות יתווסף בהמשך 📸",
                    Toast.LENGTH_SHORT
            ).show();
        });

        // התנתקות מהחשבון
        findViewById(R.id.btnLogout).setOnClickListener(v -> {

            new AlertDialog.Builder(this)
                    .setTitle("התנתקות")
                    .setMessage("האם את בטוחה שברצונך להתנתק?")
                    .setNegativeButton("ביטול", (dialog, which) ->
                            dialog.dismiss()
                    )
                    .setPositiveButton("התנתקות", (dialog, which) -> {

                        auth.signOut();

                        Intent intent = new Intent(
                                HomeActivity.this,
                                MainActivity.class
                        );

                        intent.setFlags(
                                Intent.FLAG_ACTIVITY_NEW_TASK |
                                        Intent.FLAG_ACTIVITY_CLEAR_TASK
                        );

                        startActivity(intent);
                        finish();
                    })
                    .show();
        });
    }

    // שליפת שם המשתמש מ-Firestore
    private void loadUserName() {

        FirebaseUser currentUser = auth.getCurrentUser();

        if (currentUser == null) {
            tvWelcomeUser.setText("שלום!");
            return;
        }

        String userId = currentUser.getUid();

        db.collection("Users")
                .document(userId)
                .get()
                .addOnSuccessListener(userDocument -> {

                    if (userDocument.exists()) {

                        String name = userDocument.getString("name");

                        if (name != null && !name.trim().isEmpty()) {

                            tvWelcomeUser.setText(
                                    "שלום, " + name.trim() + "! 👋"
                            );

                        } else {
                            tvWelcomeUser.setText("שלום!");
                        }

                    } else {
                        tvWelcomeUser.setText("שלום!");
                    }
                })
                .addOnFailureListener(e ->
                        tvWelcomeUser.setText("שלום!")
                );
    }

    // הצגת חלון יצירת טיול
    private void showCreateTripDialog() {

        android.view.View dialogView = getLayoutInflater().inflate(
                R.layout.dialog_create_trip, null
        );

        EditText etGroupName =
                dialogView.findViewById(R.id.etGroupName);

        EditText etDestination =
                dialogView.findViewById(R.id.etTripDestination);

        EditText etMaxMembers =
                dialogView.findViewById(R.id.etMaxMembers);

        Button btnStartDate =
                dialogView.findViewById(R.id.btnStartDate);

        Button btnEndDate =
                dialogView.findViewById(R.id.btnEndDate);

        Button btnCreateGroup =
                dialogView.findViewById(R.id.btnCreateGroup);

        TextView btnCancel =
                dialogView.findViewById(R.id.btnCancelCreateTrip);

        final String[] startDate = {""};
        final String[] endDate = {""};

        AlertDialog dialog = new AlertDialog.Builder(this)
                .setView(dialogView)
                .create();

        // בחירת תאריך התחלה
        btnStartDate.setOnClickListener(v -> {

            Calendar calendar = Calendar.getInstance();

            new DatePickerDialog(
                    this,
                    (picker, year, month, day) -> {

                        startDate[0] = String.format(
                                Locale.US,
                                "%04d-%02d-%02d",
                                year, month + 1, day
                        );

                        btnStartDate.setText(startDate[0]);
                    },
                    calendar.get(Calendar.YEAR),
                    calendar.get(Calendar.MONTH),
                    calendar.get(Calendar.DAY_OF_MONTH)
            ).show();
        });

        // בחירת תאריך סיום
        btnEndDate.setOnClickListener(v -> {

            Calendar calendar = Calendar.getInstance();

            new DatePickerDialog(
                    this,
                    (picker, year, month, day) -> {

                        endDate[0] = String.format(
                                Locale.US,
                                "%04d-%02d-%02d",
                                year, month + 1, day
                        );

                        btnEndDate.setText(endDate[0]);
                    },
                    calendar.get(Calendar.YEAR),
                    calendar.get(Calendar.MONTH),
                    calendar.get(Calendar.DAY_OF_MONTH)
            ).show();
        });

        // ביטול
        btnCancel.setOnClickListener(v -> dialog.dismiss());

        // יצירת קבוצה
        btnCreateGroup.setOnClickListener(v -> {

            String groupName =
                    etGroupName.getText().toString().trim();

            String destination =
                    etDestination.getText().toString().trim();

            String maxMembersText =
                    etMaxMembers.getText().toString().trim();

            if (groupName.isEmpty()
                    || destination.isEmpty()
                    || startDate[0].isEmpty()
                    || endDate[0].isEmpty()
                    || maxMembersText.isEmpty()) {

                Toast.makeText(
                        this,
                        "צריך למלא את כל הפרטים ולבחור תאריכים",
                        Toast.LENGTH_SHORT
                ).show();

                return;
            }

            // בדיקת מספר המשתתפים
            int maxMembers;

            try {
                maxMembers = Integer.parseInt(maxMembersText);

            } catch (NumberFormatException e) {

                Toast.makeText(
                        this,
                        "מספר המשתתפים אינו תקין",
                        Toast.LENGTH_SHORT
                ).show();

                return;
            }

            if (maxMembers < 2 || maxMembers > 30) {

                Toast.makeText(
                        this,
                        "מספר המשתתפים חייב להיות בין 2 ל-30",
                        Toast.LENGTH_SHORT
                ).show();

                return;
            }

            if (endDate[0].compareTo(startDate[0]) < 0) {

                Toast.makeText(
                        this,
                        "תאריך הסיום לא יכול להיות לפני תאריך ההתחלה",
                        Toast.LENGTH_SHORT
                ).show();

                return;
            }

            FirebaseUser currentUser = auth.getCurrentUser();

            if (currentUser == null) {

                Toast.makeText(
                        this,
                        "צריך להתחבר לחשבון לפני יצירת טיול",
                        Toast.LENGTH_SHORT
                ).show();

                return;
            }

            String userId = currentUser.getUid();

            // מציאת המשתמש הקיים
            db.collection("Users")
                    .document(userId)
                    .get()
                    .addOnSuccessListener(userDocument -> {

                        if (!userDocument.exists()) {

                            Toast.makeText(
                                    HomeActivity.this,
                                    "לא נמצא מסמך משתמש ב-Users",
                                    Toast.LENGTH_LONG
                            ).show();

                            return;
                        }

                        String name = userDocument.getString("name");

                        if (name == null || name.trim().isEmpty()) {

                            Toast.makeText(
                                    HomeActivity.this,
                                    "לא נמצא שם במסמך המשתמש",
                                    Toast.LENGTH_LONG
                            ).show();

                            return;
                        }

                        createGroup(
                                userId,
                                name.trim(),
                                groupName,
                                destination,
                                startDate[0],
                                endDate[0],
                                maxMembers,
                                dialog,
                                0
                        );
                    })
                    .addOnFailureListener(e ->
                            Toast.makeText(
                                    HomeActivity.this,
                                    "לא הצלחנו לקרוא את פרטי המשתמש",
                                    Toast.LENGTH_LONG
                            ).show()
                    );
        });

        dialog.show();
    }

    // יצירת קבוצה ושמירתה ב-Firestore
    private void createGroup(
            String userId,
            String name,
            String groupName,
            String destination,
            String startDate,
            String endDate,
            int maxMembers,
            AlertDialog dialog,
            int attempt
    ) {

        if (attempt >= 10) {

            Toast.makeText(
                    this,
                    "לא הצלחנו ליצור קוד הצטרפות. נסי שוב",
                    Toast.LENGTH_LONG
            ).show();

            return;
        }

        // קוד הצטרפות בן 6 ספרות
        String groupId = String.valueOf(
                new Random().nextInt(900000) + 100000
        );

        DocumentReference groupRef =
                db.collection("Groups").document(groupId);

        groupRef.get().addOnSuccessListener(groupDocument -> {

            // אם הקוד תפוס, מנסים קוד אחר
            if (groupDocument.exists()) {

                createGroup(
                        userId,
                        name,
                        groupName,
                        destination,
                        startDate,
                        endDate,
                        maxMembers,
                        dialog,
                        attempt + 1
                );

                return;
            }

            // פרטי הטיול החדש
            Map<String, Object> groupData = new HashMap<>();

            groupData.put("groupName", groupName);
            groupData.put("destination", destination);
            groupData.put("startDate", startDate);
            groupData.put("endDate", endDate);
            groupData.put("answers", new HashMap<String, Object>());

            groupData.put("maxMembers", maxMembers);
            groupData.put("isClosed", false);

            // הפלנר עדיין לא נוצר
            groupData.put("plannerCreated", false);

            // הוספת יוצר הטיול לרשימת החברים
            groupData.put(
                    "memberIds",
                    java.util.Collections.singletonList(userId)
            );

            DocumentReference userRef =
                    db.collection("Users").document(userId);

            // קריאת הקבוצות הקיימות של המשתמש
            userRef.get().addOnSuccessListener(userDocument -> {

                List<String> groupIds = new ArrayList<>();

                Object existingGroupIds = userDocument.get("groupIds");

                if (existingGroupIds instanceof List<?>) {

                    for (Object id : (List<?>) existingGroupIds) {

                        if (id != null && !groupIds.contains(id.toString())) {
                            groupIds.add(id.toString());
                        }
                    }
                }

                // שמירה על הקבוצה הישנה אם קיימת
                String oldGroupId = userDocument.getString("groupId");

                if (oldGroupId != null
                        && !oldGroupId.trim().isEmpty()
                        && !groupIds.contains(oldGroupId)) {

                    groupIds.add(oldGroupId);
                }

                // הוספת הקבוצה החדשה
                if (!groupIds.contains(groupId)) {
                    groupIds.add(groupId);
                }

                Map<String, Object> userData = new HashMap<>();

                userData.put("name", name);
                userData.put("groupIds", groupIds);

                // שמירת הטיול ועדכון המשתמש באותה פעולה
                WriteBatch batch = db.batch();

                batch.set(groupRef, groupData);
                batch.set(userRef, userData, SetOptions.merge());

                batch.commit()
                        .addOnSuccessListener(unused -> {

                            Toast.makeText(
                                    HomeActivity.this,
                                    "הטיול נוצר בהצלחה!",
                                    Toast.LENGTH_LONG
                            ).show();

                            dialog.dismiss();

                            // מעבר לשאלון ההעדפות
                            Intent intent = new Intent(
                                    HomeActivity.this,
                                    ActivityPreferences.class
                            );

                            intent.putExtra("groupId", groupId);

                            startActivity(intent);
                        })
                        .addOnFailureListener(e ->

                                Toast.makeText(
                                        HomeActivity.this,
                                        "שמירת הטיול נכשלה. בדקי את Firebase",
                                        Toast.LENGTH_LONG
                                ).show()
                        );

            }).addOnFailureListener(e ->

                    Toast.makeText(
                            HomeActivity.this,
                            "לא הצלחנו לקרוא את הקבוצות הקיימות",
                            Toast.LENGTH_LONG
                    ).show()
            );

        }).addOnFailureListener(e ->

                Toast.makeText(
                        HomeActivity.this,
                        "לא הצלחנו לבדוק את קוד ההצטרפות",
                        Toast.LENGTH_LONG
                ).show()
        );
    }
}
