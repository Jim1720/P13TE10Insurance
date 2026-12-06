package p20.e10insurance.e10insurance.Controllers; 
 
import java.util.List;
 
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
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestTemplate; 

import p20.e10insurance.e10insurance.Beans.SessionBean;
import p20.e10insurance.e10insurance.Models.Customer;
import p20.e10insurance.e10insurance.PassedParameters.AdminParm;
import p20.e10insurance.e10insurance.Beans.ColorBean;
import p20.e10insurance.e10insurance.Beans.EditBean;
import p20.e10insurance.e10insurance.Beans.LightBean;

@Controller
public class AdminController {
 

    @Value("${E10UrlPrefix:notSet}")
    String urlPrefix; 
     
    @SuppressWarnings("removal")
    private final RestTemplate restTemplate;  
 
    private final SessionBean sessionBean;
 
    private final EditBean editBean; 
  
    private final LightBean lightBean;

    private final ColorBean colorBean;

    AdminController(@SuppressWarnings("removal") RestTemplate restTemplate,
        SessionBean sessionBean,
        EditBean editBean,
        LightBean lightBean,
        ColorBean colorBean
    ) 
    {
        this.restTemplate = restTemplate;
        this.sessionBean = sessionBean;
        this.editBean = editBean;
        this.lightBean = lightBean;
        this.colorBean = colorBean;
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

      
      
    @RequestMapping(value = "/admin", method = RequestMethod.GET)
    public String admSignin(Model model, 
            @RequestParam(required = false)  String message,
            @ModelAttribute AdminParm adminParm,
           @ModelAttribute Customer customer,
           @ModelAttribute("headerStyle") String headerStyle,
           @ModelAttribute("textStyle") String textStyle,
           @ModelAttribute("labelStyle") String labelStyle,
           @ModelAttribute("messageStyle") String messageStyle) 
    {   

        
        var user = sessionBean.getApplicationUser();
        if(user == "notverified") 
        { 
             sessionBean.SetRedirect("/notverified");
             sessionBean.setScreen("/notverified");
             return "layout";
        }   

         // support security fix
        headerStyle = lightBean.getHeaderStyle();
        textStyle = lightBean.getTextStyle();
        labelStyle = lightBean.getLabelStyle();
        messageStyle = lightBean.getMessageStyle();
        message = sessionBean.GetMessage();

        
       model.addAttribute("headerStyle",headerStyle);
       model.addAttribute("textStyle",textStyle);
       model.addAttribute("labelStyle",labelStyle);
       model.addAttribute("messageStyle",messageStyle);
       model.addAttribute("message",message);
       
        
        var defaultMessage = "Enter Administrator Id and Password to signin.."; 
        var noEditMessage = message == null || message.equals("");
        var useMessage = noEditMessage ? defaultMessage : message;
        sessionBean.SetMessage(useMessage);  
        
        sessionBean.setScreen("/admin");

        model.addAttribute("adminparm", adminParm);
        sessionBean.SetRedirect("/admin");

        SetLinkAndScreen(model, "/admin");

        return "layout";
    } 

    @RequestMapping(value = "/admin", method = RequestMethod.POST)  
    public String adminProcess(Model model, 
    @ModelAttribute AdminParm adminParm,
           @ModelAttribute Customer customer,
           @ModelAttribute("headerStyle") String headerStyle,
           @ModelAttribute("textStyle") String textStyle,
           @ModelAttribute("labelStyle") String labelStyle,
           @ModelAttribute("messageStyle") String messageStyle, 
           @ModelAttribute("message") String message)  
    {

         // support security fix
        headerStyle = lightBean.getHeaderStyle();
        textStyle = lightBean.getTextStyle();
        labelStyle = lightBean.getLabelStyle();
        messageStyle = lightBean.getMessageStyle();
        message = sessionBean.GetMessage();

        
       model.addAttribute("headerStyle",headerStyle);
       model.addAttribute("textStyle",textStyle);
       model.addAttribute("labelStyle",labelStyle);
       model.addAttribute("messageStyle",messageStyle);
       model.addAttribute("message",message);

        String adminId =   adminParm.getAdminid().trim();
        String adminPass = adminParm.getAdminpassword().trim();
        String empty = ""; 
        sessionBean.SetMessage("");

       if(adminId.equals(empty))  
       {
           sessionBean.SetMessageFirst("Please enter your Administration Id."); 
       } 
       
       if(adminPass.equals(empty))  
       {
           sessionBean.SetMessageFirst("Please enter your password.");  
       }   

        // - - - - security only allow valid symbols

        if(!editBean.ValidData(adminId, EditBean.dataFieldRequirements.name1))
        {
            sessionBean.SetMessageFirst("Invalid Admin Id. Alphanumeric only."); 
        }
 
        if(!editBean.ValidData(adminPass, EditBean.dataFieldRequirements.name4))
        {
            sessionBean.SetMessageFirst("Invalid Administration Password. Alphanumeric only."); 
        }

         

        var errors1 = sessionBean.GetMessage();
        if(!errors1.equals(""))
        {
            message = errors1;
            model.addAttribute("adminparm", adminParm);
            sessionBean.SetMessage(message);
            return "layout";
        }

          // valid credentials

         //*= = = = = = = call server to check valid credentials - - - -  
        String prefix = urlPrefix; 
        String url = prefix + "/adminsignin"; 
 
        ResponseEntity<String> response = null; 
        try
        {  
            // due to this being a get let's put parm in the header 
            // other parms in this app do updates! a get is done here.
             
            //var headers = new LinkedMultiValueMap<String,String>();  

            // header correction : 
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.TEXT_PLAIN);
            // end

            headers.set("E20Id",adminId);  
            headers.set("E20Pass",adminPass); 
            // - - - - - - -  - - - - - - - - - - - - - - - - - - - - -
             
            try 
            {
                HttpEntity<String> request = new HttpEntity<String>("hello", headers);  
                response = restTemplate.exchange(url,HttpMethod.GET, request ,String.class);
                
                // not found means did not match or missing....
                // ok means matched 
                if(response.getStatusCode() != HttpStatus.OK)
                {
                    // not found goes to eception below this is bad status.
                    message = "Bad status returned " + response.getStatusCode().toString();
                    model.addAttribute("adminparm", adminParm);
                    sessionBean.SetMessage(message);
                    return "layout";
                } 
            }
            catch (Exception e)
            {
                // expiration 
                message = "Invalid Administrator Credentials.";
                model.addAttribute("adminparm", adminParm);
                sessionBean.SetMessage(message);
                return "layout";
            }
        }
        catch(HttpClientErrorException e)
        {
            message = "Invalid Administrator Credentials";
            model.addAttribute("adminparm", adminParm);
            sessionBean.SetMessage(message);
            return "layout";
        }
        catch(Exception e)
        {

            if(response == null)
            {
                 // can not connect to server.
                message = "Server is unavailable - contact Administrator. condition:null";
                model.addAttribute("adminparm", adminParm);
                sessionBean.SetMessage(message);
                return "layout";
            }

            // can not connect to server.
            message = "Server is down. Please contact administrator. Thank you.";
            model.addAttribute("adminparm", adminParm);
            sessionBean.SetMessage(message);
            return "layout";

        }       

        //* == = = = = = = = = = = = = = = = = = = == = = = = == = = = = = = =
         if(response.getStatusCode() != HttpStatus.OK)
         {
             var stringCode = response.getStatusCode().toString();
             message = "Bad status code from server: " +  stringCode;
             model.addAttribute("adminparm", adminParm);
             sessionBean.SetMessage(message);
             return "layout";
         }
        

         // no errors - set signed in flag and redirect to /adminaction link 

         // check for admid or password errors 
         //if(response.getStatusCode() == HttpStatus.OK) 
        // {
             message = response.getBody();
             if( message.indexOf("Error:") > -1)
             {
                message = message.substring(5);
                model.addAttribute("adminparm", adminParm);
                sessionBean.SetMessage(message);
                return "layout";
             } 
       //  }

         String authLevel = "limited";
        // if(response.getStatusCode() == HttpStatus.OK)
       //  {
            // get auth level 
            authLevel = response.getBody().toString();
            sessionBean.setAdminAuthLevel(authLevel);

        // }

         // set adm authorization level

         // 'register' and 'signin' store token. 
         var headers2 = response.getHeaders();
         List<String> item = headers2.get("E20Token");
         String token = "";
         try {

             token =  item.get(0);

         }
         catch(Exception e)
         {
             // todo : change to error screen
            return "redirect:/error";
         }
         if(token != null && !token.equals(""))
         { 
             sessionBean.setToken(token);
         }
  
       // set adm signed in flag.
       sessionBean.setAdminSignedIn(true);   
       
       // redirect to external link that will
       // call Adminaction Controller
       return "redirect:/adminaction";
    } 

}
