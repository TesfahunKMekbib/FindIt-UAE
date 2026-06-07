package group12.adu.ac.findituae;

import android.database.Cursor;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.TextView;

import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;

public class HomeFragment extends Fragment {

    private RecyclerView recentRecyclerView;
    private ReportAdapter adapter;
    private ArrayList<ReportModel> recentList;
    private ArrayList<ReportModel> allRecentItems; // Original list for filtering
    private DatabaseHelper dbHelper;
    private TextView tvLostCount, tvFoundCount, tvUserName, tvClaimedCount, tvEmptyMessage;
    private EditText searchEditText;
    private SessionManager sessionManager;

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_home, container, false);

        dbHelper = new DatabaseHelper(getContext());
        sessionManager = new SessionManager(getContext());
        
        recentRecyclerView = view.findViewById(R.id.recentRecyclerView);
        tvLostCount = view.findViewById(R.id.numberOfLostItems);
        tvFoundCount = view.findViewById(R.id.numberOfFoundItems);
        tvClaimedCount = view.findViewById(R.id.numberOfClaimedItems);
        tvUserName = view.findViewById(R.id.userName);
        searchEditText = view.findViewById(R.id.searchEditText);
        tvEmptyMessage = view.findViewById(R.id.tvEmptyMessage);
        View profileCard = view.findViewById(R.id.profileCard);
        View cardLost = view.findViewById(R.id.cardLost);
        View cardFound = view.findViewById(R.id.cardFound);
        View cardClaimed = view.findViewById(R.id.cardClaimed);

        cardLost.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                navigateToFragment(new LostFragment(), R.id.nav_lost);
            }
        });

        cardFound.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                navigateToFragment(new FoundFragment(), R.id.nav_found);
            }
        });

        cardClaimed.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                navigateToFragment(new ClaimedFragment(), R.id.nav_claimed);
            }
        });

        profileCard.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                navigateToFragment(new ProfileFragment(), R.id.nav_profile);
            }
        });
        
        tvUserName.setText(sessionManager.getUserName());

        recentList = new ArrayList<>();
        allRecentItems = new ArrayList<>();
        adapter = new ReportAdapter(getContext(), recentList);
        recentRecyclerView.setLayoutManager(new LinearLayoutManager(getContext()));
        recentRecyclerView.setAdapter(adapter);

        loadData();

        // Search filtering logic
        searchEditText.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                filter(s.toString());
            }

            @Override
            public void afterTextChanged(Editable s) {}
        });

        return view;
    }

    @Override
    public void onResume() {
        super.onResume();
        loadData(); // Refresh data when fragment becomes visible again
    }

    private void filter(String text) {
        if (allRecentItems == null) return;
        ArrayList<ReportModel> filteredList = new ArrayList<>();
        if (text.isEmpty()) {
            filteredList.addAll(allRecentItems);
        } else {
            for (ReportModel item : allRecentItems) {
                if (item.getTitle() != null && item.getTitle().toLowerCase().contains(text.toLowerCase())) {
                    filteredList.add(item);
                }
            }
        }
        if (adapter != null) {
            adapter.filterList(filteredList);
        }
    }

    private void navigateToFragment(Fragment fragment, int navItemId) {
        if (getActivity() instanceof MainActivity) {
            getActivity().getSupportFragmentManager()
                    .beginTransaction()
                    .replace(R.id.container, fragment)
                    .commit();

            com.google.android.material.bottomnavigation.BottomNavigationView nav = getActivity().findViewById(R.id.bottomNav);
            if (nav != null) {
                nav.setSelectedItemId(navItemId);
            }
        }
    }

    private void loadData() {
        recentList.clear();
        allRecentItems.clear();
        Cursor cursor = dbHelper.getAllReports();
        
        int lostCount = 0;
        int foundCount = 0;
        int claimedCount = 0;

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
                
                if (recentList.size() < 5) {
                    recentList.add(report);
                    allRecentItems.add(report);
                }
                
                if ("LOST".equals(report.getType())) {
                    lostCount++;
                } else if ("FOUND".equals(report.getType())) {
                    foundCount++;
                } else if ("CLAIMED".equals(report.getType())) {
                    claimedCount++;
                }
            } while (cursor.moveToNext());
            cursor.close();
        }
        
        if (recentList.isEmpty()) {
            tvEmptyMessage.setVisibility(View.VISIBLE);
            recentRecyclerView.setVisibility(View.GONE);
        } else {
            tvEmptyMessage.setVisibility(View.GONE);
            recentRecyclerView.setVisibility(View.VISIBLE);
        }
        
        adapter.notifyDataSetChanged();
        
        tvLostCount.setText(String.valueOf(lostCount));
        tvFoundCount.setText(String.valueOf(foundCount));
        tvClaimedCount.setText(String.valueOf(claimedCount));
    }
}

