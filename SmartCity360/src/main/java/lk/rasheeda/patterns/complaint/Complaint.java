
package lk.rasheeda.patterns.complaint;

import lk.rasheeda.model.complaint.ComplaintSeverity;
import lk.rasheeda.model.complaint.ComplaintStatus;

public class Complaint {

    private final String complaintId;
    private final String residentName;
    private final String location;
    private final String description;
    private final ComplaintSeverity severity;

    private ComplaintStatus status;
    private String assignedTo;



    public Complaint(
            String complaintId,
            String residentName,
            String location,
            String description,
            ComplaintSeverity severity
    ) {
        this.complaintId = complaintId;
        this.residentName = residentName;
        this.location = location;
        this.description = description;
        this.severity = severity;

        this.status = ComplaintStatus.SUBMITTED;
        this.assignedTo = "Unassigned";
    }

    public String getComplaintId() {
        return complaintId;
    }

    public String getResidentName() {
        return residentName;
    }

    public String getLocation() {
        return location;
    }

    public String getDescription() {
        return description;
    }

    public ComplaintSeverity getSeverity() {
        return severity;
    }

    public ComplaintStatus getStatus() {
        return status;
    }

    public String getAssignedTo() {
        return assignedTo;
    }

    public void assignTo(String handlerName) {
        this.assignedTo = handlerName;
        this.status = ComplaintStatus.ASSIGNED;
    }

    public void markUnresolved() {
        this.assignedTo = "Unassigned";
        this.status = ComplaintStatus.UNRESOLVED;
    }
}
