package lostandfound;

public class Item {
    private int itemId, studentId,categoryId;
    private String categoryName, itemName, description, privateDetails, location, reportDate, reportType, status;

    public Item(int itemId, int studentId, int categoryId, String categoryName,
                String itemName, String description, String privateDetails,
                String location, String reportDate, String reportType, String status) {
        this.itemId = itemId;
        this.studentId = studentId;
        this.categoryId = categoryId;
        this.categoryName = categoryName;
        this.itemName = itemName;
        this.description = description;
        this.privateDetails = privateDetails;
        this.location = location;
        this.reportDate = reportDate;
        this.reportType = reportType;
        this.status = status;
    }

    public int getItemId() { return itemId; }
    public int getStudentId() { return studentId; }
    public int getCategoryId() { return categoryId; }
    public String getCategoryName() { return categoryName; }
    public String getItemName() { return itemName; }
    public String getDescription() { return description; }
    public String getPrivateDetails() { return privateDetails; }
    public String getLocation() { return location; }
    public String getReportDate() { return reportDate; }
    public String getReportType() { return reportType; }
    public String getStatus() { return status; }
}
