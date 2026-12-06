package p20.e10insurance.e10insurance.Controllers;
 
import java.util.Arrays;
  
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
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestTemplate;

import p20.e10insurance.e10insurance.Beans.ColorBean;
import p20.e10insurance.e10insurance.Beans.EditBean;
import p20.e10insurance.e10insurance.Beans.LightBean;
import p20.e10insurance.e10insurance.Beans.SessionBean;
import p20.e10insurance.e10insurance.Models.AdminAction;
import p20.e10insurance.e10insurance.Models.Customer;
import p20.e10insurance.e10insurance.PassedParameters.ResetPassword; 
import p20.e10insurance.e10insurance.PassedParameters.ResetCustomer; 
import org.springframework.http.HttpHeaders; 
import org.springframework.http.MediaType;
 
@Controller
public class AdminActionController 
{   
    @Value("${E10UrlPrefix:notSet}")
    String urlPrefix;
 
    @SuppressWarnings("removal")
    private final  RestTemplate restTemplate;
 
    private final SessionBean sessionBean;
 
    private final EditBean editBean;
  
    // fileds are modifled below :
    private  ResetPassword resetPassword;
 
    private  ResetCustomer resetCustomer;

    private LightBean lightBean;

    private ColorBean colorBean;
 
    //private final AssignClaimInstructions assignClaimInstructions;
 
