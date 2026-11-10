package lk.rasheeda.model.complaint;

public record ComplaintRow(

        String complaintId,
        String residentName,
        String location,
        String description,
        String severity,
        String status,
        String assignedTo,
        String createdAt

) {
}
