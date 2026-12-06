package p20.e10insurance.e10insurance.Beans;  
  
import org.springframework.beans.factory.annotation.Value;  
import org.springframework.stereotype.Component;
import org.springframework.web.context.annotation.SessionScope;
 
import java.util.Date; 
import java.util.TimeZone;
import java.text.SimpleDateFormat;
import java.time.Instant; 
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.ZoneOffset;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter; 
 
@Component
@SessionScope
public class SessionBean  
{ 
    /*  1. Tracks state (signedIn) to decide which links to display.
        2. Holds customer names to display when signed in.
        3. Holds non-default message to display for screens in 'message field'.
        4. Gets current date for splash screen.
        5. holds style instructions for screens.
        6. holds jwt  verification values
    */

    /* style logic description 

        1. no styling colors by default - black background 

        2. user clicks 'style' link and then 'color' link
           that causes a 'SceeenStyle' object to be registered for that screen
           o screen reloads with new values by two seperate sets of code:
             a. outline, solid, picture is read from html directly to set divClass.
                 th:if th:unless will set one of two divs.
             b. (outline, solid) color sent to html via hidden fields
                when screen (resets colors/style or reloads)
                and java script takes care of reading the hidden fields
                to apply the color changes.
                
        3. screen initial display will
           use a and b above to properly set screen colors.
        4. settins screen: default will clear all screen style 
           objets for a once again black background. 
           CSS variables set by java script:
           --user-color  ; background/border
           --label-color ; appropriate label color for background
           --h-color     ; header color best suited to background selected.
    */
 
    private Boolean SignedIn;
    private Boolean AdminSignedIn;
    private String CustomerFirstName;
    private String CustomerLastName;  
    private String Message; 
    public String Redirect;
    private String custId;
    private String adjustedId;
    private String adjustingId;
    private String copyClaimId;
    private String MessageDetail; 
    private Boolean plansLoaded;
    private Boolean servicesLoaded; 
    private String pass1; 
    private String token; 
    private String tokenHeaderName;
    private String appsLink;
    private String startLink;
    private String screen;
    private String planName;
    private String confirmPlanDelete;
    private String serviceName; 
    private String confirmServiceDelete;
    private String adminAuthLevel;
    private String applicationUser;
    private String queryString;
    private String customerListCustId;

    private String claimDetail;
    private String claimSummary;
    private String showStamps;
    private String pinCustId;
    private String pinLit;
    private String showStampLit; 

    private String claimId;
    private String paymentsClaimId;

    private String selectedUserCustId; 
    private String selectedUserCustName;

    private String newClaimId;
    

    @Value("${E10TokenHeaderName:notSet}")
    String E10TokenHeaderName;  

    SessionBean()
    {
        this.SignedIn = false;
        this.Message = "";
        this.Redirect = "";
        this.CustomerFirstName = "";
        this.CustomerLastName = ""; 
        this.plansLoaded = false;
        this.servicesLoaded = false; 
        this.token = "";
        this.tokenHeaderName = E10TokenHeaderName;
        this.screen = "";
        this.adminAuthLevel = "none";
        this.applicationUser = "";
        this.queryString = "notSet";   
        this.customerListCustId = ""; 
        this.claimDetail = "No";
        this.claimSummary = "No";
        this.showStamps = "No";
        this.pinCustId = "";
        this.pinLit = "";
        this.showStampLit = ""; 
        this.claimId = "";
        this.paymentsClaimId = "";
        this.selectedUserCustId = ""; 
        this.selectedUserCustName = "";
        this.newClaimId = "";
    } 

    public void setNewClaimId(String claimId) {
        this.newClaimId = claimId;
    }
    public String getNewClaimId() {
        return this.newClaimId;
    }


    public void setSelectedUserCustId(String selectedUserCustId)
    {
        this.selectedUserCustId = selectedUserCustId;
    }
    public String getSelectedUserCustId() {

        return this.selectedUserCustId;
    }

    
    public void setSelectedCustomerName(String name)
    {
        this.selectedUserCustName = name;
    }
    public String getSelectedUserCustName() {

        return this.selectedUserCustName;
    }
    
    
    public void setPaymentsClaimId(String claimId)
    {
        this.paymentsClaimId = claimId;
    }
    public String getPaymentsClaimId()
    {
        return this.paymentsClaimId;
    }
    public void setClaimDetail(String value)
    {
         this.claimDetail = value;
    }

