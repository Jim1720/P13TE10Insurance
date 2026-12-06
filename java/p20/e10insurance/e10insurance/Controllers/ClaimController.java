package p20.e10insurance.e10insurance.Controllers; 
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Date;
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

import p20.e10insurance.e10insurance.Beans.ColorBean;
import p20.e10insurance.e10insurance.Beans.CustomerBean;
import p20.e10insurance.e10insurance.Beans.EditBean;
import p20.e10insurance.e10insurance.Beans.HistoryOperationBean;
import p20.e10insurance.e10insurance.Beans.LightBean;
import p20.e10insurance.e10insurance.Beans.ServiceBean;
import p20.e10insurance.e10insurance.Beans.SessionBean;
import p20.e10insurance.e10insurance.Models.Claim;
import p20.e10insurance.e10insurance.Models.Service;
import p20.e10insurance.e10insurance.PassedParameters.CostParm;
import p20.e10insurance.e10insurance.PassedParameters.FormattedDates;
import p20.e10insurance.e10insurance.PassedParameters.GeneralParm;
import p20.e10insurance.e10insurance.PassedParameters.StampData;
import p20.e10insurance.e10insurance.Services.CostCalculator;
 
import p20.e10insurance.e10insurance.Enums.DateRange.DateRangeValues;

@Controller
public class ClaimController {

     //* Url Prefix 

     @Value("${E10UrlPrefix:notSet}")
     String urlPrefix;
 
     private final SessionBean sessionBean;
 
     private final  CustomerBean customerBean;
 
     private final HistoryOperationBean historyOperationBean; 
 
     private final Claim claim;  
 
     @SuppressWarnings("removal")

     private final RestTemplate restTemplate;
 
     private final  EditBean editBean;
 
     private final CostParm costParm;
 
      private final CostCalculator costCalculator;
 
      private final ServiceBean serviceBean;
 
      private final GeneralParm generalParm; 
  
      private final FormattedDates formattedDates;

      private final ColorBean colorBean;

      private final LightBean lightBean;

