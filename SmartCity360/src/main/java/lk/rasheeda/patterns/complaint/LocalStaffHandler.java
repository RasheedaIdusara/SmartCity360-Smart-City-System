package lk.rasheeda.patterns.complaint;

import lk.rasheeda.model.complaint.ComplaintSeverity;

public class LocalStaffHandler extends ComplaintHandler {

    @Override
    public void handle(Complaint complaint) {

        if (complaint.getSeverity() == ComplaintSeverity.LOW) {

            complaint.assignTo("Local Staff");

            System.out.println(
                    "Local Staff assigned complaint: "
                            + complaint.getComplaintId()
            );

        } else {

            System.out.println(
                    "Local Staff cannot handle. Forwarding..."
            );

            forward(complaint);
        }
    }
}
