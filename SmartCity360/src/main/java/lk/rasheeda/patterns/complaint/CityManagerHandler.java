package lk.rasheeda.patterns.complaint;

import lk.rasheeda.model.complaint.ComplaintSeverity;

public class CityManagerHandler extends ComplaintHandler {

    @Override
    public void handle(Complaint complaint) {

        if (complaint.getSeverity() == ComplaintSeverity.HIGH) {

            complaint.assignTo("City Manager");

            System.out.println(
                    "City Manager assigned complaint: "
                            + complaint.getComplaintId()
            );

        } else {

            System.out.println(
                    "City Manager cannot handle. Forwarding..."
            );

            forward(complaint);
        }
    }
}
