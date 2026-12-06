package p20.e10insurance.e10insurance.Controllers; 
 
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model; 
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.client.RestTemplate;

import p20.e10insurance.e10insurance.Beans.EditBean;
import p20.e10insurance.e10insurance.Beans.ServiceBean; 
import p20.e10insurance.e10insurance.Beans.SessionBean; 
import p20.e10insurance.e10insurance.Models.ServiceObject;
import p20.e10insurance.e10insurance.Models.ServiceSelect;
import p20.e10insurance.e10insurance.Models.Servicelist;

@Controller
public class MaintainServiceController { 

    @Value("${E10UrlPrefix:notSet}")
    String urlPrefix; 
     
    @SuppressWarnings("removal")
    RestTemplate restTemplate; 
 
    SessionBean sessionBean;
 
    ServiceBean serviceBean; 
 
    private EditBean editBean;  
 
    ServiceSelect serviceSelect;
 
    ServiceObject serviceObject;
 
    Servicelist servicelist;

    MaintainServiceController(@SuppressWarnings("removal") RestTemplate restTemplate,
        SessionBean sessionBean,
        ServiceBean serviceBean,
        EditBean editBean,
        ServiceSelect serviceSelect,
        ServiceObject serviceObject,
        Servicelist serviceList

    )
    {
        this.restTemplate = restTemplate;
        this.sessionBean = sessionBean;
        this.editBean = editBean;
        this.serviceSelect = serviceSelect;
        this.serviceObject = serviceObject;
        this.servicelist = serviceList;
    }
    
    @RequestMapping(value = "/servicelist", method = RequestMethod.GET)
    public String setupPlanScreen(Model model, @ModelAttribute Servicelist servicelist)
    {   
        
        if(!sessionBean.isAdminSignedIn())
        {
           // shows must be signed in screen with
           // a button to return to start 
           // valid signin check  
           sessionBean.SetRedirect("/unauth");  
           return "layout";
        }  
        // logic to read plan data

        //var off = "";
        //sessionBean.SetMessage(off);
        // delete screen puts message here
        
        /* if(!serviceBean.isLoaded()) for service list always reload */
    
        serviceBean.clearList();
        serviceBean.LoadServices(); 
        
       
        if(!sessionBean.areServicesLoaded())
        { 
            sessionBean.SetMessage("Services not loaded.");
            sessionBean.SetRedirect("/error");
        } 

        var serviceList = serviceBean.getAllServices();
        servicelist.setServices(serviceList);
        
        model.addAttribute("servicelist", servicelist);

        // now show the plans  

        sessionBean.setScreen("/servicelist");
        sessionBean.SetRedirect("/servicelist");
        return "layout";
    }   
    
     
    @RequestMapping(value = "/servicelist", method = RequestMethod.POST)
    public String processPlanList(Model model, @ModelAttribute Servicelist servicelist) 
    {   
        
        if(!sessionBean.isAdminSignedIn())
        {
           // shows must be signed in screen with
           // a button to return to start 
           // valid signin check  
           sessionBean.SetRedirect("/unauth");  
           return "layout";
        }   

        var action = servicelist.getButtonAction();

        if(action.equals("edit"))
        {  
           // similar to history controller calling /adjustment
           sessionBean.setServiceName(servicelist.getServiceName()); 
           return "redirect:/serviceupdate";
        } 

         if(action.equals("delx"))
        {    
            
           sessionBean.setServiceName(servicelist.getServiceName()); 
           return "redirect:/servicedelete"; 
        }  

        // should not do this. 
        sessionBean.SetMessage("Can not process service list.");
        sessionBean.SetRedirect("/error");
        return "layout";

    
    }

    
    @RequestMapping(value = "/serviceadd", method = RequestMethod.GET)
    public String planAddScreen(Model model, @ModelAttribute ServiceObject service)
    {   
        
        if(!sessionBean.isAdminSignedIn())
        {
           // shows must be signed in screen with
           // a button to return to start 
           // valid signin check  
           sessionBean.SetRedirect("/unauth");  
           return "layout";
        }  
        model.addAttribute("service", service);

        // now show the plans  

        sessionBean.setScreen("/serviceadd");
        sessionBean.SetRedirect("/serviceadd");
        return "layout";
    }

    
    
