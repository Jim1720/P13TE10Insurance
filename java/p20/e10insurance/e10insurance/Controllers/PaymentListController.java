package p20.e10insurance.e10insurance.Controllers;

import java.util.Arrays;
 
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
import org.springframework.web.util.HtmlUtils;

import p20.e10insurance.e10insurance.Beans.ColorBean;
import p20.e10insurance.e10insurance.Beans.HistoryOperationBean;
import p20.e10insurance.e10insurance.Beans.LightBean;
import p20.e10insurance.e10insurance.Beans.SessionBean; 
import p20.e10insurance.e10insurance.Models.Payment;
import p20.e10insurance.e10insurance.Models.PaymentList;


@Controller
public class PaymentListController {

    //* Url Prefix  

     @Value("${E10UrlPrefix:notSet}")
     String urlPrefix;
 
     private SessionBean sessionBean;    
 
     @SuppressWarnings("removal")
    private final RestTemplate restTemplate;
  
  
    
     private HistoryOperationBean historyOperationBean;

     private LightBean lightBean;

     private ColorBean colorBean;

     PaymentListController(SessionBean sessionBean,
        @SuppressWarnings("removal") RestTemplate restTemplate, 
        Payment payment,
        HistoryOperationBean historyOperationBean,
        ColorBean colorBean,
        LightBean lightBean
     )
     {
        this.sessionBean = sessionBean;
        this.restTemplate = restTemplate;  
        this.historyOperationBean = historyOperationBean;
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

   

      
    @RequestMapping(value = "/paymentlist", method = RequestMethod.POST) 
    public String postPaymentList(Model model, @ModelAttribute PaymentList paymentlist)
    {   

        SetLinkAndScreen(model, "/paymentlist");
        /* this post controller only looks at buttons and sets return destination */

        if(!sessionBean.GetSignedIn())
        {
            // shows must be signed in screen with
            // a button to return to start 
            // valid signin check  
            sessionBean.SetRedirect("/unauth");  
            SetLinkAndScreen(model, "/unauth");
            return "layout";
        }  
        
        var buttonAction = paymentlist.getButtonAction();  

        if(buttonAction.equals(""))
        {
            // when invalid value keyed...

            // use focus so we can reposition at the claim being paid...
            sessionBean.SetRedirect("/paymentlist");
            return "layout";
        }

        // return selected - button labeled return comes to history or menu depending
        // if focus is on.

        // button values are :
        // return = depending on focus settiing use menu or history
        // menu - always go to menu

        // have the return button go back to history 

        if(buttonAction.equals("return"))
        {    
 
             // always return to history
             return "redirect:/history";
             
        }   
    
        // not expected to be here ! 
        return "redirect:/history"; 
    }

   @RequestMapping(value = "/paymentlist", method = RequestMethod.GET)
    public String PaymentList(Model model, @ModelAttribute PaymentList paymentlist)
    {   
        // when significant errors occur set message go to menu
        // since message will appear immediately at bottom 
        // why.  history screen can be many pages long 

        SetLinkAndScreen(model, "/paymentlist");

        String headerStyle = lightBean.getHeaderStyle();
        String paymentsClaimId = sessionBean.getPaymentsClaimId();
        String sectionStyle = lightBean.getOptionalStyle("white", "black");
        String detailStyle = lightBean.getOptionalStyle("dodgerblue", "blue");

        model.addAttribute("headerStyle",headerStyle);
        model.addAttribute("paymentClaimId",paymentsClaimId);
        model.addAttribute("sectionStyle",sectionStyle);
        model.addAttribute("detailStyle ",detailStyle); 

        if(!sessionBean.GetSignedIn())
        {
            // shows must be signed in screen with
            // a button to return to start 
            // valid signin check  
            sessionBean.SetRedirect("/unauth");  
            SetLinkAndScreen(model, "/unauth");
            return "layout";
        } 
        
         //*= = = = = = = call server to add custome and check results - - - -  
         String prefix = urlPrefix; 
         String claimIdNumber = sessionBean.getPaymentsClaimId();
         String escapedClaimIdNumber =  HtmlUtils.htmlEscape(claimIdNumber);
         String url = prefix + "/paymentlist/"  + escapedClaimIdNumber;
 
         HttpHeaders headers = new HttpHeaders();
         headers.setAccept(Arrays.asList(MediaType.APPLICATION_JSON));
         HttpEntity <String> entity = new HttpEntity<String>(headers);
         ResponseEntity<Payment[]> response = null;
  

         try
         { 
 
             response = restTemplate.exchange(url,HttpMethod.GET,entity,Payment[].class);
             var error = response.getStatusCode() != HttpStatus.FOUND;
             if (error)
             {
                 var message = "Unable to read payments: " + response.getStatusCode();
                 //model.addAttribute("Signin", signin);
                 sessionBean.SetRedirect("/menu");
                 sessionBean.SetMessage(message);
                 SetLinkAndScreen(model, "/menu");
                 return "layout";
             } 
         }
         catch(HttpClientErrorException e)
         {
                //* - - - no payments - - - - - 
                // never get here claims with no payments do not have a button for this screen
                sessionBean.SetMessage("No payments Found"); 
                sessionBean.SetRedirect("/history");   
                SetLinkAndScreen(model, "/history");
                return "layout";

         }
         catch(Exception e)
         {
 
             if(response == null)
             {
                  // can not connect to server. 
                 var message = "unable to read payments - 3.";
                 //model.addAttribute("Signin", signin);
                 sessionBean.SetRedirect("/menu");
                 
                 SetLinkAndScreen(model, "/menu");
                 sessionBean.SetMessage(message);
                 return "layout";
             }
 
             // can not connect to server.
             var message = "unable to read payments - 4.";
             //model.addAttribute("Signin", signin);
             sessionBean.SetRedirect("/menu"); 
             SetLinkAndScreen(model, "/menu");
             sessionBean.SetMessage(message);
             return "layout";
 
        }

        if(response.getBody() == null)
        {
             // can not connect to server.
             var message = "unable to read payments - 5.";
             //model.addAttribute("Signin", signin);
             sessionBean.SetMessage(message);
             sessionBean.SetRedirect("/menu"); 
             SetLinkAndScreen(model, "/menu");
             return "layout";
        } 
 
        Payment[] payments = response.getBody();   

        // format payment date
        for(Payment p : payments)
        {
            var date = p.getPaymentDate();
            var dateFormatted = formatDate(date);
            p.setPaymentDate(dateFormatted);

        }  

        paymentlist.setPaymentList(payments);
        
        model.addAttribute("paymentlist", paymentlist);
   
        // return to history to current claim
        this.historyOperationBean.setFocusClaim(claimIdNumber); 

        // force a focus whenever history shows up again
        this.historyOperationBean.setFromPaymentListScreenIndicator(true);

        sessionBean.setScreen("/paymentlist");
        sessionBean.SetRedirect("/paymentlist"); 
        
        return "layout";
  
    
   }

   
   private String formatDate(String value)
   {

       var na = "n/a";
       var ampm = "a.m";
       if (value == null || value.length() < 4)
       { 
           return na;
       } 
       var year = value.substring(0,4);
       if (year == "1900" || year == "1753")
       {
           return na;
       }
       var month = value.substring(5,7);
       var day = value.substring(8,10);

       var outDate = month + "/" + day + "/" + year;

       var hours = value.substring(11,13);

       int iHours = 0;
       try {

           iHours = Integer.parseInt(hours);

       } catch (Exception e)
       {

       }

       var afterNoon = 12;
       if(iHours == 0) 
       {
           iHours = 12;

       } else if(iHours > afterNoon) {

           iHours -= 12;
           ampm = "p.m.";

       }
       String outHours = Integer.toString(iHours); 



       var minutes = value.substring(14,16);

       var outTime = outHours + ":" + minutes;

       var output = outDate + " " + outTime + " " + ampm;

       return output;

   } 
}