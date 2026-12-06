package p20.e10insurance.e10insurance.Controllers;
  
import java.text.SimpleDateFormat;
import java.util.Arrays;
import java.util.Date;
 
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

import p20.e10insurance.e10insurance.Beans.ColorBean;
import p20.e10insurance.e10insurance.Beans.HistoryOperationBean;
import p20.e10insurance.e10insurance.Beans.LightBean;
import p20.e10insurance.e10insurance.Beans.SessionBean;  
import p20.e10insurance.e10insurance.Models.Claim; 
import p20.e10insurance.e10insurance.Models.History;
import p20.e10insurance.e10insurance.Models.Payment; 
import p20.e10insurance.e10insurance.PassedParameters.PayData;

@Controller
public class HistoryController {

     //* Url Prefix  

     @Value("${E10UrlPrefix:notSet}")
     String urlPrefix;
 
     private final SessionBean sessionBean;    
 
     @SuppressWarnings("removal")
    private final RestTemplate restTemplate;
  
 
     private final Payment payment; // payment record updating payment history  table
 
     private final PayData payData; // pay claim data to update paid claim amount
 
     private final HistoryOperationBean historyOperationBean;  // stay focus operations

     private final LightBean lightBean;

     private final ColorBean colorBean;

     HistoryController(SessionBean sessionBean,
        @SuppressWarnings("removal") RestTemplate restTemplate, 
        Payment payment,
        PayData payData,
        HistoryOperationBean historyOperationBean,
        LightBean lightBean,
        ColorBean colorBean
     )
    {
        this.sessionBean = sessionBean;
        this.restTemplate = restTemplate; 
        this.historyOperationBean = historyOperationBean;
        this.payment = payment;
        this.payData = payData; 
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

    @RequestMapping(value = "/history", method = RequestMethod.GET)
    public String signin(Model model, @ModelAttribute History history)
    {   

        if(!sessionBean.GetSignedIn())
        {
            // shows must be signed in screen with
            // a button to return to start 
            // valid signin check  
            sessionBean.SetRedirect("/unauth");  
            SetLinkAndScreen(model, "/unauth");
            SetLinkAndScreen(model, "/unauth");
            return "layout";
        }

        
        SetLinkAndScreen(model, "/history"); 

        sessionBean.setScreen("/history");

     

         //*= = = = = = = call server to add custome and check results - - - -  
         String prefix = urlPrefix; 
         String custId = sessionBean.getCustId();

         String url = prefix + "/history/" + custId; 
 
         HttpHeaders headers = new HttpHeaders();
         headers.setAccept(Arrays.asList(MediaType.APPLICATION_JSON));
         HttpEntity <String> entity = new HttpEntity<String>(headers);
         ResponseEntity<Claim[]> response = null;
  

         try
         { 
 
             response = restTemplate.exchange(url,HttpMethod.GET,entity,Claim[].class);
             var error = response.getStatusCode() != HttpStatus.FOUND;
             if (error)
             {
                 var message = "Unable to read history: " + response.getStatusCode();
                 //model.addAttribute("Signin", signin);
                 sessionBean.SetMessage(message);
                 return "layout";
             } 
         }
         catch(HttpClientErrorException e)
         {
                //* - - - no claims - - - - - 
                sessionBean.SetMessage("No Claims Found");
                sessionBean.SetRedirect("/history");
                return "layout";

         }
         catch(Exception e)
         {
 
             if(response == null)
             {
                  // can not connect to server. 
                 var message = "unable to read history - 3.";
                 //model.addAttribute("Signin", signin);
                 sessionBean.SetMessage(message);
                 return "layout";
             }
 
             // can not connect to server.
             var message = "unable to read history - 4.";
             //model.addAttribute("Signin", signin);
             sessionBean.SetMessage(message);

             return "layout";
 
        }

        if(response.getBody() == null)
        {
             // can not connect to server.
             var message = "unable to read history - 5.";
             //model.addAttribute("Signin", signin);
             sessionBean.SetMessage(message);
             return "layout";
        }

        var focusedClaimId = historyOperationBean.getFocusClaim(); // from adjust or pay process
        var environmentFocusVariableOn = historyOperationBean.isFocusUsed(); 
        var screenFocusButtonOn = historyOperationBean.isFocusOn(); 
        var fromPaymentsScreen = historyOperationBean.getFromPaymentListScreenIndicatory();
        var paymentActionUsed = historyOperationBean.getPaymentActionUsed();

        Claim[] claims = response.getBody(); 
 

        for(Claim c : claims)
        {

            // trim claim id - for screen html compares 
            c.setClaimIdNumber(c.getClaimIdNumber().trim());

            var date = c.getDateService();
            String d = formatDate(date);
            c.setDateService(d);

            if(c.getClaimType().toUpperCase().equals("M"))
            {
                 date = c.getDateConfine();
                 d = formatDate(date);
                 c.setDateConfine(d);
                  

                 date = c.getDateRelease();
                 d = formatDate(date);
                 c.setDateRelease(d);
            }

           
            if(c.getClaimStatus().trim().equals("Adjusted"))
            {
                date = c.getAdjustedDate();
                d = formatDate(date);
                c.setAdjustedDate(d);
            }

            if(c.getClaimStatus().trim().equals("Adjustment"))
            {
                date = c.getDateAdded();
                d = formatDate(date);
                c.setDateAdded(d);
            }

            if(c.getClaimStatus().trim().equals("Paid"))
            {
                date = c.getPaymentDate();
                d = formatDate(date);
                c.setPaymentDate(d);
            }
            /* workaround since we added service to history but
               past claims have null field */
            if(c.getService() == null)
            {
                c.setService("was null");
            }

            // mark focused claim if:
            //  o focus environment variable is set Y
            //  o screen focus button set to 'focus on'
            //  o this claim matches focus claim id set on adjustment or pay routines

          

            var claimId =  c.getClaimIdNumber().toString().trim(); 

            Boolean normalFocusUsed = screenFocusButtonOn && environmentFocusVariableOn;
            Boolean payResetFocusUsed = historyOperationBean.isPayResetFocusedUsed(); 
            Boolean focusNow = fromPaymentsScreen || normalFocusUsed || payResetFocusUsed;

            // write FromPay tag on screen if from 
            // Pay or Payments list screens

            Boolean fromPaymentsRelated = false;

            // pay reset means cancel button hit on payment screen
            // payment action used refers to the payment screen

            if(fromPaymentsScreen || payResetFocusUsed || paymentActionUsed)
            { 

                fromPaymentsRelated = true;
            }

            if(focusedClaimId.equals(claimId) 
                   &&
            (focusNow == true) )
            { 
                if(fromPaymentsRelated == true)
                {
                    // use FromPay tag to focus
                    c.setFocused("P");
                }
                else
                {
                    // use Focus tag to focus
                    c.setFocused("F");
                }

                // reset indicators
                historyOperationBean.setFromPaymentListScreenIndicator(false); 
                historyOperationBean.setPaymentActionUsed(false);
                historyOperationBean.setPayResetFocusUsed(false);
               
            } 
        } 
 
        // reset focused claim id off
        historyOperationBean.setFocusClaim("");

        // load screen display object - history 
        history.setHistoryClaims(claims);

        // history = claims + indexSelected; 
        model.addAttribute("history", history);

        String count = String.valueOf(claims.length);
        var message = "";
        switch(claims.length)
        {
            case 0: message = "No Claims Found."; break;
            case 1: message = "1 claim found."; break;
            default: message = count + " claims found."; break;
           
                 
        }

         // Bean Controls 
         // upgrade forces read from constructed beans : autowired turned off 
         /*
         (  headerStyle,detailStyle,
            isActUsed,actionClaimId(1,2),
            isStayOn,isStayUsed,isStayOnString,
            isFocusOn,isFocusUsed,isFocusOnString,
            isNaveUsed,isActUsed,
            actionCount,actionLiteral1,actionLiteral2,
            message) */

        String sectionHeaderStyle = lightBean.getHistoryStyle("white");
        String sectionDetailStyle = lightBean.getHistoryStyle("dodgerblue");

        Boolean isActUsed = historyOperationBean.isActUsed();
        Number actionCount = historyOperationBean.getActionCount();
        String actionClaimIdOne = historyOperationBean.getActionClaimId(1);
        String actionClaimIdTwo = historyOperationBean.getActionClaimId(2);
        String actionLiteralOne = historyOperationBean.getAction1Literal();
        String actionLiteralTwo = historyOperationBean.getAction2Literal();

        Boolean isStayUsed = historyOperationBean.isStayUsed();
        String isStayOnString = historyOperationBean.isStayOnString();
        String stayOnLiteral = historyOperationBean.getStayLiteral();

        Boolean isFocusUsed = historyOperationBean.isFocusUsed();
        String isFocusOnString = historyOperationBean.isFocusOnString();
        String focusOnLiteral = historyOperationBean.getFocusLiteral();

        Boolean isNavUsed = historyOperationBean.isNavUsed();
  
        String historyButtonStyleAqua = lightBean.getHistoryButtonStyle("aqua", "blue", "blue");
       
        String historyButtonStyleLightGreen = lightBean.getHistoryButtonStyle("lightgreen", "green", "green");
      
        String historyButtonStyleGold = lightBean.getHistoryButtonStyle("gold", "brown", "brown");
      
        String historyButtonStyleBurleywood = lightBean.getHistoryButtonStyle("burleywood", "brown", "brown");
      
        String historyButtonStyleLightCoral = lightBean.getHistoryButtonStyle("lightcoral", "darkred", "darkred");
      
         
 

        model.addAttribute("sectionHeaderStyle",sectionHeaderStyle);
        model.addAttribute("sectionDetailStyle", sectionDetailStyle);
        model.addAttribute("isActUsed",isActUsed);
        model.addAttribute("actionCount",actionCount);
        model.addAttribute("actionClaimIdOne",actionClaimIdOne);
        model.addAttribute("actionClaimIdTwo", actionClaimIdTwo);
        model.addAttribute("actionLiteralOne",actionLiteralOne);
        model.addAttribute("actionLiteralTwo",actionLiteralTwo);
        model.addAttribute("isStayUsed",isStayUsed);
        model.addAttribute("isStayOnString",isStayOnString);
        model.addAttribute("stayOnLiteral",stayOnLiteral);
        model.addAttribute("isFocusUsed",isFocusUsed);
        model.addAttribute("isFocusOnString",isFocusOnString);
        model.addAttribute("focusOnLiteral",focusOnLiteral);
        model.addAttribute("isNavUsed",isNavUsed); 

        model.addAttribute("historyButtonStyleAqua",historyButtonStyleAqua);
        model.addAttribute("historyButtonStyleLightGreen",historyButtonStyleLightGreen);
        model.addAttribute("historyButtonStyleGold",historyButtonStyleGold);
        model.addAttribute("historyButtonStyleBurleywood",historyButtonStyleBurleywood);
        model.addAttribute("historyButtonStyleLightCoral",historyButtonStyleLightCoral); 

        model.addAttribute("message",message);
        
        sessionBean.SetMessage(message);
        sessionBean.SetRedirect("/history");
        return "layout";
    }

    private String formatDate(String value)
    {
        // yyyy-mm-dd   to    mmddyyyy

        if (value == null)
        {

            return "";
        } 

        var y = value.substring(0,4);
        var m = value.substring(5,7);
        var d = value.substring(8,10); 
        var slash = "/";
        var result = m + slash +  d + slash + y;
        // check unused 
        if(y.equals("1900") || y.equals("1753"))
        {
            result = "";
        }
        return result;
    }
    
    
    @RequestMapping(value = "/history", method = RequestMethod.POST) 
    public String adjustment(Model model, @ModelAttribute History history)
    {    

        SetLinkAndScreen(model, "/history");

        /* claimpage.js sets the buttonAction  */

        if(!sessionBean.GetSignedIn())
        {
            // shows must be signed in screen with
            // a button to return to start 
            // valid signin check  
            sessionBean.SetRedirect("/unauth");  
            SetLinkAndScreen(model, "/unauth");
            return "layout";
        } 


        // turn off adjusted and copy claim id indiicators.
        sessionBean.setCopyId("");  
        sessionBean.setAdjustedId("");

        var buttonAction = history.getButtonAction(); 
        

        if(buttonAction.equals(""))
        {
            // when invalid value keyed...

            // use focus so we can reposition at the claim being paid...
            sessionBean.SetRedirect("/history");
            return "layout";
        }

        if(buttonAction.equals("Adjusting"))
        { 
            var adjustedClaimId = history.getAdjustedClaimId().trim(); 
            // remove adjust prefix 
            sessionBean.setAdjustedId(adjustedClaimId);  
    
            // here we call a controler to process the adjustment 
            return "redirect:/adjustment";
        } 

        
        
        if(buttonAction.equals("Copy"))
        { 
            var copyClaimId = history.getCopyClaimId().trim(); 
            // remove adjust prefix 
            sessionBean.setCopyId(copyClaimId);  
    
            // here we call a controler to process the adjustment 
            return "redirect:/adjustment";
        } 

        

        if(buttonAction.equals("PayReset"))
        {
            /* called from java script pay button logic
               when payment invalid or payment is cancelled.
               Java script clicks hidden id="PayReset"
               button so form will be reloaded and positioned
               at at the claim being paid using the focus logic.

               fix for: form was blanking data out after these actions.
            */ 
          
            // focusing ...
            var payClaimId = history.getPayClaimId();
            
            // set focus claim id to claim customer trying to pay...
            historyOperationBean.setFocusClaim(payClaimId);

            // trigger focus for this case: pay cancel or pay bad amount
            historyOperationBean.setPayResetFocusUsed(true);

            // back to history ... with focus in mind.
            //sessionBean.SetRedirect("/history");   /* to use focus logic */
            //return "layout";
            return "redirect:/history"; 
        }
      

        if(buttonAction.equals("Paying"))
        {
              var payClaimId = history.getPayClaimId();
              var payAmount = history.getPaymentAmount(); 
              var balanceOwed = history.getBalanceOwed();
              var result = PayClaim(payClaimId, payAmount, balanceOwed);
              if(!result)
              {
                var message = "Payment action unsuccessful.";
                sessionBean.SetMessage(message);  
                return "redirect:/history"; 
              }

              // add a paymen to the payment table
              boolean paymentAddResult = AddPayment(payClaimId, payAmount);
              if(!paymentAddResult)
              {
                var message = "Payment recording action unsuccessful.";
                sessionBean.SetMessage(message);  
                    return "redirect:/history"; 
              }

              var message = "Claim " + payClaimId + " Paid."; 
              sessionBean.SetMessage(message);  
              
               // set focus claim id
               historyOperationBean.setFocusClaim(payClaimId);

               // set Action for history screen
               historyOperationBean.setAction("payment", payClaimId); 

               historyOperationBean.setPaymentActionUsed(true);

               // check Stay value and return to histroy if 'stay on'
               var stayOnHistorySelected = historyOperationBean.isStayOn();
               if(stayOnHistorySelected)
               {
                  // go back to history if stay is on.
                  return "redirect:/history";
               }  
              return "redirect:/menu"; 
        } 

        if(buttonAction.equals("Payments"))
        {
              var paymentsClaimId = history.getPaymentsClaimId();  
              sessionBean.setPaymentsClaimId(paymentsClaimId); 
              return "redirect:/paymentlist";   
        } 


        /* this code reinstated after javascript ajax worked but
         * screen blanked ! 1.26.24 *
         * turned off on 2.12.24 for fixes to origional problem
         */
        
         /* --stay action  
        if(buttonAction.equals("Stay"))
        { 
            // isStayOnString returns Stay
            // update settings and return to history
            historyOperationBean.toggleStay(); 
            return "redirect:/history";
        } /* */
        
        /* --focus action 
        if(buttonAction.equals("Focus"))
        { 
            // isFocusOnString returns focus
            //  update settings and return to history
            historyOperationBean.toggleFocus();
            return "redirect:/history"; 
        } */

        // should not get here
        var message = "action of :" + buttonAction + " is incorrect.";
        sessionBean.SetMessage(message);
        return "redirect:/history";
    }

    private boolean AddPayment(String payClaimId, String payAmount)
    { 
            // use POST

            String prefix = urlPrefix;
            String url = prefix + "/addpayment"; 

            payment.setClaimIdNumber(payClaimId);
            payment.setPaymentAmount(payAmount); 

            //Date d = new Date(); // current 
            // database format current date
            //SimpleDateFormat currentof = new SimpleDateFormat("yyyy-MM-dd");
            //var currentDate = currentof.format(d); 
            //payment.setPaymentDate(currentDate);  
            
            payment.setPaymentDate(sessionBean.GetCurrentDate());

            // pay token - - - - - - - - - - - - - - - - - - - - - 
            var token = sessionBean.getToken();
            //var headers = new LinkedMultiValueMap<String,String>();  
            
            // header correction : 
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            // end
            headers.set("E20Token",token);  
            // send info for 1 payment in payment data to add to payment table
            HttpEntity<Payment> request = new HttpEntity<Payment>(payment,headers);  
            // - - - - - - - - - - - - - - - - - - - - - - - -  
            try
            {
                ResponseEntity<Payment> response = restTemplate.exchange(url,HttpMethod.POST,request,Payment.class);
                var error = response.getStatusCode() != HttpStatus.OK;
                if (error)
                {
                     return false;
                } 
            }
            catch(Exception e)
            {
                // time out or bad request.
                return false;
            }
            //* == = = = = = = = = = = = = = = = = = = == = = = = == = = = = = = =
            return true;
        
    }

    private boolean PayClaim(String id,String amount, String balance)
    {
            // note: the claim service will call the payment service
            // to add the payment. The payment contoller only
            // calls the payment service to list the payments.

            //*= = = = = = = call server to add custome and check results - - - -  
            String prefix = urlPrefix;
            String url = prefix + "/payClaim";

            Date d = new Date(); // current 
            // database format current date
            SimpleDateFormat currentof = new SimpleDateFormat("yyyy-MM-dd");
            var currentDate = currentof.format(d);  
            
            payData.setClaimIdNumber(id);
            payData.setPaymentAmount(amount); 
            payData.setPaymentDate(currentDate);
            payData.setClaimBalance(balance);
            var custId = sessionBean.getCustId();
            payData.setCustId(custId);

            // pay token - - - - - - - - - - - - - - - - - - - - - 
            var token = sessionBean.getToken();
            
            // header correction : 
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            // end
            //var headers = new LinkedMultiValueMap<String,String>();  
            headers.set("E20Token",token);  
            HttpEntity<PayData> request = new HttpEntity<PayData>(payData,headers);  
            // - - - - - - - - - - - - - - - - - - - - - - - -  
            try
            {
                ResponseEntity<String> response = restTemplate.exchange(url,HttpMethod.PUT,request,String.class);
                var error = response.getStatusCode() != HttpStatus.OK;
                if (error)
                {
                return false;
                } 
            }
            catch(Exception e)
            {
                // time out or bad request.
                return false;
            }
            //* == = = = = = = = = = = = = = = = = = = == = = = = == = = = = = = =
            return true;
    }
 
   
    
}
