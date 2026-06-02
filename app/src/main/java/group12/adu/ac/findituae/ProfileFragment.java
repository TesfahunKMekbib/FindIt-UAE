package group12.adu.ac.findituae;

import android.database.Cursor;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.Menu;
import android.view.MenuInflater;
import android.view.MenuItem;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;

public class ProfileFragment extends Fragment {

    private RecyclerView profileHistoryRecyclerView;
    private ReportAdapter adapter;
    private ArrayList<ReportModel> userReports;
    private DatabaseHelper dbHelper;
    private TextView tvProfileName, tvProfileEmail, tvEmptyMessage;
    private SessionManager sessionManager;

    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setHasOptionsMenu(true);
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_profile, container, false);

        dbHelper = new DatabaseHelper(getContext());
        sessionManager = new SessionManager(getContext());
        
        profileHistoryRecyclerView = view.findViewById(R.id.savedHistroyView);
        tvProfileName = view.findViewById(R.id.profileName);
        tvProfileEmail = view.findViewById(R.id.userEmail);
        tvEmptyMessage = view.findViewById(R.id.tvEmptyMessage);

        // Get user info from session
        String currentUserName = sessionManager.getUserName();
        String currentUserEmail = sessionManager.getUserEmail(); 
        
        tvProfileEmail.setText(currentUserEmail);
        tvProfileName.setText(currentUserName);

        userReports = new ArrayList<>();
        adapter = new ReportAdapter(getContext(), userReports);
        profileHistoryRecyclerView.setLayoutManager(new LinearLayoutManager(getContext()));
        profileHistoryRecyclerView.setAdapter(adapter);

        loadUserReports(currentUserEmail);

        return view;
    }

    @Override
    public void onResume() {
        super.onResume();
        String currentUserEmail = sessionManager.getUserEmail();
        loadUserReports(currentUserEmail);
    }

    @Override
    public void onCreateOptionsMenu(@NonNull Menu menu, @NonNull MenuInflater inflater) {
        inflater.inflate(R.menu.profile_menu, menu);
        super.onCreateOptionsMenu(menu, inflater);
    }

    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        if (item.getItemId() == R.id.action_logout) {
            sessionManager.logoutUser();
            android.content.Intent intent = new android.content.Intent(getActivity(), LoginActivity.class);
            intent.setFlags(android.content.Intent.FLAG_ACTIVITY_NEW_TASK | android.content.Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(intent);
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    private void loadUserReports(String email) {

        userReports.clear();
        Cursor cursor = dbHelper.getUserReports(email); 
        if (cursor != null && cursor.moveToFirst()) {
            int idIndex = cursor.getColumnIndexOrThrow("id");
            int titleIndex = cursor.getColumnIndexOrThrow("title");
            int categoryIndex = cursor.getColumnIndexOrThrow("category");
            int locationIndex = cursor.getColumnIndexOrThrow("location");
            int dateIndex = cursor.getColumnIndexOrThrow("date");
            int descIndex = cursor.getColumnIndexOrThrow("description");
            int typeIndex = cursor.getColumnIndexOrThrow("type");
            int emailIndex = cursor.getColumnIndexOrThrow("user_email");
            int nameIndex = cursor.getColumnIndexOrThrow("user_name");
            int imageIndex = cursor.getColumnIndexOrThrow("image_path");
            int latIndex = cursor.getColumnIndexOrThrow("latitude");
            int lonIndex = cursor.getColumnIndexOrThrow("longitude");

            do {
                ReportModel report = new ReportModel(
                        cursor.getInt(idIndex),
                        cursor.getString(titleIndex),
                        cursor.getString(categoryIndex),
                        cursor.getString(locationIndex),
                        cursor.getString(dateIndex),
                        cursor.getString(descIndex),
                        cursor.getString(typeIndex),
                        cursor.getString(emailIndex),
                        cursor.getString(nameIndex),
                        cursor.getString(imageIndex),
                        cursor.getDouble(latIndex),
                        cursor.getDouble(lonIndex)
                );
                userReports.add(report);
            } while (cursor.moveToNext());
            cursor.close();
        }
        
        if (userReports.isEmpty()) {
            tvEmptyMessage.setVisibility(View.VISIBLE);
            profileHistoryRecyclerView.setVisibility(View.GONE);
        } else {
            tvEmptyMessage.setVisibility(View.GONE);
            profileHistoryRecyclerView.setVisibility(View.VISIBLE);
        }

        adapter.notifyDataSetChanged();
    }
}

