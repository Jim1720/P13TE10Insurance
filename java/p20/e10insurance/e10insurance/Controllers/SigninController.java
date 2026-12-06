package p20.e10insurance.e10insurance.Controllers;
 
import java.util.Arrays;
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
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestTemplate;

import p20.e10insurance.e10insurance.Beans.SessionBean; 
import p20.e10insurance.e10insurance.Models.Customer;
import p20.e10insurance.e10insurance.Models.Signin;
import p20.e10insurance.e10insurance.Beans.ColorBean;
import p20.e10insurance.e10insurance.Beans.CustomerBean;
import p20.e10insurance.e10insurance.Beans.EditBean;
import p20.e10insurance.e10insurance.Beans.LightBean;


@Controller
public class SigninController { 
     

    @Value("${E10UrlPrefix:notSet}")
    String urlPrefix;
     
    private final SessionBean sessionBean;
 
    private final EditBean editBean; 
     
    @SuppressWarnings("removal")
    private final RestTemplate restTemplate;
 
    private final CustomerBean customerBean;
  
 
    private final LightBean lightBean;

    private final ColorBean colorBean;

    SigninController(SessionBean sessionBean,
                     ColorBean colorBean,
                     EditBean editBean,
                     @SuppressWarnings("removal")  RestTemplate restTemplate,
                     CustomerBean customerBean, 
                     LightBean lightBean)
     {

          this.sessionBean = sessionBean;
          this.editBean = editBean;
          this.restTemplate = restTemplate;
          this.customerBean = customerBean; 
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

   
   
 
    
    @RequestMapping(value = "/signin", method = RequestMethod.GET)
    public String signin(Model m, @ModelAttribute Signin signin,
           @ModelAttribute("headerStyle") String headerStyle,
           @ModelAttribute("textStyle") String textStyle,
           @ModelAttribute("labelStyle") String labelStyle,
           @ModelAttribute("messageStyle") String messageStyle, 
           @ModelAttribute("message") String message
    ) 
    {   

        
        var user = sessionBean.getApplicationUser();
        //if (user == "goldfish")
        if(user == "notverified") 
        { 
             sessionBean.SetRedirect("/notverified");
             sessionBean.setScreen("/notverified");
             return "layout";
        }
            


        m.addAttribute("signin", signin); 
        sessionBean.SetMessage("Enter Customer Id and Password to signin..");
        sessionBean.SetRedirect("/signin");
        sessionBean.setScreen("/signin");

         // support security fix
        headerStyle = lightBean.getHeaderStyle();
        textStyle = lightBean.getTextStyle();
        labelStyle = lightBean.getLabelStyle();
        messageStyle = lightBean.getMessageStyle();
        message = sessionBean.GetMessage();

        m.addAttribute("headerStyle",headerStyle);
        m.addAttribute("textStyle",textStyle);
        m.addAttribute("labelStyle",labelStyle);
        m.addAttribute("messageStyle",messageStyle);

        // if user selected a customer id put it in the customer id field
        String userSelectedCustomerId = sessionBean.getSelectedUserCustId();
        String userSelectedCustomerName = sessionBean.getSelectedUserCustName();
        if(userSelectedCustomerId.equals("") == false)
        {
            // insert in the custome id field
            signin.setCustid(userSelectedCustomerId);
            // display field - put customer name there - in message 
            message = "Sign in for customer : " + userSelectedCustomerName + " ready ";
        } 
        
        m.addAttribute("message",message);

       SetLinkAndScreen(m, "/signin");

        return "layout";
    }

    @RequestMapping(value = "/signin", method = RequestMethod.POST)  
    public String SigninProcess(Model model, @ModelAttribute Signin signin, 
           @ModelAttribute("headerStyle") String headerStyle,
           @ModelAttribute("textStyle") String textStyle,
           @ModelAttribute("labelStyle") String labelStyle,
           @ModelAttribute("messageStyle") String messageStyle, 
           @ModelAttribute("message") String message
    ) 
    {
        String custId = signin.getCustid().trim();
        String custPass = signin.getCustpass().trim();  
        String empty = "";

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

          SetLinkAndScreen(model, "/signin");

       if(custId.equals(empty))  
       {
           sessionBean.SetMessage("Please enter your Customer Identification Number");
           model.addAttribute("message","Please enter your Customer Identification Number");
           return "layout";
       }  
       
       if(custPass.equals(empty))  
       {
           sessionBean.SetMessage("Please enter your password.");
           model.addAttribute("message","Please enter your password.");
           return "layout";
       }   

       if(!editBean.ValidData(custId, EditBean.dataFieldRequirements.name1))
       {
           sessionBean.SetMessage("Invalid Customer Id. Alphanumeric only.");
           model.addAttribute("Invalid Customer Id. Alphanumeric only.");
           return "layout";
       }

       if(!editBean.ValidData(custPass, EditBean.dataFieldRequirements.name1))
       {
           sessionBean.SetMessage("Invalid Customer Password. Alphanumeric only.");
           model.addAttribute("message","Invalid Customer Password. Alphanumeric only.");
           return "layout";
       }

         // Passed edits - now find the customer.

        //*= = = = = = = call server to add custome and check results - - - -  
        String prefix = urlPrefix; 
        String url = prefix + "/signin/" + custId; 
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
                message = "Unable to process signin code is: " + response.getStatusCode();
                model.addAttribute("Signin", signin);
                sessionBean.SetMessage(message);
                model.addAttribute("message",message);
                return "layout";
            } 
        }
        catch(HttpClientErrorException e)
        {
            message = "Customer not found.";
            model.addAttribute("Signin", signin);
            sessionBean.SetMessage(message);
            model.addAttribute("message",message);
            return "layout";
        }
        catch(Exception e)
        {

            if(response == null)
            {
                 // can not connect to server.
                var message1 = "Server is unavailable - contact Administrator. condition:null"; 

                 
                System.out.println("(1) Signin routine has encountered exception...");
                System.out.println(e);
                e.printStackTrace();
                String m = e.getMessage();
                System.out.println(m); 

                model.addAttribute("Signin", signin);
                sessionBean.SetMessage(message1);
                model.addAttribute("message",message);
                return "layout";
            }

            
            System.out.println("(2) Signin routine has encountered issue...");
            System.out.println(e);
            e.printStackTrace();
            String m = e.getMessage();
            System.out.println(m); 

            // can not connect to server.
            message = "Server is down. Please contact administrator. Thank you.";
            model.addAttribute("Signin", signin);
            sessionBean.SetMessage(message);
            model.addAttribute("message",message);
            return "layout";

        }  
        
        

