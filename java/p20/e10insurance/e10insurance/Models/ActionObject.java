package p20.e10insurance.e10insurance.Models;

public class ActionObject {

    private String action;
    private String claimId;

    

    public ActionObject(String action, String claimId)
    {
        this.action = action;
        this.claimId = claimId;
    }


    public String getAction()
    {
        return action;
    }

    public String getClaimId()
    {
        return claimId;
    }
    
}
 