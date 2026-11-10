
package lk.rasheeda.demo.complaint;

import lk.rasheeda.database.ComplaintDAO;
import lk.rasheeda.model.complaint.ComplaintRow;
import lk.rasheeda.model.complaint.EscalationEntry;

import java.util.List;

public class ComplaintReadDemo {

    public static void main(String[] args) throws Exception {

        ComplaintDAO dao = new ComplaintDAO();

        // Step 1: Retrieve all complaints
        List<ComplaintRow> complaints =
                dao.findAllComplaints();

        System.out.println("===== STORED COMPLAINTS =====");

        for (ComplaintRow complaint : complaints) {

            System.out.println(
                    "\nComplaint ID: "
                            + complaint.complaintId()
            );

            System.out.println(
                    "Resident: " + complaint.residentName()
            );

            System.out.println(
                    "Severity: " + complaint.severity()
            );

            System.out.println(
                    "Status: " + complaint.status()
            );

            System.out.println(
                    "Assigned To: " + complaint.assignedTo()
            );
        }

        // Step 2: Retrieve history of first complaint
        if (!complaints.isEmpty()) {

            String complaintId =
                    complaints.get(0).complaintId();

            System.out.println(
                    "\n===== ESCALATION HISTORY: "
                            + complaintId + " ====="
            );

            List<EscalationEntry> history =
                    dao.findHistoryByComplaintId(complaintId);

            for (EscalationEntry entry : history) {

                System.out.println(
                        entry.handler()
                                + " | " + entry.action()
                                + " | " + entry.message()
                );
            }

        } else {
            System.out.println("No complaints found.");
        }
    }
}