      ClaimController(SessionBean sessionBean,
         CustomerBean customerBean,
         HistoryOperationBean historyOperationBean,
         Claim claim,
         @SuppressWarnings("removal") RestTemplate restTemplate,
         EditBean editBean,
         CostParm costParm,
         CostCalculator costCalculator,
         ServiceBean serviceBean,
         GeneralParm generalParm,
         FormattedDates formattedDates,
         ColorBean colorBean,
         LightBean lightBean
      )
      {
         this.sessionBean = sessionBean;
         this.customerBean = customerBean;
         this.historyOperationBean = historyOperationBean;
         this.claim = claim;
         this.restTemplate = restTemplate;
         this.editBean = editBean;
         this.costParm = costParm;
         this.costCalculator = costCalculator;
         this.serviceBean = serviceBean;
         this.generalParm = generalParm;
         this.formattedDates = formattedDates;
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

     // hold services for this claim type
     List<Service> typeServices = new ArrayList<Service>();

     String serviceDefault = "";
     

     @RequestMapping(value = "/claim", method = RequestMethod.GET)
     public String ShowClaimInputScreen(Model model, @ModelAttribute Claim claim)
     {  

         if(!sessionBean.GetSignedIn())
         {
            // shows must be signed in screen with
            // a button to return to start 
            // valid signin check  
            sessionBean.SetRedirect("/unauth"); 
            SetLinkAndScreen(model, "/unauth"); 
            return "layout";
         }  

           /* items
        
         colorBean  haveColors  userColor labelColor headerColor messageColor
        
         lightBean textStyle messageStyle

         sessionBean message

        */

         String haveColors = colorBean.haveColors();
         String userColor = colorBean.getUserColor();
         String labelColor = colorBean.getLabelColor();
         String headerColor = colorBean.getHeaderColor();
         String messageColor = colorBean.getMessageColor();

         model.addAttribute("haveColors",haveColors);
         model.addAttribute("userColor", userColor);
         model.addAttribute("labelColor",labelColor);
         model.addAttribute("headerColor",headerColor);
         model.addAttribute("messageColor", messageColor);

         String textStyle = lightBean.getTextStyle();
         String messageStyle = lightBean.getMessageStyle();

         model.addAttribute("textStyle",textStyle);
         model.addAttribute("messageStyle",messageStyle);

         String message = sessionBean.GetMessage();
         model.addAttribute("message",message);    
        

         // turn off adjustement flags
         var none = "";
         sessionBean.setAdjustedId(none);
         sessionBean.setAdjustingId(none);
  
         claim.clear(); // set fields to spaces.
         claim.setClaimType("m");

         ServiceInterface(claim);  
         
         message = "Enter New Claim Information.";
         sessionBean.SetMessage(message);

         model.addAttribute("Claim", claim);
         sessionBean.SetRedirect("/claim");

          

         SetLinkAndScreen(model, "/claim");

         return "layout";
     }

     @RequestMapping(value = "/adjustment", method = RequestMethod.GET)
     public String ShowCLaimToAdjust(Model model, @ModelAttribute Claim claim)
     {  

         if(!sessionBean.GetSignedIn())
         {
            // shows must be signed in screen with
            // a button to return to start 
            // valid signin check  
            sessionBean.SetRedirect("/unauth");  
            SetLinkAndScreen(model, "/unauth");
            return "layout";
         } 

           /* items
        
         colorBean  haveColors  userColor labelColor headerColor messageColor
        
         lightBean textStyle messageStyle

         sessionBean message

        */

         String haveColors = colorBean.haveColors();
         String userColor = colorBean.getUserColor();
         String labelColor = colorBean.getLabelColor();
         String headerColor = colorBean.getHeaderColor();
         String messageColor = colorBean.getMessageColor();

         model.addAttribute("haveColors",haveColors);
         model.addAttribute("userColor", userColor);
         model.addAttribute("labelColor",labelColor);
         model.addAttribute("headerColor",headerColor);
         model.addAttribute("messageColor", messageColor);

         String textStyle = lightBean.getTextStyle();
         String messageStyle = lightBean.getMessageStyle();

         model.addAttribute("textStyle",textStyle);
         model.addAttribute("messageStyle",messageStyle);

         String message = sessionBean.GetMessage();
         model.addAttribute("message",message);   

        SetLinkAndScreen(model, "/claim");
        

         //* - - - - - - - - - - - - - - - - - - - - - - - - - - - - - - - - - - - 
         //  - produce new claim id - store it in sesson bean for return trip.
         //  - read and display selected claim fields.
         //    accomodate type logic.
         //* - - - - - - - - - - - - - - - - - - - - - - - - - - - - - - - - - - -

         // rel 3 - also used for claim copy

         // history screen stores selected id for adjustment when prompted.
         var adjustedId = sessionBean.getAdjustedId();
         var copyClaimId = sessionBean.getCopyId(); // add to bean.

         var action = "nothing"; 
         var readId = "";

         if (copyClaimId != "")
         {
            action = "copy";
            readId = copyClaimId;
         }
         if (adjustedId != "")
         {
            action = "adjust";
            readId = adjustedId;
         }


         // now produce and store adjusting id 
         Date d = new Date(); // current
         // generate a claim id for the adjustment.
         //
         // CL-MM-dd-yy-H:mm:ss
         SimpleDateFormat idfmt = new SimpleDateFormat("MM-dd-yy-hh:mm:ss");
         var adjustingId = idfmt.format(d);
         adjustingId = "CL-" + adjustingId;  
         sessionBean.setAdjustingId(adjustingId);

         // the claim will be read from database and stord in 'claim' object.
         Object ret[] = ReadClaim(readId);
         Integer code = Integer.valueOf(ret[0].toString());
         if(code > 0)
         {
            message = "Adj/Copy Process 01: Unable to read claim to adjust (" + code + ").";
            // goto error screen since nothing to display yet.

            // do we return to history where this started or go somewhere else? 
            sessionBean.SetMessage(message);
            var message2 = "Attempt to read claim " + adjustedId;
            sessionBean.setMessageDetail(message2);
            sessionBean.SetRedirect("/appalert"); //general.htm shows general errors
            SetLinkAndScreen(model, "/appalert");
            // use general error screen to convey message 
            model.addAttribute("message",message);
            model.addAttribute("detailMessage",message2);
            SetLinkAndScreen(model, "/apalert");
            return "layout";
         } 
         
         Claim a  = (Claim) ret[1]; 
         
         // trim all trailing spaces off fields before screen display.

         claim.setClaimType(a.getClaimType().trim());

         claim.setCustomerId(a.getCustomerId().trim());
         claim.setPatientFirst(a.getPatientFirst().trim());
         claim.setPatientLast(a.getPatientLast().trim());
         claim.setClaimDescription(a.getClaimDescription().trim());
         claim.setDiagnosis1(a.getDiagnosis1().trim());
         claim.setProcedure1(a.getProcedure1().trim());
         claim.setPhysician(a.getPhysician().trim());
         claim.setClinic(a.getClinic().trim());
         claim.setService(a.getService().trim());

         // set up type fields
         String type = a.getClaimType().trim();
         switch(type)
         {

            case "m":

                // format dates no matter what type 1900's to blanks on screen.
               var con = a.getDateConfine().trim();
               claim.setDateConfine(ScreenFormat(con));

               var rel = a.getDateRelease().trim();
               claim.setDateRelease(ScreenFormat(rel)); 

               break;

            case "d":

               claim.setToothNumber(a.getToothNumber().trim());
               break;

            case "v":

               claim.setEyeware(a.getEyeware().trim());
               break;

            case "x":

               claim.setDrugName(a.getDrugName().trim());
               break;

            default: break;

         }

         // format service date
         var dos = a.getDateService().trim();
         claim.setDateService(ScreenFormat(dos)); 

         // accomodate type logic when coded. 

         ServiceInterface(claim); // sets up service combos 

         // use new id on the post screen - fix - was different
         // message did not match actual new claim id

         sessionBean.setNewClaimId(adjustedId);

        
         message = "";
         if (action == "adjust")
             message = "Enter claim " + adjustingId + " to adjust claim " + readId + ".";

         if (action == "copy")
             message = "Enter claim " + adjustingId + " to copy claim " + readId + "."; 

             
         sessionBean.SetMessage(message);

         model.addAttribute("message",message); 
        
         sessionBean.SetRedirect("/claim");
         return "layout";
     }

     private Object[] ReadClaim(String adjustedId)
     {
        // object 1 - is a integer code
        // object 2 - claim data returned or null
        Object[] ret = { 0, null};

        
        Integer code = 0;  // good call
        //*= = = = = = = call server to add custome and check results - - - -  
        String prefix = urlPrefix; 
        String url = prefix + "/claim/" + adjustedId; 

        HttpHeaders headers = new HttpHeaders();
        headers.setAccept(Arrays.asList(MediaType.APPLICATION_JSON));
        HttpEntity <String> entity = new HttpEntity<String>(headers);
        ResponseEntity<Claim> response = null;

        try
        { 

            response = restTemplate.exchange(url,HttpMethod.GET,entity,Claim.class);
            var error = response.getStatusCode() != HttpStatus.FOUND;
            if (error)
            {
                code = 1; 
            } 
        }
        catch(HttpClientErrorException e)
        {
            code = 2; // not found
             
        }
        catch(Exception e)
        {

            if(response == null)
            {
                 code = 3;
            }
            else
            { 
               code = 4; 
            } 
        }

        //* check for an error.
  
        var errorFound = code > 0;

        if(errorFound)
        {
           ret[0] = code;
           return ret;
        }

        ret[0] = 0; // good result. emphasis. 
        // - success  - update passed paramter claim.
        ret[1]  = response.getBody();  
        return ret; 
     }

     private String ScreenFormat(String date)
     { 
         var year = date.substring(0,4);
         var SHOW_EMPTY_FOR_DEFAULT_YEAR_1900 = "";
         var DEFAULT_YEAR = "1900";
         var DEFAULT_YEAR2 = "1753";

         var  output = year.equals(DEFAULT_YEAR) || 
                       year.equals(DEFAULT_YEAR2) ? SHOW_EMPTY_FOR_DEFAULT_YEAR_1900 :
                       
                      date.substring(5,7) + date.substring(8,10)  +
                      date.substring(0,4); 
        
        return output;

     }

     // new claim and adjustements use Service Interface to load combos of services.
     private void ServiceInterface(Claim claim)
     { 
         // 1. make sure services are loaded
         if(!serviceBean.isLoaded())
         {
            serviceBean.LoadServices();
         }
         // 2. pass service list and claim to load combos.
         LoadServiceListBoxes(claim, serviceBean.getAllServices());
     }

     @RequestMapping(value = "/claim", method = RequestMethod.POST)  
     public String ClaimAddController(Model model, @ModelAttribute Claim claim) 
     {  
        
         SetLinkAndScreen(model, "/claim");

        var message = ""; 

        // on adjustements NCHAR has training blanks so we 
        var patientFirst = claim.getPatientFirst();
        var patientLast = claim.getPatientLast();
        var description = claim.getClaimDescription();
        var procedure1 = claim.getProcedure1();
        var diagnosis1 = claim.getDiagnosis1();

        var physician = claim.getPhysician();
        var clinic = claim.getClinic(); 
        
        // get customer plan and put in the claim ; if not there ; show edit message.  
        var customerPlan = customerBean.getCustPlan();
        if(customerPlan == null || customerPlan.equals("n//a"))
        {
            message = "Use plan screen to select a customer plan before submitting claim.";
            model.addAttribute("Claim", claim);
            sessionBean.SetMessage(message);
            model.addAttribute("message",message);
            return "layout";
        } 
        
        message += editBean.CheckData(patientFirst,"Patient First",EditBean.dataFieldRequirements.name3); 
        message += editBean.CheckData(patientLast,"Patient Last",EditBean.dataFieldRequirements.name3);
        message += editBean.CheckData(description,"Description",EditBean.dataFieldRequirements.name3);

        // adjust these: too tight:
        message += editBean.CheckData(physician,"Physician",EditBean.dataFieldRequirements.name3); 
        message += editBean.CheckData(clinic,"Clinic",EditBean.dataFieldRequirements.addr2);

        // all numeric 
        message += editBean.CheckData(procedure1,"Procedure",EditBean.dataFieldRequirements.name1); 
        message += editBean.CheckData(diagnosis1,"Diagnosis",EditBean.dataFieldRequirements.name1);
 
        var dateService = claim.getDateService(); 
        String forDatabaseServiceDate = "";
        String forScreenServiceDate = "";
        editBean.EditDate(dateService, DateRangeValues.DATESERVICE , generalParm, formattedDates);
        if(!generalParm.getStatus())
        {
            message += " Service Date: " +  generalParm.getMessage() + ",";
            forScreenServiceDate = formattedDates.getEnteredDate(); 
        } 
        else
        {  
             forDatabaseServiceDate = formattedDates.getDatabaseFormat(); 
             forScreenServiceDate = formattedDates.getEnteredDate(); 
        }  

          
        if(claim.getClaimType().equals("?"))
        {
            claim.setClaimType("m");
            model.addAttribute("Claim", claim);
            sessionBean.SetMessage("unassigned claim type - null.");
            model.addAttribute("unassigned claim type - null.");
            return "layout";
        }
 

        var dbConfineDate = "";
        var dbReleaseDate = "";
        var screenConfineDate = "";
        var screenReleaseDate = "";

        if(claim.isMedicalClaim())
        {
            var empty = "";
            // note: date edit routine must be used to completely vet dates.
            // note: blank dates default... they are optional. 
            String dateConfine = claim.getDateConfine().trim();
          
            if(!dateConfine.equals(empty))
            { 

               editBean.EditDate(dateConfine, DateRangeValues.DATESERVICE, generalParm, formattedDates);
               if(!generalParm.getStatus())
               {
                     message += " Date Confined: " +  generalParm.getMessage() + ","; 
                     screenConfineDate = formattedDates.getEnteredDate(); 
               } 
               else
               {  
                     dbConfineDate = formattedDates.getDatabaseFormat(); 
                     screenConfineDate = formattedDates.getEnteredDate(); 
               }   
            
            }
            String dateRelease = claim.getDateRelease().trim();
            if(!dateRelease.equals(empty))
            {
               
               editBean.EditDate(dateRelease, DateRangeValues.DATESERVICE, generalParm, formattedDates);
               if(!generalParm.getStatus())
               {
                     message += " Date Released: " +  generalParm.getMessage() + ",";
                     screenReleaseDate = formattedDates.getEnteredDate(); 
               } 
               else
               {  
                     dbReleaseDate = formattedDates.getDatabaseFormat(); 
                     screenReleaseDate = formattedDates.getEnteredDate(); 
               }   

            }
        }

        if(claim.isDentalClaim())
        {
           var tooth = claim.getToothNumber();
           message += editBean.CheckData(tooth,"Tooth Number",EditBean.dataFieldRequirements.allnumeric);
 
        }

        if(claim.isVisionClaim())
        {
           var eyeWare = claim.getEyeware();
           message += editBean.CheckData(eyeWare,"Eyeware",EditBean.dataFieldRequirements.addr1);
 
        }

        if(claim.isDrugClaim())
        {
           var drug = claim.getDrugName();
           message += editBean.CheckData(drug,"Drug Name",EditBean.dataFieldRequirements.addr1);
 
        }
 
        // set formatted service date.
        claim.setDateService(forDatabaseServiceDate); 

       //var custId = customerBean.getCustid(); 
       // fix
       var custId = sessionBean.getCustId();

        if(custId == null )
        {
            message = "CI001: customer identification internal error";
            model.addAttribute("Claim", claim);
            sessionBean.SetMessage(message);
            model.addAttribute("message",message);
            return "layout";
        } 

        claim.setCustomerId(custId);  

        Boolean haveErrors = (message.length() > 0);

        message = "Invalid or missing " + message; 
    
        if(haveErrors)
        {
            claim.setDateService(forScreenServiceDate);
            if(claim.isMedicalClaim()) 
            { 
               claim.setDateConfine(screenConfineDate);
               claim.setDateRelease(screenReleaseDate);
            }
            // refill service list boxes;
            ServiceInterface(claim);  
            //
            model.addAttribute("Claim", claim);
            String MEMU_SUPPRESS_FLAG = "*";
            message = MEMU_SUPPRESS_FLAG + message;
            if(message.endsWith(",")) // remove trailing comma
            {
               message =  message.substring(0, message.length() - 01);
            }
            if(message.endsWith(", ")) // remove trailing comma
            {
               message =  message.substring(0, message.length() - 02);
            }
            sessionBean.SetMessage(message);
            model.addAttribute("message",message);
            return "layout";
        };

        if(claim.isMedicalClaim()) 
        { 
           claim.setDateConfine(dbConfineDate);
           claim.setDateRelease(dbReleaseDate);
        }
 

        //  set date added
        Date d = new Date(); // current
        SimpleDateFormat currentof = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
        var dateAdded = currentof.format(d);
        claim.setDateAdded(dateAdded);

        //* check adjustement status 
        var adjustingId = sessionBean.getAdjustingId(); 
        var adjustedId = sessionBean.getAdjustedId();  

        // if adjusted claim id is filled in this claim is an adjustment.
        String empty = "";
        var ClaimIsAdjustement = false;
        if(adjustedId != null && !adjustedId.equals(empty))
        {
             ClaimIsAdjustement = true;
        } 


        // waring: make sure all dates and mumeric fields are set so no sql errors.

        var tempTotalCharge = "0.0";
        claim.setTotalCharge(tempTotalCharge);

        var defaultDate = "1900-01-01"; 

        claim.setAdjustedDate(defaultDate);
        claim.setAdjustedClaimId("");
        claim.setAdjustingClaimId("");

        claim.setClaimStatus("Entered");

        var zero = "0.0";
         
        claim.setCoveredAmount(zero);
        claim.setBalanceOwed(zero);  
        claim.setPaymentAmount(zero);   

        // note: claim.Service populated by java script.
        // see: claimpage.js for details. 

        // set Plan
        claim.setPlanId(customerPlan); // for debug 

        /* Calculate coverd and owed amounts */
        costParm.setClaimType(claim.getClaimType());
        costParm.setPlan(claim.getPlanId());
        costParm.setService(claim.getService());

        costCalculator.CalculateCoveredCost(costParm);
        claim.setTotalCharge(costParm.getServiceCost());
        claim.setCoveredAmount(costParm.getCovered());
        claim.setBalanceOwed(costParm.getOwed());   

        claim.setLocation("");
        claim.setAdjustedClaimId("");
        claim.setAdjustingClaimId("");
        claim.setReferral("");
        claim.setPaymentAmount("0.0"); 
        claim.setPaymentDate(defaultDate);


        //* clear ununsed fields
        if(!claim.isMedicalClaim())
        {
            claim.setDateConfine(defaultDate);
            claim.setDateRelease(defaultDate);
        }
        if(!claim.isDentalClaim())
        {
            claim.setToothNumber("0");
        }
        if(!claim.isVisionClaim())
        {
           claim.setEyeware("");
        }
        if(!claim.isDrugClaim())
        {
           claim.setDrugName("");
        }
        //* end unused field clearings.

        //* set adjustment related data 
        if(ClaimIsAdjustement) 
        {
           // set claim status to adjustment and plug in adjusteId showing claim adjusted
           claim.setClaimStatus("Adjustment");
           claim.setAdjustedClaimId(adjustedId);
        } 
        
        // id="hiddenService" mapped to claim.service.
        var serve = claim.getService();
        if(serve != null)
        {
          claim.setService(serve);
        }
        /* debug */
        if(claim.getService() == null)
        {
           claim.setService("not set");
        }


        var claimId = "notSet";
        if(ClaimIsAdjustement)
        {
            //var adjustmentId = sessionBean.getAdjustingId();
            claimId = sessionBean.getNewClaimId();
            claim.setClaimIdNumber(claimId);  
            adjustingId = claimId; // used on stamp
        }
        else
        { 
            // generate a claim id 
            //
            // CL-MM-dd-yy-H:mm:ss
            SimpleDateFormat idfmt = new SimpleDateFormat("MM-dd-yy-hh:mm:ss");
            claimId = idfmt.format(d);
            claimId = "CL-" + claimId;
            claim.setClaimIdNumber(claimId);    
        }


        
       // set stamps 
       claim.setAddApp("E10");
       claim.setAddUser(sessionBean.getApplicationUser());

       claim.setUpdateApp("n/a");
       claim.setUpdateUser("n/a");
       

       // stamp claim  
       claim.setAddUserTime(sessionBean.GetCurrentDate());  
       
       // 1970 date. 0 = milliseconds 
       claim.setUpdateUserTime(sessionBean.getDefaultDate());
      
       //*= = = = = = = call server to add claim and check results - - - -  
       String prefix = urlPrefix;
       String url = prefix + "/claim"; 
      // claim add token - - - - - - - - - - - - - - - - - - - - - 
      var token = sessionBean.getToken();
      //var headers = new LinkedMultiValueMap<String,String>();  
      // header correction : 
      HttpHeaders headers = new HttpHeaders();
      headers.setContentType(MediaType.APPLICATION_JSON);
      // end
      headers.set("E20Token",token); 
      // - - - - - - - - - - - - - - - - - - - - - - - - - - - -
       HttpEntity<Claim> request = new HttpEntity<Claim>(claim, headers);  
      // - - - - - - - - - - - - - - - - - - - - - - - -  
      try
      {
         ResponseEntity<Claim> response = restTemplate.exchange(url,HttpMethod.POST,request,Claim.class);
         var error = response.getStatusCode() != HttpStatus.OK;
         if (error)
         {
            message = "Error in create claim status: " + response.getStatusCode();
            model.addAttribute("Claim", claim);
            sessionBean.SetMessage(message);
            model.addAttribute("message",message);
            return "layout";
         } 
      }
      catch(Exception e)
      {
         message = "Bad Request - Possible Expiration.";
         model.addAttribute("Claim", claim);
         sessionBean.SetMessage(message);
         model.addAttribute("message",message);
         return "layout";
      }
       //* - - - - - - - - - - - - - - - - - - - - - - - - - - - - - - - - - -
       //* if adjustment stamp the claim being adjusted with adjusted date and 
       //* this, the adjusting claim id number.

       if(ClaimIsAdjustement)
       { 
              Boolean success = StampAdjustedClaim(adjustingId, adjustedId, dateAdded);
              if(success)
              { 

                  sessionBean.SetMessage("Claim " + adjustingId + " adjusted " + adjustedId + ".");
                  //sessionBean.SetRedirect("/menu");  
                  //return "layout"; 

                  // set focus claim id
                  historyOperationBean.setFocusClaim(adjustingId);

                  // set Action for history screen
                  historyOperationBean.setAction("adjustment", adjustingId);

                  

                  // check Stay value and return to histroy if 'stay on'
                  var stayOnHistorySelected = historyOperationBean.isStayOn();
                  if(stayOnHistorySelected)
                  {
                     // go back to history if stay is on.
                     return "redirect:/history";
                  }  
                   return "redirect:/menu";
  

              }
              else
              {
                  // show eror situation.
                  sessionBean.SetMessage("Error: Could not stamp claim: " + adjustedId);
                  sessionBean.SetRedirect("/claim");  
                  model.addAttribute("message","Error: Could not stamp claim: "); 
                  return "layout";
              }
       } 

      //* == = = = = = = = = = = = = = = = = = = == = = = = == = = = = = = =

      /*

       set claim added message 
       redirect to menu using the session bean redirect field
       used for new claim addition not adjustments

      */  
        
        sessionBean.SetMessage("Claim " + claimId + " added."); 
        // menu controller will show and clear message from sessionBean.
         // set focus claim id
         historyOperationBean.setFocusClaim(claimId);

         // set Action for history screen
         historyOperationBean.setAction("New", claimId);
 

         // check Stay value and return to histroy if 'stay on'
         var stayOnHistorySelected = historyOperationBean.isStayOn();
         if(stayOnHistorySelected)
         {
            // go back to history if stay is on.
            return "redirect:/history";
         } 
         
         // Note: all screens returning to menu must use this logic
        // to setup the menu screen.
        
        message = sessionBean.GetMessage();
        String messageStyle = lightBean.getMessageStyle();
        String headerStyle = lightBean.getHeaderStyle();
        model.addAttribute("message",message);
        model.addAttribute("messageStyle",messageStyle);
        model.addAttribute("headerStyle",headerStyle);  

       return "redirect:/menu";
 
         
     }
 

     private void LoadServiceListBoxes(Claim claim, List<Service> serviceList)
     {                         
     
           var hasPriorService = !claim.getService().equals("");
           var priorService = claim.getService(); // extra var for readability.
           var firstInList = true;

           for (Service a : serviceList)
           {

                 var matchesName = a.getServiceName().trim().equals(priorService);
                 var serviceType = a.getClaimType().trim();
                 var matchesType = serviceType.equals(claim.getClaimType());
                 var serviceName = a.getServiceName().trim(); 
                 boolean atTop =  hasPriorService && matchesType && matchesName;
                 AddToListBox(serviceName, atTop, serviceType, claim);  
                 // default to first. will stay there service box not clicked. 
                 if(matchesType && !hasPriorService && firstInList)
                 {
                    // set claim service to first in service list for that claim type.
                    claim.setService(a.getServiceName().trim());
                    firstInList = false;
                 }
           } 
     }

     private void AddToListBox(String value, boolean addAtTop, String type, Claim claim)
     {
            // either add at top of list or at end of list.
            Integer position = 0; 
            switch(type)  
            {
               case "m" : position = (addAtTop) ? 0 : claim.medservices.size(); // number of elements
                          claim.addMed(value, position); 
                          break;
               case "d" : position = (addAtTop) ? 0 : claim.denservices.size(); // number of elements
                           claim.addDen(value, position); 
                           break;
               case "v" : position = (addAtTop) ? 0 : claim.visservices.size(); // number of elements
                           claim.addVis(value, position); 
                           break;
               case "x" : position = (addAtTop) ? 0 : claim.drgservices.size(); // number of elements
                           claim.addDrg(value, position); 
                           break; 
            }  

     }
               

     private boolean  StampAdjustedClaim(String adjustingId, String adjustedId, String dateAdded)
     { 

         //*= = = = = = = call server to add custome and check results - - - -  
         String prefix = urlPrefix;
         String url = prefix + "/stampClaim/" + adjustedId;   

         StampData stampData = new StampData(); // not autowired
         stampData.setAdjustingClaimIdNumber(adjustingId);
         stampData.setAdjustedClaimIdNumber(adjustedId);
         stampData.setAdjustmentDate(dateAdded);
         var custId = sessionBean.getCustId();
         stampData.setCustId(custId);
          // stamp token - - - - - - - - - - - - - - - - - - - - - 
          var token = sessionBean.getToken();
          //var headers = new LinkedMultiValueMap<String,String>();  
          // header correction : 
          HttpHeaders headers = new HttpHeaders();
          headers.setContentType(MediaType.APPLICATION_JSON);
          // end
          headers.set("E20Token",token); 
         // stamp information  - - - - - - - - - - - - - - - - - - - - - 
        
        // stamp customer 

        // sql is update add stamps are left unchanged

        // set stamps 
        stampData.setUpdateApp("E10");
        stampData.setUpdateUser(sessionBean.getApplicationUser());
        
        // yyyy-mm-dd current date. 
        stampData.setUpdateUserTime(sessionBean.GetCurrentDate()); 
         // - - - - - - - - - - - - - - - - - - - - - - - - - - - 
         HttpEntity<StampData> request = new HttpEntity<StampData>(stampData, headers);  
         // - - - - - - - - - - - - - - - - - - - - - - - -  
         try
         {
            ResponseEntity<StampData> response = restTemplate.exchange(url,HttpMethod.PUT,request,StampData.class);
            var error = response.getStatusCode() != HttpStatus.OK;
            if (error)
            {
               return false;
            } 
         }
         catch(Exception e)
         {
            // for timeout or bad request.
            return false;
         }
         return true;
     }

     public String  parking()
     {
        claim.getClaimDescription();
        sessionBean.SetRedirect("/menu"); // for compile.
        return "layout";
     }
     
    
}