        //* == = = = = = = = = = = = = = = = = = = == = = = = == = = = = = = =

        // - success show first and last name on links and show menu.
        Customer customer  = response.getBody(); 
        if(customer.getCustId() == null)
        {
            var message1 = "Null response or server down. PLease contact administrators. condition null 2";
            model.addAttribute("Signin", signin);
            sessionBean.SetMessage(message1);
            model.addAttribute("message",message);
            return "layout";
        } 

        //* copy for update screen - internal copy 
        //* avoids database read on the update screen
       
        customerBean.setCustid(customer.getCustId().trim());  
        customerBean.setCustpassword(customer.getCustPassword().trim());
        customerBean.setCustfirst(customer.getCustFirst().trim());
        customerBean.setCustlast(customer.getCustLast().trim());

        customerBean.setCustphone(customer.getCustPhone().trim());
        customerBean.setCustemail(customer.getCustEmail().trim());

        customerBean.setCustmiddle(customer.getCustMiddle().trim());
        customerBean.setCustbirthdate(customer.getCustBirthDate().trim());
        customerBean.setCustgender(customer.getCustGender().trim());

        customerBean.setCustaddr1(customer.getCustAddr1().trim());
        customerBean.setCustaddr2(customer.getCustAddr2().trim());

        customerBean.setCustcity(customer.getCustCity().trim());
        customerBean.setCuststate(customer.getCustState().trim());
        customerBean.setCustzip(customer.getCustZip().trim());

        customerBean.setCustPlan(customer.getCustPlan());

        // claim count
        customerBean.setClaimCount(customer.getClaimCount());

        // unused
        customerBean.setCustconfirm("");
        customerBean.setCustpromo("");

        customerBean.setAddUser(customer.getAddUser());
        customerBean.setAddUserTime(customer.getAddUserTime());
        customerBean.setAddApp(customer.getAddApp());

        // 'register' and 'signin' store token.  
        var headers2 = response.getHeaders();
        List<String> item = headers2.get("E20Token");
        String token =  item.get(0);
        if(token != null && !token.equals(""))
        { 
            sessionBean.setToken(token);
        }

        // redundant added cust bean later but keep.
        sessionBean.SetCustomerNames(customer.getCustFirst(), customer.getCustLast());
        custId = custId.trim();
        sessionBean.setCustId(custId);
        sessionBean.SetMessage("Customer successfully signed in.");
        sessionBean.SetSignedIn(true); 
        sessionBean.SetRedirect("/menu");   

        // Note: all screens returning to menu must use this logic
        // to setup the menu screen.
        
        message = sessionBean.GetMessage();
        messageStyle = lightBean.getMessageStyle();
        headerStyle = lightBean.getHeaderStyle();
        model.addAttribute("message",message);
        model.addAttribute("messageStyle",messageStyle);
        model.addAttribute("headerStyle",headerStyle); 
        
        SetLinkAndScreen(model, "/menu");
        return "layout";
    }

 

}