    @RequestMapping(value = "/serviceadd", method = RequestMethod.POST)
    public String processPlanAdd(Model model, @ModelAttribute ServiceObject service)
    {   
        
        if(!sessionBean.isAdminSignedIn())
        {
           // shows must be signed in screen with
           // a button to return to start 
           // valid signin check  
           sessionBean.SetRedirect("/unauth");  
           return "layout";
        }  

        String serviceName = service.getServiceName().trim();
        String claimType = service.getClaimType().trim();
        String cost = service.getCost().trim(); 
        String empty = ""; 

        model.addAttribute("service", service);

        if(serviceName.equals(empty))  
        {
            sessionBean.SetMessage("Please enter the new service name.");
            return "layout";
        }

        if(claimType.equals(empty))  
        {
            sessionBean.SetMessage("Please enter the claim type.");
            return "layout";
        } 
        
        if(cost.equals(empty))  

        {
            sessionBean.SetMessage("Please enter the cost.");
            return "layout";
        }

        
       if(!editBean.ValidData(serviceName, EditBean.dataFieldRequirements.name4))
       {
           sessionBean.SetMessage("Invalid Service Name. Alphanumeric only.");
           return "layout";
       } 
          
       if(!editBean.ValidData(claimType, EditBean.dataFieldRequirements.claimtype))
       {
           sessionBean.SetMessage("Invalid Claim type, m,d,v,x allowed.");
           return "layout";
       }

       if(!editBean.ValidData(cost, EditBean.dataFieldRequirements.floater))
       {
           sessionBean.SetMessage("Cost must be a float number.");
           return "layout";
       }

       
       // *----------------------------------------------
       //  check for existing plan 
       // *----------------------------------------------

       // edits good add the plan
       ServiceObject existingServiceObject = readService(serviceName);
       if(existingServiceObject != null)
       {
          sessionBean.SetMessage("Service already exists.");
          return "layout";
       }

       String message = "";

       ResponseEntity<ServiceObject> response = null;

       var token = sessionBean.getToken();
       
        // header correction : 
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.TEXT_PLAIN);
            // end
       //var headers = new LinkedMultiValueMap<String,String>();  
       headers.set("E20Token",token); 

