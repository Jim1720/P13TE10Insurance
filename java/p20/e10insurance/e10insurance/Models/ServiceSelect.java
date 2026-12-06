package p20.e10insurance.e10insurance.Models;

import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

@Component
public class ServiceSelect {

    
    // this the model for the plan screen and it 
    // will hold list of plans from the PlanBean
    // and selected plan returned from form.
 
    
    private List<Service> services; 

    // constructor
    ServiceSelect()
    {
        services = new ArrayList<Service>(); 
    }  

      // controller loads services from Service bean when service screen is first displayed.
    public void setServices(List<Service> inputServices)
    {
        for (Service p : inputServices)
        {
            services.add(p);
        }
    }

    // screen uses this to load data.
    public List<Service> getServices()
    {
        
        return this.services;
    }
     
}
