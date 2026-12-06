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
import p20.e10insurance.e10insurance.Beans.PlanBean;
import p20.e10insurance.e10insurance.Beans.SessionBean;
import p20.e10insurance.e10insurance.Models.Planlist;
import p20.e10insurance.e10insurance.Models.PlanObject; 
  

@Controller
public class MaintainPlanController {
 
    //* Url Prefix 

    @Value("${E10UrlPrefix:notSet}")
    String urlPrefix; 
       

    private  SessionBean sessionBean;  

    private final EditBean editBean; 
 
    @SuppressWarnings("removal")
    private final RestTemplate restTemplate; 
 
    private final PlanBean planBean;
 
    private final PlanObject planObject;

    MaintainPlanController(Planlist planList,
        SessionBean sessionBean,
        EditBean editBean,
        @SuppressWarnings("removal") RestTemplate restTemplate,
        PlanBean planBean,
        PlanObject planObject)
    {  
        this.sessionBean = sessionBean;
        this.editBean = editBean;
        this.restTemplate = restTemplate;
        this.planBean = planBean;
        this.planObject = planObject;
    }
 
    @RequestMapping(value = "/planlist", method = RequestMethod.GET)
    public String setupPlanScreen(Model model, @ModelAttribute Planlist planlist)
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
        // delete screen puts messages here
        
        /* if(!planBean.isLoaded()) for plan list always reload */
         
        // this routine clears the list first.
        planBean.clearList();
        planBean.LoadPlans(); 
        
       
        if(sessionBean.arePlansLoaded())
        { 
            sessionBean.SetMessage("Plans not loaded.");
            sessionBean.SetRedirect("/error");
            return "layout";
        } 

        var listedPlans = planBean.getPlans();
        planlist.setPlans(listedPlans);  
 
        
        model.addAttribute("planlist", planlist);  

        // now show the plans  

