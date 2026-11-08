package lk.rasheeda.demo.complaint;

import lk.rasheeda.model.complaint.ComplaintSeverity;
import lk.rasheeda.patterns.complaint.*;

import java.util.List;

public class ComplaintDemo {

    public static void main(String[] args) {

        // Step 1: Create handlers
        ComplaintHandler localStaff =
                new LocalStaffHandler();

        ComplaintHandler supervisor =
                new SupervisorHandler();

        ComplaintHandler cityManager =
                new CityManagerHandler();


        // Step 2: Build the handler chain
        localStaff.setNextHandler(supervisor);
        supervisor.setNextHandler(cityManager);


        // Step 3: Create sample complaints
        Complaint complaint1 = new Complaint(
                "CMP001",
                "Kamal",
                "Colombo 01",
                "Streetlight not working",
                ComplaintSeverity.LOW
        );

        Complaint complaint2 = new Complaint(
                "CMP002",
                "Nimal",
                "Colombo 02",
                "Water supply failure",
                ComplaintSeverity.MEDIUM
        );

        Complaint complaint3 = new Complaint(
                "CMP003",
                "Sunil",
                "Colombo 03",
                "Major power failure",
                ComplaintSeverity.HIGH
        );

        Complaint complaint4 = new Complaint(
                "CMP004",
                "Amal",
                "Colombo 04",
                "Critical infrastructure failure",
                ComplaintSeverity.CRITICAL
        );


        // Step 4: Collect complaints
        List<Complaint> complaints = List.of(
                complaint1,
                complaint2,
                complaint3,
                complaint4
        );


        // Step 5: Process each complaint
        for (Complaint complaint : complaints) {

            System.out.println("\n----------------------");

            System.out.println(
                    "Complaint ID: "
                            + complaint.getComplaintId()
            );

            System.out.println(
                    "Severity: "
                            + complaint.getSeverity()
            );

            // Start the Chain of Responsibility
            localStaff.handle(complaint);


            // Step 6: Display final result
            System.out.println(
                    "Final Status: "
                            + complaint.getStatus()
            );

            System.out.println(
                    "Assigned To: "
                            + complaint.getAssignedTo()
            );
        }

    }

}
