package lk.rasheeda.patterns.complaint;

import lk.rasheeda.model.complaint.ComplaintSeverity;

public class SupervisorHandler extends ComplaintHandler {

    @Override
    public void handle(Complaint complaint) {

        if (complaint.getSeverity() == ComplaintSeverity.MEDIUM) {

            complaint.assignTo("Supervisor");

            System.out.println(
                    "Supervisor assigned complaint: "
                            + complaint.getComplaintId()
            );

        } else {

            System.out.println(
                    "Supervisor cannot handle. Forwarding..."
            );

            forward(complaint);
        }
    }
}