        sessionBean.setScreen("/planlist");
        sessionBean.SetRedirect("/planlist");
        return "layout";
    }  
     
    
    @RequestMapping(value = "/planlist", method = RequestMethod.POST)
    public String processPlanList(Model model, @ModelAttribute Planlist planlist) 
    {   
        
        if(!sessionBean.isAdminSignedIn())
        {
           // shows must be signed in screen with
           // a button to return to start 
           // valid signin check  
           sessionBean.SetRedirect("/unauth");  
           return "layout";
        }   

        var action = planlist.getButtonAction(); 

        if(action.equals("edit"))
        {  
           // similar to history controller calling /adjustment
           sessionBean.setPlanName(planlist.getPlanName()); 
           return "redirect:/planupdate";
        } 

         if(action.equals("delx"))
        {  
             sessionBean.setPlanName(planlist.getPlanName()); 
             return "redirect:/plandelete";
             
             //sessionBean.SetMessage("not available");  
             //return "redirect:/planlist";

        }  

        // should not do this. 
        sessionBean.SetMessage("Can not process plan list.");
        sessionBean.SetRedirect("/error");
        return "layout";

    
    }



    @RequestMapping(value = "/planadd", method = RequestMethod.GET)
    public String planAddScreen(Model model, @ModelAttribute PlanObject plan)
    {   
        
        if(!sessionBean.isAdminSignedIn())
        {
           // shows must be signed in screen with
           // a button to return to start 
           // valid signin check  
           sessionBean.SetRedirect("/unauth");  
           return "layout";
        }  
        model.addAttribute("plan", plan);

        // now show the plans  

        sessionBean.setScreen("/planadd");
        sessionBean.SetRedirect("/planadd");
        return "layout";
    }

    
    @RequestMapping(value = "/planadd", method = RequestMethod.POST)
    public String processPlanAdd(Model model, @ModelAttribute PlanObject plan)
    {   
        
        if(!sessionBean.isAdminSignedIn())
        {
           // shows must be signed in screen with
           // a button to return to start 
           // valid signin check  
           sessionBean.SetRedirect("/unauth");  
           return "layout";
        }  

        String message = "";

        String planName = plan.getPlanName().trim();
        String description = plan.getPlanLiteral().trim();
        String percent = plan.getPercent().trim(); 
        String empty = ""; 

        model.addAttribute("plan", plan);

        if(planName.equals(empty))  
        {
            sessionBean.SetMessage("Please enter the new plan name.");
            return "layout";
        }

        if(description.equals(empty))  
        {
            sessionBean.SetMessage("Please enter the description.");
            return "layout";
        } if(percent.equals(empty))  

        {
            sessionBean.SetMessage("Please enter the percent.");
            return "layout";
        }

        
       if(!editBean.ValidData(planName, EditBean.dataFieldRequirements.name4))
       {
           sessionBean.SetMessage("Invalid Plan Name. Alphanumeric only.");
           return "layout";
       }

          
       if(!editBean.ValidData(description, EditBean.dataFieldRequirements.name4))
       {
           sessionBean.SetMessage("Invalid Plan Description. Alphanumeric only.");
           return "layout";
       }

       if(!editBean.ValidData(percent, EditBean.dataFieldRequirements.allnumeric))
       {
           sessionBean.SetMessage("Percent must be a whole number.");
           return "layout";
       }

       // percent range edit 

       Integer intPercent = Integer.parseInt(percent);
       if ( intPercent <= 0 || intPercent > 100)
       {
        sessionBean.SetMessage("Percent must be a whole number greater than zero less equal to 100.");
        return "layout";
       }

       // *----------------------------------------------
       //  check for existing plan 
       // *----------------------------------------------

       // edits good add the plan
       PlanObject existingPlanData = readPlan(planName);
       if(existingPlanData != null)
       {
          sessionBean.SetMessage("Plan already exists.");
          return "layout";
       }
 

       ResponseEntity<PlanObject> response = null;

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
           String url = prefix + "/addplan"; 
           
           HttpEntity<PlanObject> request = new HttpEntity<PlanObject>(plan, headers); 
           try
           {
               response = restTemplate.exchange(url,HttpMethod.POST,request,PlanObject.class);
               var error = response.getStatusCode() != HttpStatus.OK;
               if (error)
               {
                   //message = response.getBody();
                   //var code  = "Error in create customer status: " + response.getStatusCode() + 
                   //    "message: " + message;
                   model.addAttribute("plan", plan);
                   sessionBean.SetMessage(message);
                   return "layout";
               } 
               message = "Plan added successfully.";
               sessionBean.SetMessage(message);
               return "layout";
                
           }
           catch (Exception e)
           {
               // expiration
               message = "Bad Request.";
               model.addAttribute("plan", plan);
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
               model.addAttribute("plan", plan);
               sessionBean.SetMessage(message);
               return "layout";
           }
   
           // can not connect to server.
           message = "Server is down. Please contact administrator. Thank you.";
           model.addAttribute("plan", plan);
           sessionBean.SetMessage(message);
           return "layout";
    }
 
}

    private PlanObject readPlan(String PlanName)
    {
         // returns true or false if plan exists or not.
         
        // escape special characters .. 
       PlanName = Encode(PlanName);
        
       ResponseEntity<PlanObject> response = null;

       try
       {
           //*= = = = = = = call server to add custome and check results - - - -  
           String prefix = urlPrefix; 
           String url = prefix + "/readplan/" + PlanName;
           HttpEntity<PlanObject> request = new HttpEntity<>(planObject);
           try
           {
               response = restTemplate.exchange(url,HttpMethod.GET,request,PlanObject.class);
                
               var found = response.getStatusCode() == HttpStatus.OK;
               if (found)
               {
                  PlanObject po =  response.getBody();
                  return(po);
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
 

    @RequestMapping(value = "/planupdate", method = RequestMethod.GET)
    public String planUpdateScreen(Model model, @ModelAttribute PlanObject plan)
    {    
        if(!sessionBean.isAdminSignedIn())
        {
           // shows must be signed in screen with
           // a button to return to start 
           // valid signin check  
           sessionBean.SetRedirect("/unauth");  
           return "layout";
        }  
  
        String planName = sessionBean.getPlanName();
        PlanObject existingPlanData = readPlan(planName);   

        // trim plan literal field
        existingPlanData.setPlanLiteral(existingPlanData.getPlanLiteral());

        model.addAttribute("plan", existingPlanData);

        // now show the plans  

        sessionBean.setScreen("/planupdate");
        sessionBean.SetRedirect("/planupdate");
        return "layout";
    }

    @RequestMapping(value = "/planupdate", method = RequestMethod.POST)
    public String ProcessPlanUpdate(Model model, @ModelAttribute PlanObject plan)
    {   
        
        if(!sessionBean.isAdminSignedIn())
        {
           // shows must be signed in screen with
           // a button to return to start 
           // valid signin check  
           sessionBean.SetRedirect("/unauth");  
           return "layout";
        }  
 
        String description = plan.getPlanLiteral().trim();
        String percent = plan.getPercent().trim(); 
        String empty = "";

        model.addAttribute("plan", plan);

        if(description.equals(empty))  
        {
            sessionBean.SetMessage("Please enter the description.");
            return "layout";
        } if(percent.equals(empty))  

        {
            sessionBean.SetMessage("Please enter the percent.");
            return "layout";
        }

         

          
       if(!editBean.ValidData(description, EditBean.dataFieldRequirements.name4))
       {
           sessionBean.SetMessage("Invalid Plan Description. Alphanumeric only.");
           return "layout";
       }

       if(!editBean.ValidData(percent, EditBean.dataFieldRequirements.allnumeric))
       {
           sessionBean.SetMessage("Percent must be a whole number.");
           return "layout";
       }

       // percent range edit 

       Integer intPercent = Integer.parseInt(percent);
       if ( intPercent <= 0 || intPercent > 100)
       {
        sessionBean.SetMessage("Percent must be a whole number greater than zero less equal to 100.");
        return "layout";
       }

       // edits good add the plan

       String message = "";

       ResponseEntity<PlanObject> response = null;

       try
       {
           //*= = = = = = = call server to add custome and check results - - - -  
           String prefix = urlPrefix;
           String url = prefix + "/updateplan"; 
           HttpEntity<PlanObject> request = new HttpEntity<PlanObject>(plan); 
           try
           {
               response = restTemplate.exchange(url,HttpMethod.PUT,request,PlanObject.class);
               var error = response.getStatusCode() != HttpStatus.OK;
               if (error)
               {
                   //message = response.getBody();
                   //var code  = "Error in create customer status: " + response.getStatusCode() + 
                   //    "message: " + message; 
                   model.addAttribute("plan", plan);
                   sessionBean.SetMessage(message);
                   return "layout";
               } 
               message = "Plan updated successfully."; 
               sessionBean.SetMessage(message);
               return "redirect:/planlist";
           }
           catch (Exception e)
           {
               // expiration
               message = "Bad Request."; 
               model.addAttribute("plan", plan);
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
               model.addAttribute("plan", plan);
               sessionBean.SetMessage(message);
               return "layout";
           }
   
           // can not connect to server.
           message = "Server is down. Please contact administrator. Thank you.";
           model.addAttribute("plan", plan);
           sessionBean.SetMessage(message);
           return "layout";
    }
 
   } 

    @RequestMapping(value = "/plandelete", method = RequestMethod.GET)
    public String planDeleteScreen(Model model, @ModelAttribute PlanObject plan)
    {   
        
        if(!sessionBean.isAdminSignedIn())
        {
           // shows must be signed in screen with
           // a button to return to start 
           // valid signin check  
           sessionBean.SetRedirect("/unauth");  
           return "layout";
        }  

        
        String planName = sessionBean.getPlanName();
        plan = readPlan(planName); 

        model.addAttribute("plan", plan);

        
        sessionBean.SetMessage("Remove this plan ?");
        sessionBean.setConfirmPlanDelete("N");

        // now show the plans  

        sessionBean.setScreen("/plandelete");
        sessionBean.SetRedirect("/plandelete");
        return "layout";
    }

    
    @RequestMapping(value = "/plandelete", method = RequestMethod.POST)
    public String ProcessPlanDelete(Model model, @ModelAttribute PlanObject plan)
    {   
        
        if(!sessionBean.isAdminSignedIn())
        {
           // shows must be signed in screen with
           // a button to return to start 
           // valid signin check  
           sessionBean.SetRedirect("/unauth");  
           return "layout";
        }  

        String confirmed = sessionBean.getConfirmPlanDelete();
        if (confirmed == null || confirmed.equals("Y") == false)
        {
            sessionBean.setConfirmPlanDelete("Y");
            sessionBean.SetMessage("Click again to confirm delete");
            
            model.addAttribute("plan", plan);
            return "layout";
        } 
       

       // edits good add the plan

       String message = "";

       ResponseEntity<PlanObject> response = null;

       try
       {
           //*= = = = = = = call server to add custome and check results - - - -  
           String prefix = urlPrefix;
           String url = prefix + "/deleteplan"; 
           HttpEntity<PlanObject> request = new HttpEntity<PlanObject>(plan); 
           try
           {
               response = restTemplate.exchange(url,HttpMethod.DELETE,request,PlanObject.class);
               var error = response.getStatusCode() != HttpStatus.OK;
               if (error)
               {
                   //message = response.getBody();
                   //var code  = "Error in create customer status: " + response.getStatusCode() + 
                   //    "message: " + message;
                   model.addAttribute("plan", plan);
                   sessionBean.SetMessage(message);
                   return "layout";
               } 
               message = "Plan removed successfully."; 
               sessionBean.SetMessage(message);
               // transfer to plan list screen with message    
               return "redirect:/planlist";
           }
           catch (Exception e)
           {
               // expiration
               message = "Bad Request.";
               model.addAttribute("plan", plan);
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
               model.addAttribute("plan", plan);
               sessionBean.SetMessage(message);
               return "layout";
           }
   
           // can not connect to server.
           message = "Server is down. Please contact administrator. Thank you.";
           model.addAttribute("plan", plan);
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
