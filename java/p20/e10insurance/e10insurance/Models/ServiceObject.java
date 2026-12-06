package p20.e10insurance.e10insurance.Models;

import org.springframework.stereotype.Component;

@Component
public class ServiceObject {

    
    private String buttonAction;

    private String ServiceName;
    private String ClaimType;
    private String ClaimTypeLiteral;
    private String Cost;

    ServiceObject() {


    }

    public void setButtonAction(String buttonAction)
    {
        this.buttonAction = buttonAction;
    }

    public String getButtonAction()
    {
        return this.buttonAction;
    }
    
    public void setServiceName(String serviceName)
    {
        this.ServiceName = serviceName;
    }

    public String getServiceName()
    {
        return this.ServiceName;
    }

     public void setClaimType(String claimtype)
    {
        this.ClaimType = claimtype;
        this.ClaimTypeLiteral = "notSet";
        switch(claimtype)
        {
            case "m" : this.ClaimTypeLiteral = "Medical"; break;
            
            case "d" : this.ClaimTypeLiteral = "Dental"; break;
            
            case "v" : this.ClaimTypeLiteral = "Vision"; break;
            
            case "x" : this.ClaimTypeLiteral = "Drug"; break;
        }
    }

    public String getClaimType()
    {
        return this.ClaimType;
    }

      public void setCost(String cost)
    {
        this.Cost = cost;
    }

    public String getCost()
    {
        return this.Cost;
    }

    // claim type literal updated by setClaimType

    public String getClaimTypeLIteral()
    {
        return this.ClaimTypeLiteral;
    }

    
}
