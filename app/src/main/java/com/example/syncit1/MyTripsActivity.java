package com.example.syncit1;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.drawerlayout.widget.DrawerLayout;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.android.gms.tasks.Task;
import com.google.android.gms.tasks.Tasks;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

public class MyTripsActivity extends AppCompatActivity
        implements TripAdapter.OnTripClickListener {

    private RecyclerView rvPendingTrips;
    private RecyclerView rvReadyTrips;

    private TextView tvPendingEmpty;
    private TextView tvReadyEmpty;
    private TextView tvWelcome;

    private TextView tvMenu;

    private DrawerLayout drawerLayout;
    private View navigationDrawer;

    private TripAdapter pendingAdapter;
    private TripAdapter readyAdapter;

    private FirebaseFirestore db;
    private FirebaseAuth auth;

    private final List<Map<String, Object>> trips =
            new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_my_trips);

        // התאמת התוכן לשורת המערכת
        ViewCompat.setOnApplyWindowInsetsListener(
                findViewById(R.id.mainContent), (v, insets) -> {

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

        db = FirebaseFirestore.getInstance();
        auth = FirebaseAuth.getInstance();

        // חיבור רכיבי התפריט
        drawerLayout = findViewById(R.id.main);
        navigationDrawer = findViewById(R.id.navigationDrawer);

        tvMenu = findViewById(R.id.tvMenu);
        tvWelcome = findViewById(R.id.tvWelcome);

        // פתיחת התפריט הצדדי
        tvMenu.setOnClickListener(v ->
                drawerLayout.openDrawer(navigationDrawer)
        );

        setupDrawerMenu();
        loadUserName();

        // חיבור שתי הרשימות
        rvPendingTrips = findViewById(R.id.rvPendingTrips);
        rvReadyTrips = findViewById(R.id.rvReadyTrips);

        tvPendingEmpty = findViewById(R.id.tvPendingEmpty);
        tvReadyEmpty = findViewById(R.id.tvReadyEmpty);

        rvPendingTrips.setLayoutManager(
                new LinearLayoutManager(this)
        );

        rvReadyTrips.setLayoutManager(
                new LinearLayoutManager(this)
        );

        rvPendingTrips.setHasFixedSize(false);
        rvReadyTrips.setHasFixedSize(false);

        pendingAdapter = new TripAdapter(this, false);
        readyAdapter = new TripAdapter(this, true);

        rvPendingTrips.setAdapter(pendingAdapter);
        rvReadyTrips.setAdapter(readyAdapter);

        loadMyTrips();
    }

    // הגדרת פעולות התפריט הצדדי
    private void setupDrawerMenu() {

        findViewById(R.id.btn_album).setOnClickListener(v -> {

            drawerLayout.closeDrawer(navigationDrawer);

            Toast.makeText(
                    this,
                    "אלבום התמונות יתווסף בהמשך 📸",
                    Toast.LENGTH_SHORT
            ).show();
        });

        findViewById(R.id.btnCreateJoinTrip).setOnClickListener(v -> {

            drawerLayout.closeDrawer(navigationDrawer);

            Intent intent = new Intent(
                    MyTripsActivity.this,
                    HomeActivity.class
            );

            intent.addFlags(
                    Intent.FLAG_ACTIVITY_CLEAR_TOP |
                            Intent.FLAG_ACTIVITY_SINGLE_TOP
            );

            startActivity(intent);
            finish();
        });

        // פתיחת הפלנר לצורך בדיקת המסך בלבד
        findViewById(R.id.btnTestPlanner).setOnClickListener(v -> {

            drawerLayout.closeDrawer(navigationDrawer);

            Intent intent = new Intent(
                    MyTripsActivity.this,
                    PlannerActivity.class
            );

            startActivity(intent);
        });

        findViewById(R.id.btnLogout).setOnClickListener(v -> {

            drawerLayout.closeDrawer(navigationDrawer);

            new AlertDialog.Builder(this)
                    .setTitle("התנתקות")
                    .setMessage("האם את בטוחה שברצונך להתנתק?")
                    .setNegativeButton("ביטול", (dialog, which) ->
                            dialog.dismiss()
                    )
                    .setPositiveButton("התנתקות", (dialog, which) -> {

                        auth.signOut();

                        Intent intent = new Intent(
                                MyTripsActivity.this,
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

    // טעינת שם המשתמש מ-Firestore
    private void loadUserName() {

        FirebaseUser currentUser = auth.getCurrentUser();

        if (currentUser == null) {
            tvWelcome.setText("שלום! 👋");
            return;
        }

        String userId = currentUser.getUid();

        db.collection("Users")
                .document(userId)
                .get()
                .addOnSuccessListener(userSnapshot -> {

                    if (userSnapshot.exists()) {

                        String name = userSnapshot.getString("name");

                        if (name != null && !name.trim().isEmpty()) {
                            tvWelcome.setText(
                                    "שלום, " + name.trim() + "! 👋"
                            );
                        } else {
                            tvWelcome.setText("שלום! 👋");
                        }

                    } else {
                        tvWelcome.setText("שלום! 👋");
                    }
                })
                .addOnFailureListener(e ->
                        tvWelcome.setText("שלום! 👋")
                );
    }

    // טעינת כל הקבוצות של המשתמש
    private void loadMyTrips() {

        if (FirebaseAuth.getInstance().getCurrentUser() == null) {

            Toast.makeText(
                    this,
                    "צריך להתחבר כדי לצפות בטיולים",
                    Toast.LENGTH_LONG
            ).show();

            return;
        }

        String userId = FirebaseAuth.getInstance()
                .getCurrentUser()
                .getUid();

        db.collection("Users")
                .document(userId)
                .get()
                .addOnSuccessListener(userSnapshot -> {

                    if (!userSnapshot.exists()) {
                        refreshTripLists();
                        return;
                    }

                    Object groupIdsObject = userSnapshot.get("groupIds");

                    if (!(groupIdsObject instanceof List<?>)) {
                        refreshTripLists();
                        return;
                    }

                    List<?> groupIdsList = (List<?>) groupIdsObject;

                    Set<String> groupIds = new LinkedHashSet<>();

                    for (Object id : groupIdsList) {

                        if (id instanceof String
                                && !((String) id).trim().isEmpty()) {
                            groupIds.add((String) id);
                        }
                    }

                    if (groupIds.isEmpty()) {
                        refreshTripLists();
                        return;
                    }

                    loadGroups(new ArrayList<>(groupIds));

                })
                .addOnFailureListener(e ->
                        Toast.makeText(
                                this,
                                "לא ניתן לטעון את הטיולים",
                                Toast.LENGTH_LONG
                        ).show()
                );
    }

    // טעינת מסמכי הקבוצות
    private void loadGroups(List<String> groupIds) {

        List<Task<DocumentSnapshot>> groupTasks = new ArrayList<>();

        for (String groupId : groupIds) {

            groupTasks.add(
                    db.collection("Groups")
                            .document(groupId)
                            .get()
            );
        }

        Tasks.whenAllSuccess(groupTasks)
                .addOnSuccessListener(results -> {

                    trips.clear();
                    refreshTripLists();

                    for (int i = 0; i < results.size(); i++) {

                        DocumentSnapshot groupSnapshot =
                                (DocumentSnapshot) results.get(i);

                        if (!groupSnapshot.exists()
                                || groupSnapshot.getData() == null) {
                            continue;
                        }

                        String groupId = groupIds.get(i);

                        Map<String, Object> trip =
                                new HashMap<>(groupSnapshot.getData());

                        trip.put("groupId", groupId);

                        Object membersObject = trip.get("memberIds");

                        List<?> memberIds =
                                membersObject instanceof List<?>
                                        ? (List<?>) membersObject
                                        : new ArrayList<>();

                        Object preferencesObject =
                                trip.get("preferenceIds");

                        List<?> preferenceIds =
                                preferencesObject instanceof List<?>
                                        ? (List<?>) preferencesObject
                                        : new ArrayList<>();

                        loadQuestionnaireProgress(
                                trip,
                                groupId,
                                memberIds,
                                preferenceIds
                        );
                    }
                })
                .addOnFailureListener(e ->
                        Toast.makeText(
                                this,
                                "אירעה שגיאה בטעינת הקבוצות",
                                Toast.LENGTH_LONG
                        ).show()
                );
    }

    // חישוב התקדמות השאלונים
    private void loadQuestionnaireProgress(
            Map<String, Object> trip,
            String groupId,
            List<?> memberIds,
            List<?> preferenceIds) {

        // מספר השאלונים הכולל נקבע לפי מספר המשתתפים שהוגדר לטיול
        Object maxMembersObject = trip.get("maxMembers");

        int totalQuestionnaires =
                maxMembersObject instanceof Number
                        ? ((Number) maxMembersObject).intValue()
                        : memberIds.size();

        List<Task<DocumentSnapshot>> preferenceTasks =
                new ArrayList<>();

        for (Object preferenceIdObject : preferenceIds) {

            if (preferenceIdObject instanceof String) {

                String preferenceId = (String) preferenceIdObject;

                preferenceTasks.add(
                        db.collection("Preferences")
                                .document(preferenceId)
                                .get()
                );
            }
        }

        if (preferenceTasks.isEmpty()) {

            updateQuestionnaireData(
                    trip,
                    0,
                    totalQuestionnaires
            );

            return;
        }

        Tasks.whenAllSuccess(preferenceTasks)
                .addOnSuccessListener(results -> {

                    Set<String> completedUserIds = new HashSet<>();

                    for (Object result : results) {

                        DocumentSnapshot preferenceSnapshot =
                                (DocumentSnapshot) result;

                        if (!preferenceSnapshot.exists()) {
                            continue;
                        }

                        Boolean completed =
                                preferenceSnapshot.getBoolean("completed");

                        String preferenceGroupId =
                                preferenceSnapshot.getString("groupId");

                        String preferenceUserId =
                                preferenceSnapshot.getString("userId");

                        if (Boolean.TRUE.equals(completed)
                                && groupId.equals(preferenceGroupId)
                                && preferenceUserId != null
                                && memberIds.contains(preferenceUserId)) {

                            completedUserIds.add(preferenceUserId);
                        }
                    }

                    updateQuestionnaireData(
                            trip,
                            completedUserIds.size(),
                            totalQuestionnaires
                    );
                })
                .addOnFailureListener(e -> {

                    updateQuestionnaireData(
                            trip,
                            0,
                            totalQuestionnaires
                    );
                });
    }

    // שמירת נתוני ההתקדמות וחלוקת הטיולים
    private void updateQuestionnaireData(
            Map<String, Object> trip,
            int completed,
            int total) {

        trip.put("questionnairesCompleted", completed);
        trip.put("questionnairesTotal", total);

        int progress = total > 0
                ? (int) (completed * 100.0 / total)
                : 0;

        trip.put("questionnairesProgress", progress);

        Object plannerObject = trip.get("plannerCreated");

        boolean plannerCreated =
                plannerObject instanceof Boolean
                        && (Boolean) plannerObject;

        trip.put("plannerCreated", plannerCreated);

        trips.add(trip);

        refreshTripLists();
    }

    // חלוקה לשני טורים
    private void refreshTripLists() {

        List<Map<String, Object>> pendingTrips = new ArrayList<>();
        List<Map<String, Object>> readyTrips = new ArrayList<>();

        for (Map<String, Object> trip : trips) {

            Object completedObject =
                    trip.get("questionnairesCompleted");

            Object totalObject =
                    trip.get("questionnairesTotal");

            int completed = completedObject instanceof Number
                    ? ((Number) completedObject).intValue()
                    : 0;

            int total = totalObject instanceof Number
                    ? ((Number) totalObject).intValue()
                    : 0;

            Object plannerObject = trip.get("plannerCreated");

            boolean plannerCreated =
                    plannerObject instanceof Boolean
                            && (Boolean) plannerObject;

            boolean isReady =
                    total > 0
                            && completed == total
                            && plannerCreated;

            if (isReady) {
                readyTrips.add(trip);
            } else {
                pendingTrips.add(trip);
            }
        }

        pendingAdapter.setTrips(pendingTrips);
        readyAdapter.setTrips(readyTrips);

        tvPendingEmpty.setVisibility(
                pendingTrips.isEmpty()
                        ? View.VISIBLE
                        : View.GONE
        );

        tvReadyEmpty.setVisibility(
                readyTrips.isEmpty()
                        ? View.VISIBLE
                        : View.GONE
        );
    }

    // הצגת פרטי הטיול
    @Override
    public void onTripDetailsClick(Map<String, Object> trip) {

        String groupName = getValue(trip, "groupName");
        String destination = getValue(trip, "destination");
        String startDate = getValue(trip, "startDate");
        String endDate = getValue(trip, "endDate");

        Object membersObject = trip.get("memberIds");

        int membersCount = membersObject instanceof List<?>
                ? ((List<?>) membersObject).size()
                : 0;

        String details =
                "יעד: " + destination
                        + "\nתאריך התחלה: " + startDate
                        + "\nתאריך סיום: " + endDate
                        + "\nמשתתפים: " + membersCount;

        new AlertDialog.Builder(this)
                .setTitle(
                        groupName.isEmpty()
                                ? "פרטי הטיול"
                                : groupName
                )
                .setMessage(details)
                .setPositiveButton("סגור", null)
                .show();
    }

    // פתיחת הפלנר - נחבר למסך הפלנר בהמשך
    @Override
    public void onOpenPlannerClick(Map<String, Object> trip) {
        // יתווסף כאשר מסך הפלנר יהיה מוכן
    }

    private String getValue(
            Map<String, Object> trip,
            String key) {

        Object value = trip.get(key);

        return value == null
                ? ""
                : value.toString().trim();
    }
}