    public String getClaimDetail()
    {
        return this.claimDetail;
    }

    public void setClaimSummary(String value)
    {
        this.claimSummary = value;
    }

    public String getClaimSummary()
    {
        return this.claimSummary;
    }

    public void setShowStamps(String value)
    {
        this.showStamps = value;
    }

    public String getShowStamps()
    {
        return this.showStamps;
    }
    
    public void setPinCustId(String value)
    {
        this.pinCustId = value;
    }
    public String getPinCustId()
    {
        return this.pinCustId;
    }

    public void setPinLit(String value) 
    {
         this.pinLit = value;
    }

    public String getPinLit()
    {

        return this.pinLit;

    } 

    public void setShowStampLit(String value)
    {
        this.showStampLit = value;
    }

    public String getShowStampLit()
    {
        return this.showStampLit;
    }

    public void setCustomerListCustId(String customerId)
    {
        this.customerListCustId = customerId;
    }

    public String getCustomerListCustId()
    {
        return this.customerListCustId;
    }

    /* parking   
    private int GetTimeAdjustment()
    {
        int adj = 0;
        try 
        {
            var input = E10TimeAdjustment;
            adj = Integer.parseInt(input);
        }
        catch (Exception e)
        {
             System.out.println("could not parse E10TimeAdjustment = + E10TimeAdjustment");
        }

        return adj;
    }
    */
    public String getDefaultDate() 
    {
        //
        // ref: 
        // https://stackoverflow.com/questions/7895171/java-date0-is-not-1-1-1970
         SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
         sdf.setTimeZone(TimeZone.getTimeZone("UTC"));
         String defaultDate = sdf.format(new Date(0)); //1970-01-01-00:00:00
         return defaultDate;
    }

    public void setQueryString(String queryString)
    {
        this.queryString = queryString;
    }

    public String getQueryString()
    {
        return this.queryString;
    }

    public void setApplicationUser(String applicationUser)
    {
        this.applicationUser = applicationUser;
    }

    public String getApplicationUser()
    {
        return this.applicationUser;
    }

    public void setAdminAuthLevel(String authLevel)
    {
        this.adminAuthLevel = authLevel;
    }

    public String getAdminAuthLevel()
    {
        return this.adminAuthLevel;
    }

    public void setScreen(String screen)
    {
        this.screen = screen;
    }
    public String getScreen()
    {
        return this.screen;
    }

    public void setPlanName(String planName)
    {
        this.planName = planName;
    }

    public String getPlanName()
    {
        return this.planName;
    }

    public void setClaimId(String claimId) 
    {
        this.claimId = claimId;
    }

    public String getClaimId()
    {
        return this.claimId;
    }

    
    public String GetCurrentDateForStartScreen()
    {     
        
        // for start screen
        DateTimeFormatter format = DateTimeFormatter.ofPattern("MMMM d yyyy h:mm a");  
         // use zoned time pacific standard time PST.
         String pacificTime = "UTC-7";
         ZoneId zoneId = ZoneId.of(pacificTime);
         ZonedDateTime zonedDateTime = ZonedDateTime.now(zoneId);
         String output = zonedDateTime.format(format);  
         return output;
    } 

 
    
    public String GetCurrentDate()
    {   
        // for data base datestamps

        // acceptable db format
        // ref:
        // https://howtodoinjava.com/java/date-time/zoneddatetime-class/

      
        /* parking  
        ZoneId zoneId = ZoneId.of("America/Los_Angeles"); 
        LocalDate localDate = LocalDate.now();
        LocalTime localTime = LocalTime.now();
        ZonedDateTime zonedDateTime = ZonedDateTime.of(localDate, localTime, zoneId); 
 
        String output = zonedDateTime.format(dbFormat);  
        return output;
        end parking */

        /* use utc offsets to calcuate west coast timestamp  */
        /*
         * https://stackoverflow.com/questions/308683/how-can-i-get-the-current-date-and-time-in-utc-or-gmt-in-java
         */


        // UTC time
        Instant instant = Instant.now();
        LocalDateTime localDateTime = LocalDateTime.now();
        // calculate the difference between them in hours
        int currentHour = localDateTime.getHour();
        int utcHour = instant.atZone(ZoneOffset.UTC).getHour();
        int diff = 0;
        int westOffset = 0; 
        //
        if (utcHour == 0)
        {
            utcHour = 24;
        }
        if (utcHour >=  currentHour)
        {
            diff = utcHour - currentHour;
            westOffset = 7 - diff;
        }
        else
        {
            diff = 24 - currentHour + utcHour;
            westOffset = 7 - diff;
        }
        LocalDateTime westCoastTime = localDateTime.minusHours(westOffset);
        //
        DateTimeFormatter dbFormat = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");  
        String output = westCoastTime.format(dbFormat);  
        return output; 
    } 

   
    public String GetTokenHeaderName()
    {
        return this.tokenHeaderName;
    }
    

