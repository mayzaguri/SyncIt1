
package com.example.syncit1;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ProgressBar;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class TripAdapter extends RecyclerView.Adapter<TripAdapter.TripViewHolder> {

    public interface OnTripClickListener {

        void onTripDetailsClick(Map<String, Object> trip);

        void onOpenPlannerClick(Map<String, Object> trip);
    }

    private final OnTripClickListener listener;

    private final List<Map<String, Object>> trips =
            new ArrayList<>();

    private final boolean readyColumn;

    public TripAdapter(
            OnTripClickListener listener,
            boolean readyColumn) {

        this.listener = listener;
        this.readyColumn = readyColumn;
    }

    // עדכון רשימת הטיולים
    public void setTrips(List<Map<String, Object>> newTrips) {

        trips.clear();
        trips.addAll(newTrips);

        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public TripViewHolder onCreateViewHolder(
            @NonNull ViewGroup parent,
            int viewType) {

        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_trip, parent, false);

        return new TripViewHolder(view);
    }

    @Override
    public void onBindViewHolder(
            @NonNull TripViewHolder holder,
            int position) {

        Map<String, Object> trip = trips.get(position);

        // פרטי הטיול
        String groupName = getValue(trip, "groupName");
        String destination = getValue(trip, "destination");
        String startDate = getValue(trip, "startDate");
        String endDate = getValue(trip, "endDate");

        holder.tvGroupName.setText(
                groupName.isEmpty()
                        ? "הטיול שלי ✈️"
                        : groupName
        );

        holder.tvDestination.setText(
                destination.isEmpty()
                        ? "יעד לא צוין"
                        : "📍 " + destination
        );

        String dates = "";

        if (!startDate.isEmpty()) {
            dates = startDate;
        }

        if (!endDate.isEmpty()) {
            dates += dates.isEmpty()
                    ? endDate
                    : " - " + endDate;
        }

        holder.tvDates.setText(
                dates.isEmpty()
                        ? "התאריכים טרם נקבעו"
                        : "📅 " + dates
        );

        // מספר המשתתפים
        Object membersObject = trip.get("memberIds");

        int membersCount = membersObject instanceof List<?>
                ? ((List<?>) membersObject).size()
                : 0;

        Object maxMembersObject = trip.get("maxMembers");

        int maxMembers = 30;

        if (maxMembersObject instanceof Number) {
            maxMembers = ((Number) maxMembersObject).intValue();
        }

        holder.tvParticipants.setText(
                membersCount + " מתוך " + maxMembers + " משתתפים"
        );

        int participantsProgress = maxMembers > 0
                ? (int) (membersCount * 100.0 / maxMembers)
                : 0;

        holder.progressParticipants.setProgress(
                participantsProgress
        );

        // סטטוס
        holder.tvStatus.setText(
                readyColumn ? "מוכן ✓" : "בהמתנה"
        );

        if (readyColumn) {
            holder.tvStatus.setTextColor(0xFF267A52);
            holder.tvStatus.setBackgroundColor(0xFFDDF3E6);
        } else {
            holder.tvStatus.setTextColor(0xFFA66B12);
            holder.tvStatus.setBackgroundColor(0xFFFFF1D6);
        }

        // התקדמות השאלונים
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

        int questionnaireProgress = total > 0
                ? (int) (completed * 100.0 / total)
                : 0;

        if (total > 0) {

            holder.tvQuestionnaires.setText(
                    "שאלונים: " + completed
                            + " מתוך " + total
                            + " (" + questionnaireProgress + "%)"
            );

        } else {

            holder.tvQuestionnaires.setText(
                    "אין משתתפים בקבוצה"
            );
        }

        // הפלנר עדיין לא מחובר למסך צפייה.
        holder.btnOpenPlanner.setVisibility(View.GONE);

        // פרטי הטיול
        holder.btnTripDetails.setOnClickListener(
                v -> listener.onTripDetailsClick(trip)
        );

        holder.btnOpenPlanner.setOnClickListener(
                v -> listener.onOpenPlannerClick(trip)
        );
    }

    private String getValue(
            Map<String, Object> trip,
            String key) {

        Object value = trip.get(key);

        return value == null
                ? ""
                : value.toString().trim();
    }

    @Override
    public int getItemCount() {
        return trips.size();
    }

    static class TripViewHolder extends RecyclerView.ViewHolder {

        TextView tvStatus;
        TextView tvGroupName;
        TextView tvDestination;
        TextView tvDates;
        TextView tvParticipants;
        TextView tvQuestionnaires;

        ProgressBar progressParticipants;

        Button btnTripDetails;
        Button btnOpenPlanner;

        TripViewHolder(@NonNull View itemView) {
            super(itemView);

            tvStatus = itemView.findViewById(R.id.tvStatus);
            tvGroupName = itemView.findViewById(R.id.tvGroupName);
            tvDestination = itemView.findViewById(R.id.tvDestination);
            tvDates = itemView.findViewById(R.id.tvDates);
            tvParticipants = itemView.findViewById(R.id.tvParticipants);
            tvQuestionnaires = itemView.findViewById(R.id.tvQuestionnaires);

            progressParticipants =
                    itemView.findViewById(R.id.progressParticipants);

            btnTripDetails =
                    itemView.findViewById(R.id.btnTripDetails);

            btnOpenPlanner =
                    itemView.findViewById(R.id.btnOpenPlanner);
        }
    }
}
