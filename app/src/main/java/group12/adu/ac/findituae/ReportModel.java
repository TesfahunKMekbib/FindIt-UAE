package group12.adu.ac.findituae;

public class ReportModel {
    private int id;
    private String title;
    private String category;
    private String location;
    private String date;
    private String description;
    private String type;
    private String userEmail;
    private double latitude;
    private double longitude;

    public ReportModel(int id, String title, String category, String location, String date, String description, String type, String userEmail, double latitude, double longitude) {
        this.id = id;
        this.title = title;
        this.category = category;
        this.location = location;
        this.date = date;
        this.description = description;
        this.type = type;
        this.userEmail = userEmail;
        this.latitude = latitude;
        this.longitude = longitude;
    }

    public int getId() { return id; }
    public String getTitle() { return title; }
    public String getCategory() { return category; }
    public String getLocation() { return location; }
    public String getDate() { return date; }
    public String getDescription() { return description; }
    public String getType() { return type; }
    public String getUserEmail() { return userEmail; }
    public double getLatitude() { return latitude; }
    public double getLongitude() { return longitude; }
}
