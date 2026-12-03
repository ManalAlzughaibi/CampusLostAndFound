/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package lostandfound;

/**
 *
 * @author manna
 */
public class Claim {
    
private int claimId; // Primary key from claims table
private int studentId; // Foreign key referencing students table
private int itemId; // Foreign key referencing items table
private String claimDetails; // Ownership proof entered by the student
private String claimDate; // Submission date (YYYY-MM-DD)
private String status; // Claim status: Pending, Approved, or Rejected

public Claim() { // Default empty constructor
}

public Claim(int claimId, int studentId, int itemId, String claimDetails, String claimDate, String status) { // Parameterized constructor
    this.claimId = claimId; // Assign claim ID
    this.studentId = studentId; // Assign student ID
    this.itemId = itemId; // Assign item ID
    this.claimDetails = claimDetails; // Assign claim details
    this.claimDate = claimDate; // Assign claim date
    this.status = status; // Assign claim status
}

public int getClaimId() { // Returns claim ID
    return claimId;
}

public void setClaimId(int claimId) { // Sets claim ID
    this.claimId = claimId;
}

public int getStudentId() { // Returns student ID
    return studentId;
}

public void setStudentId(int studentId) { // Sets student ID
    this.studentId = studentId;
}

public int getItemId() { // Returns item ID
    return itemId;
}

public void setItemId(int itemId) { // Sets item ID
    this.itemId = itemId;
}

public String getClaimDetails() { // Returns claim details
    return claimDetails;
}

public void setClaimDetails(String claimDetails) { // Sets claim details
    this.claimDetails = claimDetails;
}

public String getClaimDate() { // Returns claim date
    return claimDate;
}

public void setClaimDate(String claimDate) { // Sets claim date
    this.claimDate = claimDate;
}

public String getStatus() { // Returns claim status
    return status;
}

public void setStatus(String status) { // Sets claim status
    this.status = status;
}
}