
package lk.rasheeda.patterns.complaint;

public abstract class ComplaintHandler {

    private ComplaintHandler nextHandler;

    public void setNextHandler(ComplaintHandler nextHandler) {
        this.nextHandler = nextHandler;
    }

    public abstract void handle(Complaint complaint);

    protected void forward(Complaint complaint) {

        String currentHandler =
                this.getClass().getSimpleName();

        if (nextHandler != null) {

            String nextHandlerName =
                    nextHandler.getClass().getSimpleName();

            // Record forwarding history
            complaint.addHistory(
                    currentHandler,
                    "FORWARDED",
                    "Forwarded to " + nextHandlerName
            );


            nextHandler.handle(complaint);

        } else {

            complaint.addHistory(
                    currentHandler,
                    "NO_HANDLER",
                    "No next handler available"
            );

            complaint.markUnresolved();

            System.out.println(
                    "No suitable handler found for complaint: "
                            + complaint.getComplaintId()
            );
        }
    }
}