       try
       {
           //*= = = = = = = call server to add custome and check results - - - -  
           String prefix = urlPrefix;
           String url = prefix + "/addservice"; 
           HttpEntity<ServiceObject> request = new HttpEntity<ServiceObject>(service, headers); 
           try
           {
               response = restTemplate.exchange(url,HttpMethod.POST,request,ServiceObject.class);
               var error = response.getStatusCode() != HttpStatus.OK;
               if (error)
               {
                   //message = response.getBody();
                   //var code  = "Error in create customer status: " + response.getStatusCode() + 
                   //    "message: " + message;
                   model.addAttribute("service", service);
                   sessionBean.SetMessage(message);
                   return "layout";
               }  
               message = "Service added successfully.";
               sessionBean.SetMessage(message);
               return "layout";
           }
           catch (Exception e)
           {
               // expiration
               message = "Bad Request.";
               model.addAttribute("service", service);
               sessionBean.SetMessage(message);
               return "layout";
           }
       }
       catch(Exception e)
       {
           
           if(response == null)
           {
                // can not connect to server.
               message = "Server is unavailable - contact Administrator.";
               model.addAttribute("service", service);
               sessionBean.SetMessage(message);
               return "layout";
           }
   
           // can not connect to server.
           message = "Server is down. Please contact administrator. Thank you.";
           model.addAttribute("service", service);
           sessionBean.SetMessage(message);
           return "layout";
    }
 
}

    
    private ServiceObject readService(String serviceName)
    {
         // returns true or false if plan exists or not.

        // escape special characters .. 
       serviceName = Encode(serviceName);
        
       ResponseEntity<ServiceObject> response = null;

       try
       {
           //*= = = = = = = call server to add custome and check results - - - -  
           String prefix = urlPrefix;
           String url = prefix + "/readservice/" +  serviceName;
           HttpEntity<ServiceObject> request = new HttpEntity<>(serviceObject);
           try
           {
               response = restTemplate.exchange(url,HttpMethod.GET,request,ServiceObject.class);
                var found = response.getStatusCode() == HttpStatus.OK;
               if (found)
               {
                  ServiceObject so =  response.getBody();
                  return(so);
               }
               return null;
           }
           catch (Exception e)
           {
                return null;
           }
       }
       catch(Exception e)
       {
           
           if(response == null)
           {
               return null;
           }
   
           // can not connect to server.
           return null;
        } 
    }

    

    @RequestMapping(value = "/serviceupdate", method = RequestMethod.GET)
    public String planUpdateScreen(Model model, @ModelAttribute ServiceObject service)
    {   
        
        if(!sessionBean.isAdminSignedIn())
        {
           // shows must be signed in screen with
           // a button to return to start 
           // valid signin check  
           sessionBean.SetRedirect("/unauth");  
           return "layout";
        }  
  
        String serviceName = sessionBean.getServiceName();
        ServiceObject existingServiceData = readService(serviceName); 

        model.addAttribute("service", existingServiceData);

        // now show the plans  

        sessionBean.setScreen("/serviceupdate");
        sessionBean.SetRedirect("/serviceupdate");
        return "layout";
    }

    @RequestMapping(value = "/serviceupdate", method = RequestMethod.POST)
    public String ProcessPlanUpdate(Model model, @ModelAttribute ServiceObject service)
    {   
        
        if(!sessionBean.isAdminSignedIn())
        {
           // shows must be signed in screen with
           // a button to return to start 
           // valid signin check  
           sessionBean.SetRedirect("/unauth");  
           return "layout";
        }  
 
        String description = service.getServiceName().trim();
        String claimType = service.getClaimType().trim();
        String cost = service.getCost();
        String empty = "";

        model.addAttribute("service", service);

        if(description.equals(empty))  
        {
            sessionBean.SetMessage("Please enter the description.");
            return "layout";
        } if(cost.equals(empty))  

        {
            sessionBean.SetMessage("Please enter the claim type.");
            return "layout";
        }

         

       if(!editBean.ValidData(claimType, EditBean.dataFieldRequirements.claimtype))
       {
           sessionBean.SetMessage("Invalid Claim type, m,d,v,x allowed.");
           return "layout";
       }

       if(!editBean.ValidData(cost, EditBean.dataFieldRequirements.floater))
       {
           sessionBean.SetMessage("Cost must be a float number.");
           return "layout";
       }
    

       // edits good add the plan

       String message = "";

       ResponseEntity<ServiceObject> response = null;

       try
       {
           //*= = = = = = = call server to add custome and check results - - - -  
           String prefix = urlPrefix;
           String url = prefix + "/updateservice"; 
           HttpEntity<ServiceObject> request = new HttpEntity<ServiceObject>(service); 
           try
           {
               response = restTemplate.exchange(url,HttpMethod.PUT,request,ServiceObject.class);
               var error = response.getStatusCode() != HttpStatus.OK;
               if (error)
               {
                   //message = response.getBody();
                   //var code  = "Error in create customer status: " + response.getStatusCode() + 
                   //    "message: " + message; 
                   model.addAttribute("service", service);
                   sessionBean.SetMessage(message);
                   return "layout";
               } 
               message = "Plan upated successfully."; 
               sessionBean.SetMessage(message); 
               // transfer to service list screen with message    
               return "redirect:/servicelist";
           }
           catch (Exception e)
           {
               // expiration
               message = "Bad Request."; 
               model.addAttribute("service", service);
               sessionBean.SetMessage(message);
               return "layout";
           }
       }
       catch(Exception e)
       {
           
           if(response == null)
           {
                // can not connect to server.
               message = "Server is unavailable - contact Administrator.";
               model.addAttribute("service", service);
               sessionBean.SetMessage(message);
               return "layout";
           }
   
           // can not connect to server.
           message = "Server is down. Please contact administrator. Thank you.";
           model.addAttribute("service", service);
           sessionBean.SetMessage(message);
           return "layout";
    }
 
   } 

   
    @RequestMapping(value = "/servicedelete", method = RequestMethod.GET)
    public String planDeleteScreen(Model model, @ModelAttribute ServiceObject service)
    {   
        
        if(!sessionBean.isAdminSignedIn())
        {
           // shows must be signed in screen with
           // a button to return to start 
           // valid signin check  
           sessionBean.SetRedirect("/unauth");  
           return "layout";
        }  
        // todo: check special character edits and procs
        //  edits
        //  proc tests

        // x todo: add readplan ondeletes in case extra enter hit
        //   x no: jump to list , instead, if  success.
        // x todo: check setServiceName on the list controller
        
        String serviceName = sessionBean.getServiceName();
        service = readService(serviceName); 

        model.addAttribute("service", service);

        
        sessionBean.SetMessage("Remove this service ?");
        sessionBean.setConfirmServiceDelete("N");

        // now show the plans  

        sessionBean.setScreen("/servicedelete");
        sessionBean.SetRedirect("/servicedelete");
        return "layout";
    }

    
    
    @RequestMapping(value = "/servicedelete", method = RequestMethod.POST)
    public String ProcessPlanDelete(Model model, @ModelAttribute ServiceObject service)
    {   
        
        if(!sessionBean.isAdminSignedIn())
        {
           // shows must be signed in screen with
           // a button to return to start 
           // valid signin check  
           sessionBean.SetRedirect("/unauth");  
           return "layout";
        }  

        String confirmed = sessionBean.getConfirmServiceDelete();
        if (confirmed == null || confirmed.equals("Y") == false)
        {
            sessionBean.setConfirmServiceDelete("Y");
            sessionBean.SetMessage("Click again to confirm delete");
            
            model.addAttribute("service", service);
            return "layout";
        } 
       

       // edits good delete the service

       String message = "";

       ResponseEntity<ServiceObject> response = null;

       try
       {
           //*= = = = = = = call server to add custome and check results - - - -  
           String prefix = urlPrefix;
           String url = prefix + "/deleteservice"; 
           HttpEntity<ServiceObject> request = new HttpEntity<ServiceObject>(service); 
           try
           {
               response = restTemplate.exchange(url,HttpMethod.DELETE,request,ServiceObject.class);
               var error = response.getStatusCode() != HttpStatus.OK;
               if (error)
               {
                   //message = response.getBody();
                   //var code  = "Error in create customer status: " + response.getStatusCode() + 
                   //    "message: " + message;
                   model.addAttribute("service", service);
                   sessionBean.SetMessage(message);
                   return "layout";
               } 
               message = "Service removed successfully."; 
               sessionBean.SetMessage(message); 
                // transfer to service list screen with message    
               return "redirect:/servicelist";
           }
           catch (Exception e)
           {
               // expiration
               message = "Bad Request.";
               model.addAttribute("service", service);
               sessionBean.SetMessage(message);
               return "layout";
           }
       }
       catch(Exception e)
       {
           
           if(response == null)
           {
                // can not connect to server.
               message = "Server is unavailable - contact Administrator.";
               model.addAttribute("service", service);
               sessionBean.SetMessage(message);
               return "layout";
           }
   
           // can not connect to server.
           message = "Server is down. Please contact administrator. Thank you.";
           model.addAttribute("service", service);
           sessionBean.SetMessage(message);
           return "layout";
    }
 

}  




String Encode(String value)
{
    var work = value.replace("%","%25");
    work = work.replace("$","%24");
    return work;
}


}
