package p20.e10insurance.e10insurance.Controllers;
 
  
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model; 
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.client.RestTemplate;

import org.springframework.http.HttpHeaders;

import org.springframework.http.MediaType;

import p20.e10insurance.e10insurance.Beans.ColorBean;
import p20.e10insurance.e10insurance.Beans.CustomerBean;
import p20.e10insurance.e10insurance.Beans.LightBean;
import p20.e10insurance.e10insurance.Beans.PlanBean;
import p20.e10insurance.e10insurance.Beans.SessionBean;
import p20.e10insurance.e10insurance.Models.PlanSelect; 
import p20.e10insurance.e10insurance.PassedParameters.PlanData;

@Controller
public class PlanController {

    @Value("${E10UrlPrefix:notSet}")
    String urlPrefix;
     
    private final SessionBean sessionBean;  
 
    private final PlanBean planBean; 
     
    @SuppressWarnings("removal")
    private final RestTemplate restTemplate;
  

    private final PlanData planData;
 
    private final CustomerBean customerBean;

    private final LightBean lightBean;

    private final ColorBean colorBean;

   public PlanController(SessionBean sessionBean,
          PlanBean planBean,
          @SuppressWarnings("removal")   RestTemplate restTemplate, 
          PlanData planData,
          ColorBean colorBean,
          LightBean lightBean,
          CustomerBean customerBean)
   
   {
        this.sessionBean = sessionBean;
        this.planBean = planBean;
        this.restTemplate = restTemplate; 
        this.planData = planData;
        this.customerBean = customerBean;
        this.colorBean = colorBean;
        this.lightBean = lightBean;
   }

   
     
    public void SetLinkAndScreen(Model model, String redirect) {

         // sets common header vlaues

         /* pass screen name in redirect so layout.htm can select screen */

   /* links */

        Boolean signedIn = sessionBean.GetSignedIn();
        Boolean signedOut = (signedIn) ? false : true;

        String navbarClass = lightBean.getNavbarClass();
        String navClass = lightBean.getNavClass(); 
        String optionalStyle = lightBean.getOptionalStyle("navajowhite","dodgerblue");
    
        /* interbean dependencies are null temp bypass */
        
        Boolean showStyleLink = colorBean.showStyleLink();
        String styleLink = colorBean.getStyleLink();
        Boolean showColorLink = colorBean.showColorLink();
        String colorLink = colorBean.getColorLink();
        String custId = sessionBean.getCustId();
        String customerName = sessionBean.GetCustomerName(); 
        
        model.addAttribute("signedIn",signedIn);
        model.addAttribute("signedOut", signedOut);
        model.addAttribute("navbarClass",navbarClass);
        model.addAttribute("navClass",navClass);
        model.addAttribute("optionalStyle", optionalStyle); 
        model.addAttribute("showStyleLink",showStyleLink); 
        model.addAttribute("styleLink", styleLink);
        model.addAttribute("showColorLink",showColorLink); 
        model.addAttribute("colorLink", colorLink);
        model.addAttribute("custId",custId);
        model.addAttribute("custName",customerName);

        model.addAttribute("redirect",redirect);
        
     

    }

    
    @RequestMapping(value = "/plan", method = RequestMethod.GET)
    public String setupPlanScreen(Model model, @ModelAttribute PlanSelect planSelect)
    {  
        // load and show plans.

        if(!sessionBean.GetSignedIn())
        {
            // shows must be signed in screen with
            // a button to return to start 
            // valid signin check  
            sessionBean.SetRedirect("/unauth");  
            SetLinkAndScreen(model, "/unauth");
            return "layout";
        }

        String headerStyle = lightBean.getHeaderStyle();
        model.addAttribute("headerStyle",headerStyle);
        String literalStyle = lightBean.getLiteralStyle();
        model.addAttribute("literalStyle",literalStyle); 
        String messageStyle = lightBean.getMessageStyle();
        model.addAttribute("messageStyle",messageStyle);


        SetLinkAndScreen(model, "/plan");

        var off = "";
        sessionBean.SetMessage(off);
        
        if(!planBean.isLoaded())
        {
             planBean.LoadPlans(); 
        }
       
        if(sessionBean.arePlansLoaded())
        { 
            sessionBean.SetMessage("Plans not loaded.");
            sessionBean.SetRedirect("/error");
            SetLinkAndScreen(model, "/error");
            return "layout";
        } 

        var listedPlans = planBean.getPlans();
        planSelect.setPlans(listedPlans); 

        
        sessionBean.setScreen("/plan"); // for lightswitch
        
        model.addAttribute("planSelect", planSelect);

        model.addAttribute("message","");

        // now show the plans 
        sessionBean.SetRedirect("/plan");
        return "layout";
    }

    @RequestMapping(value = "/plan", method = RequestMethod.POST)  
    public String ProcessPlanScreen(Model model, @ModelAttribute PlanSelect planSelect) 
    {

            SetLinkAndScreen(model, "/plan");

            String headerStyle = lightBean.getHeaderStyle();
            model.addAttribute("headerStyle",headerStyle);
            String literalStyle = lightBean.getLiteralStyle();
            model.addAttribute("literalStyle",literalStyle);

            String messageStyle = lightBean.getMessageStyle();
            model.addAttribute("messageStyle",messageStyle);
        
            // store selected plan in the customer table.

            // what customer?
            var custId = sessionBean.getCustId().trim();

            // which plan?
            var plan = planSelect.getSelectedPlan().trim();

            // set up PlanData.
            planData.setcustId(custId);
            planData.setCustPlan(plan);

            // now update customer table.

            //*= = = = = = = call server to update plan in customer table  - - - -  
            String prefix = urlPrefix;
            String url = prefix + "/setplan";
            
             // plan token - - - - - - - - - - - - - - - - - - - - - 
             var token = sessionBean.getToken();
             //var headers = new LinkedMultiValueMap<String,String>();  
             
            // header correction : 
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.TEXT_PLAIN);
            // end
             headers.set("E20Token",token); 
             HttpEntity<PlanData> request = new HttpEntity<PlanData>(planData, headers);  
            // - - - - - - - - - - - - - - - - - - - - - - - -  
            try
            {
                ResponseEntity<String> response = restTemplate.exchange(url,HttpMethod.PUT,request,String.class);
                var error = response.getStatusCode() != HttpStatus.OK;
                if (error)
                {
                    var message = "could not update plan status: " + response.getStatusCode();
                    model.addAttribute("PlanSelect", planSelect);
                    sessionBean.SetMessage(message);
                    model.addAttribute("message",message);
                    return "layout";
                } 
            }
            catch(Exception e)
            {
                var message = "Bad Request - Possible Timeout";
                model.addAttribute("PlanSelect", planSelect);
                sessionBean.SetMessage(message);
                model.addAttribute("message",message);
                return "layout";

            }
            //* == = = = = = = = = = = = = = = = = = = == = = = = == = = = = = = =
            
            // update customerBean in working in core copy.
            customerBean.setCustPlan(plan);

            // message customer and return to menu.
            sessionBean.SetMessage("Plan successfully updated."); 
            sessionBean.SetRedirect("/menu"); 

            model.addAttribute("message", "Plan successfully updated.");

            //* important  */
            //note: make sure claim and update add the menu attributes when returning to
            // menu

            SetLinkAndScreen(model, "/menu");

            return "layout";
    }
    
}
