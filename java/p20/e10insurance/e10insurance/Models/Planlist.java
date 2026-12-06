package p20.e10insurance.e10insurance.Models;

import java.util.ArrayList;
import java.util.List;

import org.springframework.stereotype.Component;

@Component
public class Planlist {  

    private String buttonAction;

    private List<Plan> plans;    

    private String planName;

     // constructor
    public Planlist()
    { 
        
        plans = new ArrayList<Plan>();  
    }  
  

     // controller loads plans from PlanBean when plan screen is first displayed.
    public void setPlans(List<Plan> inputPlans)
    {
        for (Plan p : inputPlans)
        {
            // add underscores 
            plans.add(p);
        }
    }

    // screen uses this to load data.
    public List<Plan> getPlans()
    {
         
        
        return this.plans;
    }
 

    public void setPlanName(String planName)
    {
        this.planName = planName;
    }

    public String getPlanName()
    {
        return this.planName;
    }

    public String getButtonAction() {

        return this.buttonAction;
    } 
    
    public void setButtonAction(String action) {

        this.buttonAction = action;
    }
}
