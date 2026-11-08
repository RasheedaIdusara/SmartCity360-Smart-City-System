
package lk.rasheeda.patterns.complaint;

public abstract class ComplaintHandler {

    private ComplaintHandler nextHandler;

    public void setNextHandler(ComplaintHandler nextHandler) {
        this.nextHandler = nextHandler;
    }

    public abstract void handle(Complaint complaint);

    protected void forward(Complaint complaint) {

        if (nextHandler != null) {

            nextHandler.handle(complaint);

        } else {

            complaint.markUnresolved();

            System.out.println(
                    "No suitable handler found for complaint: "
                            + complaint.getComplaintId()
            );
        }
    }
}