   AdminActionController(@SuppressWarnings("removal")    RestTemplate restTemplate,
    SessionBean sessionBean,
    LightBean lightBean,
    ColorBean colorBean,
    EditBean editBean, 
    ResetPassword resetPassword,
    ResetCustomer resetCustomer) 
    {
        this.restTemplate = restTemplate;
        this.sessionBean = sessionBean;
        this.editBean = editBean; 
        this.lightBean = lightBean;
        this.colorBean = colorBean;
        this.resetPassword = resetPassword;
        this.resetCustomer = resetCustomer; 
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

   

    @RequestMapping(value = "/adminaction", method = RequestMethod.GET )
    public String ShowAdminActions(Model model, @ModelAttribute AdminAction adminaction)
    {


        SetLinkAndScreen(model, "/adminaction");

        String labelStyle = lightBean.getLabelStyle();
        String textStyle = lightBean.getTextStyle();
        String messageStyle = lightBean.getMessageStyle();
        String message = "";

        model.addAttribute("labelStyle",labelStyle);
        model.addAttribute("textStyle",textStyle);
        model.addAttribute("messageStyle",messageStyle);
        model.addAttribute("message",message);

        // show limited screen if needed
        String authLevel = sessionBean.getAdminAuthLevel();

            if (authLevel.equals("AuthLevel:limited"))
            { 
            // this screen only has plan and 
            // service maintenance activities listed.
            // and posts back to action process below with
            // only the maintenance actions possible.
            
            model.addAttribute("adminaction", adminaction); 
            sessionBean.setScreen("/adminlimited");
            sessionBean.SetRedirect("/adminlimited"); 
            SetLinkAndScreen(model, "/adminlimited"); 
            return "layout";
        }


        model.addAttribute("adminaction", adminaction); 
        sessionBean.setScreen("/adminaction");
        sessionBean.SetRedirect("/adminaction"); 
        return "layout";
    }

    @RequestMapping(value = "/adminaction", method = RequestMethod.POST)  
    public String ActionProcess(Model model, @ModelAttribute AdminAction adminaction) 
    { 
 
        SetLinkAndScreen(model, "/adminaction");
        
        if(!sessionBean.isAdminSignedIn())
        {
           // shows must be signed in screen with
           // a button to return to start 
           // valid signin check  
           sessionBean.SetRedirect("/unauth");  
           return "layout";
        }  
       

        String Action = adminaction.getButtonAction();
        String message = "";
        String all = "*";

        
        if(Action.equals("customerList"))
        {

            
            var construct = false;

            if (construct == true)
                return "redirect:/construction";  
            // show customer list screen
            sessionBean.setCustomerListCustId(all); 
            sessionBean.SetMessage(""); 
            return "redirect:/listcustomers";  

        }

        if(Action.equals("customerSearch"))
        {
            // move in version to fix dates
            // list cust screen under construction

            var construct = false;

            if (construct == true)
                return "redirect:/construction";  

            // if user enters specific customer id check for existence
            // here and emit error message if does not exist for now
            // set to default: all = space

            /* customer existence check  */
            var blank = ""; 
            var custId = adminaction.getCurrentCustomer();
            if(custId.equals(blank))
            {
                // invalid : must enter a customer Id here
                sessionBean.SetMessage("Please enter a Customer Id"); 
                return "redirect:/adminaction";  
            }
            
            /* fix this /customer does not exist its an update url only
             * add custread to e20 to do this.
             */
            
            var customerExists = DoesCustomerExist(custId);
            if (customerExists == false)
            {
                sessionBean.SetMessage("Customer not found"); 
                return "redirect:/adminaction";  
            } 
            
            sessionBean.setCustomerListCustId(custId);

            sessionBean.SetMessage(""); 
            return "redirect:/listcustomers";  
        }

        switch(Action)
        { 
            case "resetpassword":
                 message =  ResetPassword(adminaction);
                 break;
            case "resetcustomer": 
                 message =  ResetCustomer(adminaction);
                 break; 
        }

        if(Action.equals("planlist"))
        { 
            sessionBean.SetMessage(""); 
            return "redirect:/planlist";  
        }

        if(Action.equals("servicelist"))
        {
            sessionBean.SetMessage(""); 
            return "redirect:/servicelist";  
        }
            
          
         sessionBean.SetMessage(message); 
         var succeeded = message.contains("Success");
         if(!succeeded)
         {
               model.addAttribute("adminaction", adminaction);  // keep values on screen
               return "layout";
         }
         else
         {

             // clear screen 
             return "redirect:/adminaction"; 

         }
       
    } 

    private boolean DoesCustomerExist(String custId) 
    {
           //*= = = = = = = call server to add custome and check results - - - -  
           String prefix = urlPrefix; 
           String url = prefix + "/lookupCustomer/" + custId; 
           HttpHeaders headers1 = new HttpHeaders();
           headers1.setAccept(Arrays.asList(MediaType.APPLICATION_JSON));
           HttpEntity <String> entity = new HttpEntity<String>(headers1);
           ResponseEntity<Customer> response = null;
   
   
           try
           { 
   
               response = restTemplate.exchange(url,HttpMethod.GET,entity,Customer.class);
               var error = response.getStatusCode() != HttpStatus.FOUND;
               if (error)
               {
                   return false;
               } 
           }
           catch(HttpClientErrorException e)
           {
              return  false;
           }
           catch(Exception e)
           {
   
               if(response == null)
               {
                    return false;
               }
   
               return false;
   
           }  
           
           return true;
   
    }

   
    private String ResetPassword(AdminAction adminaction)
    {

        // custId newPassword NewPassword2

        var custId = adminaction.getCurrentCustomer();
        var pass = adminaction.getNewPassword();
        var pass2 = adminaction.getNewConfirmPassword();
        var empty = "";

        if(custId.equals(empty))  
        { 
            return "Enter customer id.";
        }  
        
        if(pass.equals(empty))  
        { 
            return "missing password";
        }   

        if(pass2.equals(empty))  
        { 

            return "missing confirm password";
        }   
 
        // - - - - security only allow valid symbols
 
        if(!editBean.ValidData(custId, EditBean.dataFieldRequirements.name1))
        {
             return "customer id must be alpha numeric";
        }
 
        if(!editBean.ValidData(pass, EditBean.dataFieldRequirements.passadminactions))
        {
            return "invalid passsword"; 
        }

        if(!editBean.ValidData(pass2, EditBean.dataFieldRequirements.passadminactions))
        { 
            return "invalid confirm password"; 
        }
         
        if(!pass.equals(pass2))
        { 
            return "confirmation password does not match password";
        }

        var message = ResetPasswordOperation(adminaction);

        return  message;
    }

    private String ResetCustomer(AdminAction adminaction)
    {

         // new currCustId custId newCustId2

         var custId = adminaction.getCurrentCustomer();
         var newCust = adminaction.getNewCustomer();
         var newCust2 = adminaction.getNewConfirmCustomer(); 
         var empty = "";
 
         if(custId.equals(empty))  
         { 
             return "Enter customer id.";
         }   
         
         if(newCust.equals(empty))  
         { 
             return "Enter new customer id.";
         }  

         if(newCust2.equals(empty))  
         { 
             return "Enter new customer id confirm.";
         }  

         if(!editBean.ValidData(custId, EditBean.dataFieldRequirements.name1))
         {
              return "current customer id must be alpha numeric";
         }

         if(!editBean.ValidData(newCust, EditBean.dataFieldRequirements.name1))
         {
              return "new customer id must be alpha numeric";
         }

         if(!editBean.ValidData(newCust2, EditBean.dataFieldRequirements.name1))
         {
              return "confirmation customer id must be alpha numeric";
         }

         if(!newCust.equals(newCust2))
         { 
             return "confirmation new customer id  does not match new customer id";
         }
          
         var message = ResetCustomerOperation(adminaction);

         
         var goodResult = "Successfully";
         if (message.indexOf(goodResult) > -1)
         {
            // clear fields
            adminaction.setCurrentCustomer("");
            adminaction.setNewPassword("");
            adminaction.setNewConfirmPassword("");
            adminaction.setNewCustomer("");
            adminaction.setNewConfirmCustomer("");
         }
         
         return message;
    }


    public String ResetPasswordOperation(AdminAction action)
    {
         //*= = = = = = = call server to add custome and check results - - - -  
         String prefix = urlPrefix;
         String url = prefix + "/resetpassword";

         var custId = action.getCurrentCustomer(); 
         var newPassword = action.getNewPassword(); 

         resetPassword.setCustId(custId); 
         resetPassword.setNewPassword(newPassword); 
         String adminUserId = sessionBean.getApplicationUser();
         resetPassword.setAdminUserId(adminUserId);
         resetPassword.setApp(("E10"));
         
         try {

        // reset password  token - - - - - - - - - - - - - - - - - - - - - 
         var token = sessionBean.getToken();
         
         // header correction : 
         HttpHeaders headers = new HttpHeaders();
         headers.setContentType(MediaType.TEXT_PLAIN);
            // end
         //var headers = new LinkedMultiValueMap<String,String>();  
         headers.set("E20Token",token); 

         HttpEntity<ResetPassword> request = new HttpEntity<ResetPassword>(resetPassword, headers);  
         // - - - - - - - - - - - - - - - - - - - - - - - -  

         ResponseEntity<ResetPassword> response;

         try
         {  
            response = restTemplate.exchange(url,HttpMethod.PUT,request,ResetPassword.class);
         
            if(response.getStatusCode() != HttpStatus.OK)
            {
                return "bad status code: " + response.getStatusCode().toString();
            } 

        } catch(Exception e)
        {
             // tijeb tune iyt
             return "Bad Request - Possible Timeout.";
        }


         resetPassword = response.getBody();
         if(resetPassword.isEditError())
         {
             return resetPassword.getMessage();
         }
         else
         {
             
             return "Password Reset Successfully.";
         }



         } catch(Exception e)
         {
             return "Password Reset Failed: " + e.getMessage();
         }
         //* == = = = = = = = = = = = = = = = = = = == = = = = == = = = = = = =
     
          
    }

    public String ResetCustomerOperation(AdminAction adminaction)
    {
         //*= = = = = = = call server to add custome and check results - - - -  
         String prefix = urlPrefix;
         String url = prefix + "/resetcustomer";

         // pass old and new customer id's the api may return a old id customer = not found edit.

         var newCustId = adminaction.getNewCustomer();
         var curCustId = adminaction.getCurrentCustomer();

         resetCustomer.setNewCustId(newCustId);
         resetCustomer.setCurCustId(curCustId);
         resetCustomer.setAdminUserId(sessionBean.getApplicationUser());
         resetCustomer.setApp(("E10"));
         
         try 
         { 
                  // update token - - - - - - - - - - - - - - - - - - - - - 
            var token = sessionBean.getToken();
            
            // header correction : 
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.TEXT_PLAIN);
            // end
           // var headers = new LinkedMultiValueMap<String,String>();  
            headers.set("E20Token",token); 
            HttpEntity<ResetCustomer> request = new HttpEntity<ResetCustomer>(resetCustomer, headers); 
            // - - - - - - - - - - - - - - - - - - - - - - - -   

            ResponseEntity<ResetCustomer> response;
            try
            { 
                response = restTemplate.exchange(url,HttpMethod.PUT,request,ResetCustomer.class);
                if(response.getStatusCode() != HttpStatus.OK)
                {
                    return "bad status code: " + response.getStatusCode().toString();
                } 
            }
            catch(Exception e)
            {
                return "Bad Request or Timeout";
            }

            resetCustomer = response.getBody();
            if(resetCustomer.isEditError())
            {
                return resetCustomer.getMessage();
            }
            else
            {
                String message = "";
                message = "Customer Reset Successfully.";

                /* parking  
                String assignmentResult = AssignClaimsToNewCustomer(curCustId, newCustId);
                if (assignmentResult.equals("ok") == false)
                {
                    message = assignmentResult;
                }
                end parking */
                
                return message;
            } 
         }
         catch(Exception e)
         {
                var message = "Reset Failed exceptional message is: " + e.getMessage();
                return message;

         } 
         //* == = = = = = = = = = = = = = = = = = = == = = = = == = = = = = = =
     
    }

