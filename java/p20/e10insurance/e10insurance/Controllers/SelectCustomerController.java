package p20.e10insurance.e10insurance.Controllers;
 

import java.util.ArrayList;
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
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestTemplate;

import p20.e10insurance.e10insurance.Beans.ColorBean; 
import p20.e10insurance.e10insurance.Beans.EditBean;
import p20.e10insurance.e10insurance.Beans.LightBean;
import p20.e10insurance.e10insurance.Beans.SessionBean;
import p20.e10insurance.e10insurance.Models.Customer;
import p20.e10insurance.e10insurance.Models.CustomerDataItem;
import p20.e10insurance.e10insurance.Models.CustomerSelect; 
import p20.e10insurance.e10insurance.Models.Signin; 

@Controller 
public class SelectCustomerController {
    
     

    @Value("${E10UrlPrefix:notSet}")
    String urlPrefix;
     
    private final SessionBean sessionBean; 
     
    @SuppressWarnings("removal")
    private final RestTemplate restTemplate;
  
 
    private final LightBean lightBean;

    private final ColorBean colorBean;

    SelectCustomerController(SessionBean sessionBean, 
                     @SuppressWarnings("removal")  RestTemplate restTemplate,
                     ColorBean colorBean,
                     EditBean editBean, 
                     LightBean lightBean, 
                     CustomerSelect customerSelect)
     {

          this.sessionBean = sessionBean; 
          this.restTemplate = restTemplate; 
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

    
    
    @GetMapping("/usercustlist")
    public String signin(Model m, @ModelAttribute Signin signin,
           @ModelAttribute("headerStyle") String headerStyle,
           @ModelAttribute("textStyle") String textStyle,
           @ModelAttribute("labelStyle") String labelStyle,
           @ModelAttribute("messageStyle") String messageStyle, 
           @ModelAttribute("message") String message
    ) 
    {   

        SetLinkAndScreen(m, "/usercustlist");

        var user = sessionBean.getApplicationUser();
        //if (user == "goldfish")
        if(user == "notverified") 
        { 
             sessionBean.SetRedirect("/notverified");
             sessionBean.setScreen("/notverified");
             SetLinkAndScreen(m, "/notverified");
             return "layout";
        }
            

  
        sessionBean.SetMessage("Please select a Customer Id");
        sessionBean.SetRedirect("/usercustlist");
        sessionBean.setScreen("/usercustlist");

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
        m.addAttribute("message",message);

        SetLinkAndScreen(m, "/usercustlist");
 
         /* call listcustomersforuser parm = user */

         /* no need to use a bean since now the templates can no loner read the beans 
            do logic here and make dynammic since customers can be added
            .. add cust info to screen directly */

        List<CustomerDataItem>  customerDataList = new ArrayList<CustomerDataItem>();
 
        String prefix = urlPrefix; 
        String url = prefix + "/listcustomersforuser/" + user; 
        HttpHeaders headers = new HttpHeaders();
        headers.setAccept(Arrays.asList(MediaType.APPLICATION_JSON));
        HttpEntity <String> entity = new HttpEntity<String>(headers);
        ResponseEntity<Customer[]> response = null; 

        try
        {  
            response = restTemplate.exchange(url,HttpMethod.GET,entity,Customer[].class);
            var success = response.getStatusCode() == HttpStatus.FOUND;
            if(success) {

                    // load the screen 
                    Boolean itemsAdded = false; 
                    Customer[] _customers = response.getBody();    
                    for(Customer customer : _customers)
                    {
                        String customerId = customer.getCustId();
                        String first = customer.getCustFirst();
                        String last = customer.getCustLast();
                        CustomerDataItem item = new CustomerDataItem();
                        item.SetCustomerId(customerId);
                        item.SetCustomerFirstName(first);
                        item.SetCustomerLastName(last);
                        customerDataList.add(item);
                        itemsAdded = true;
                    }  
                     m.addAttribute("customerDataList",customerDataList); 
                     m.addAttribute("hasCustomers",itemsAdded); 

                     return "layout";

            }
            if (!success)
            {
                message = "Unable to process status code is: " + response.getStatusCode(); 
                m.addAttribute("message",message);
                return "layout";
            } 
        }
        catch(HttpClientErrorException e)
        {
            message = "Excption : " + e.getMessage();
            sessionBean.SetMessage(message);
            m.addAttribute("message",message);
            return "layout";
        }
        catch(Exception e)
        {

            if(response == null)
            {
                     message = "Server Unavailable contact administrator";
                    sessionBean.SetMessage(message);
                    m.addAttribute("message",message);
                    return "layout";
            }

            message = "Excption : " + e.getMessage();
            sessionBean.SetMessage(message);
            m.addAttribute("message",message);
            return "layout";
       
        }  
        

        return "layout";
    }

    @PostMapping("/usercustlist")  
    public String UserCustListPost(Model model, @ModelAttribute CustomerSelect customerSelect) 
    {
          
        SetLinkAndScreen(model, "/usercustlist");

        var user = sessionBean.getApplicationUser();
        //if (user == "goldfish")
        if(user == "notverified") 
        { 
             sessionBean.SetRedirect("/notverified");
             sessionBean.setScreen("/notverified");
             SetLinkAndScreen(model, "/notverified");
             return "layout";
        }

        String customerId = customerSelect.getSelectedCustomerId(); 
        String customerName = customerSelect.getSelectedCustomerName();
        
        sessionBean.setSelectedUserCustId(customerId);
        sessionBean.setSelectedCustomerName(customerName);

        sessionBean.SetRedirect("/signin");
        sessionBean.setScreen("/signin");
        SetLinkAndScreen(model, "/signin");


        return "layout";
    }
   

}
