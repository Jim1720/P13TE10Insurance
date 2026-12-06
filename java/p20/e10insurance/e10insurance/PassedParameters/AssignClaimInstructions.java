package p20.e10insurance.e10insurance.PassedParameters;

import org.springframework.stereotype.Component;

@Component
public class AssignClaimInstructions {

    private String currentCustomerId;
    private String newCustomerId;

    AssignClaimInstructions()
    {

    }

    public void setCurrentCustomerId(String currentCustomerId)
    {
        this.currentCustomerId= currentCustomerId;
    }
    public String getCurrentCustomerId()
    {
        return this.currentCustomerId;
    }

    public void setNewCustomerId(String newCustomerId)
    {
         this.newCustomerId = currentCustomerId;
    }
    public String getNewCustomerId()
    {
        return this.newCustomerId;
    }

}