    /* parking  
    private String AssignClaimsToNewCustomer(String currentCustomerId, String newCustomerId)
    {

          //*= = = = = = = call server reassign claims check results - - - -  
          String prefix = urlPrefix;
          String url = prefix + "/assignclaimstocustomer";

          assignClaimInstructions.setCurrentCustomerId(currentCustomerId);
          assignClaimInstructions.setNewCustomerId(newCustomerId); 
             
         try 
         { 
                  // update token - - - - - - - - - - - - - - - - - - - - - 
            var token = sessionBean.getToken();
            var headers = new LinkedMultiValueMap<String,String>();  
            headers.set("E20Token",token); 
            HttpEntity<AssignClaimInstructions> request = 
                     new HttpEntity<AssignClaimInstructions>(assignClaimInstructions, headers); 
            // - - - - - - - - - - - - - - - - - - - - - - - -   

            ResponseEntity<AssignClaimInstructions> response;
            try
            { 
                response = restTemplate.exchange(url,HttpMethod.PUT,request,AssignClaimInstructions.class);
                if(response.getStatusCode() != HttpStatus.OK)
                {
                    return "claims assignment : bad status code: " + response.getStatusCode().toString();
                } 
            }
            catch(Exception e)
            {
                return "Bad Request or Timeout on claims assignment";
            } 
 
            return "ok";
            
         }
         catch(Exception e)
         {
                var message = "Reset Failed exceptional message is: " + e.getMessage();
                return message;

         } 



    }
    end parking */
    

}
