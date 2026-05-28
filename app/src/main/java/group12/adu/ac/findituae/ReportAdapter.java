package group12.adu.ac.findituae;

import android.content.Context;
import android.content.Intent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;

public class ReportAdapter extends RecyclerView.Adapter<ReportAdapter.ReportViewHolder> {

    private Context context;
    private ArrayList<ReportModel> reportList;

    public ReportAdapter(Context context, ArrayList<ReportModel> reportList) {
        this.context = context;
        this.reportList = reportList;
    }

    @NonNull
    @Override
    public ReportViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        // We will use the fragment_found or fragment_lost style for items? 
        // Actually, typically we have a separate item_card.xml. 
        // Since we modified fragment_found to be a relative layout representing ONE item earlier, 
        // let's assume we use a simplified version for the list items.
        View view = LayoutInflater.from(context).inflate(R.layout.fragment_found, parent, false);
        return new ReportViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ReportViewHolder holder, int position) {
        ReportModel report = reportList.get(position);

        holder.tvTitle.setText(report.getTitle());
        holder.tvLocation.setText(report.getLocation());
        holder.tvTime.setText(report.getDate());
        holder.tvReporter.setText("BY " + report.getUserEmail());
        holder.statusBadge.setText(report.getType());

        if (report.getType().equals("FOUND")) {
            holder.statusBadge.setTextColor(context.getResources().getColor(R.color.uae_green));
        } else {
            holder.statusBadge.setTextColor(context.getResources().getColor(R.color.uae_red));
        }

        // Set click listener to open details
        holder.itemView.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(context, Details.class);
                intent.putExtra("title", report.getTitle());
                intent.putExtra("category", report.getCategory());
                intent.putExtra("location", report.getLocation());
                intent.putExtra("date", report.getDate());
                intent.putExtra("description", report.getDescription());
                intent.putExtra("type", report.getType());
                intent.putExtra("reporter", report.getUserEmail());
                context.startActivity(intent);
            }
        });
    }

    @Override
    public int getItemCount() {
        return reportList.size();
    }

    public static class ReportViewHolder extends RecyclerView.ViewHolder {
        TextView tvTitle, tvLocation, tvTime, tvReporter, statusBadge;
        ImageView itemIcon;

        public ReportViewHolder(@NonNull View itemView) {
            super(itemView);
            tvTitle = itemView.findViewById(R.id.itemTitle);
            tvLocation = itemView.findViewById(R.id.itemLocation);
            tvTime = itemView.findViewById(R.id.itemTime);
            tvReporter = itemView.findViewById(R.id.itemReporter);
            statusBadge = itemView.findViewById(R.id.statusBadge);
            itemIcon = itemView.findViewById(R.id.itemIcon);
        }
    }
}
