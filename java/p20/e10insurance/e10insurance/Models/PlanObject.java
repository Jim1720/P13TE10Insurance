package p20.e10insurance.e10insurance.Models;

import org.springframework.stereotype.Component;

@Component
public class PlanObject {
    
    
    private String buttonAction;

    private String PlanName;
    private String PlanLiteral;
    private String Percent;
 
    PlanObject () {
        
    }

     
    
    public void setButtonAction(String buttonAction)
    {
        this.buttonAction = buttonAction;
    }

    public String getButtonAction()
    {
        return this.buttonAction;
    }

    public void setPlanName(String planname)
    {
        PlanName = planname;
    }

    public String getPlanName()
    {
        return this.PlanName;
    } 

    public String getPlanLiteral()
    {
        return this.PlanLiteral;
    }

    public void setPlanLiteral(String literal)
    {
        this.PlanLiteral = literal;
    }

    public String getPercent()
    {
        return this.Percent;
    }

    public void setPercent(String percent)
    { 
        this.Percent =  percent;
    }


}
