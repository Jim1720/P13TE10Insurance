package p20.e10insurance.e10insurance.Models;

import java.util.ArrayList;
import java.util.List;

import org.springframework.stereotype.Component;

@Component
public class Servicelist {  
    
    private String buttonAction;
    
    private List<Service> services;   
    
    private String serviceName;

     // constructor
    public Servicelist()
    { 
        
        services = new ArrayList<Service>();  
    }  
  

     // controller loads plans from PlanBean when plan screen is first displayed.
    public void setServices(List<Service> inputServices)
    {
        for (Service p : inputServices)
        {
            // add underscores 
            services.add(p);
        }
    }

    // screen uses this to load data.
    public List<Service> getServices()
    { 
        
        return this.services;
    }



    public String getServiceName()
    {
        return this.serviceName;
    }

    public void setServiceName(String serviceName)
    {
        this.serviceName = serviceName;
    }

    
    public String getButtonAction()
    {
        return this.buttonAction;
    }

     public void setButtonAction(String action) {

        this.buttonAction = action;
    }
 
}