    public String GetRedirect()
    {
        // return rdirect and 'clear' field if true passed. allows reading first.

        String value = this.Redirect; 
       
        return value;
    }
    public void SetRedirect(String value)
    {
        this.Redirect = value;
    }

    public void SetMessage(String value)
    {
        this.Message = value;
    }

    public void SetMessageFirst(String value)
    {
        // used in admin only set the first error message
        // in series of edits - helper function - 
        if(this.Message.equals(""))
        {
            this.Message = value;
        }
    }

    public String GetMessage()
    {
        return this.Message;
    }

    public boolean GetSignedIn()
    {
        return SignedIn;
    }

    public boolean GetSignedOut()
    {
        return !SignedIn;
    }

    public void SetSignedIn(boolean SignedIn)
    {
        this.SignedIn = SignedIn;
        if(SignedIn == false)
        {
            this.CustomerFirstName = "";
            this.CustomerLastName = "";
        }
    }

    public void SetCustomerNames(String FirstName, String LastName)
    {
        this.CustomerFirstName = FirstName;
        this.CustomerLastName = LastName;
    }

    public String GetCustomerName()
    {
        return " " + this.CustomerFirstName + " " + this.CustomerLastName;
    }

    public void setCustId(String custId)
    {
        this.custId = custId;
    }

    public String getCustId()
    {
        return custId;
    }

    public String getAdjustedId()
    {
        return adjustedId;
    }

    public void setAdjustedId(String adjustedId)
    {
        this.adjustedId = adjustedId;
    }

    public String getAdjustingId()
    {
        return adjustingId;
    }

    public void setAdjustingId(String adjustingId)
    {
        this.adjustingId = adjustingId;
    }

    public void setMessageDetail(String messageDetail)
    {
        this.MessageDetail = messageDetail;
    }

    public String getMessageDetail()
    {
        return MessageDetail;
    } 
 

    public void setPlansLoaded(boolean value)
    {
        plansLoaded = value;
    }

    public boolean  arePlansLoaded()
    {
        return plansLoaded;
    }

    public void setSevicesLoaded(boolean value)
    {
        servicesLoaded = value;
    }

    public boolean areServicesLoaded()
    {
        return servicesLoaded;
    }

    public void setCopyId(String claimId)
    {
        this.copyClaimId = claimId;
    }

    public String getCopyId()
    {
        return this.copyClaimId;
    }
 
    public void setAdminSignedIn(boolean signedin)
    {
        this.AdminSignedIn = signedin;
    }

    public boolean isAdminSignedIn()
    {
        return this.AdminSignedIn;
    }

    public void setPass1(String pass1)
    {
        this.pass1 = pass1;
    }

    public String getPass1()
    {
        return pass1;
    }
 
    public void setToken(String token)
    {
        this.token = token;
    }
    
    public String getToken() {
        return token;
    }

    public void setAppsLink(String appsLink) {
        this.appsLink = appsLink;
    }
    
    public String getAppsLink()  {

        if (queryString.equals("notSet") == false)
        {
            String qSyntax = "?q=";
            String link =  appsLink  + qSyntax + queryString;
            return link;
           
        }

        return appsLink;
    }

    public void setStartLink(String startLink) {
        this.startLink = startLink;
    }

    public String getStartLink() {
         return startLink;
    }

    public void setConfirmPlanDelete(String value) {

        this.confirmPlanDelete = value;
    }

    public String getConfirmPlanDelete() {

        return this.confirmPlanDelete;
    }

    public String getServiceName()
    {
        return this.serviceName;
    }

    public void setServiceName(String serviceName)
    {
        this.serviceName = serviceName;
    }

   
    public void setConfirmServiceDelete(String value) {

        this.confirmServiceDelete = value;
    }

    public String getConfirmServiceDelete() {

        return this.confirmServiceDelete;
    }
}