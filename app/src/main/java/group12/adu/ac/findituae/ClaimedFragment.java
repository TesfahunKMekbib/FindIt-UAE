package group12.adu.ac.findituae;

import android.database.Cursor;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;

public class ClaimedFragment extends Fragment {

    private RecyclerView itemsRecyclerView;
    private ReportAdapter adapter;
    private ArrayList<ReportModel> claimedList;
    private DatabaseHelper dbHelper;
    private TextView tvEmptyMessage;

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_claimed, container, false);

        dbHelper = new DatabaseHelper(getContext());
        itemsRecyclerView = view.findViewById(R.id.itemsRecyclerView);
        tvEmptyMessage = view.findViewById(R.id.tvEmptyMessage);
        
        claimedList = new ArrayList<>();
        adapter = new ReportAdapter(getContext(), claimedList);
        itemsRecyclerView.setLayoutManager(new LinearLayoutManager(getContext()));
        itemsRecyclerView.setAdapter(adapter);

        loadClaimedItems();

        return view;
    }

    @Override
    public void onResume() {
        super.onResume();
        loadClaimedItems();
    }


    private void loadClaimedItems() {
        claimedList.clear();
        Cursor cursor = dbHelper.getReportsByType("CLAIMED");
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
                claimedList.add(report);
            } while (cursor.moveToNext());
            cursor.close();
        }
        
        if (claimedList.isEmpty()) {
            tvEmptyMessage.setVisibility(View.VISIBLE);
            itemsRecyclerView.setVisibility(View.GONE);
        } else {
            tvEmptyMessage.setVisibility(View.GONE);
            itemsRecyclerView.setVisibility(View.VISIBLE);
        }

        adapter.notifyDataSetChanged();
    }

}
