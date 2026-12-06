package p20.e10insurance.e10insurance.Controllers;  
import p20.e10insurance.e10insurance.Beans.ColorBean;
import p20.e10insurance.e10insurance.Beans.LightBean;
import p20.e10insurance.e10insurance.Beans.SessionBean;
 
 
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

import jakarta.servlet.http.HttpServletRequest; 
 

@Controller
public class GeneralControllers { 
 
    /* topmost menu driver for app */ 

    //https://exceptionshub.com/why-is-my-spring-autowired-field-null.html

    

    @Value("${E10AppsLink:notSet}")
    String appsLink;

     
    @Value("${E10StartLink:notSet}")
    String startLink;
 
    private  SessionBean sessionBean;  
     
    private  LightBean lightBean; 
     
    private  ColorBean colorBean;

    public GeneralControllers(

        SessionBean sessionBean,
        LightBean   lightBean,
        ColorBean   colorBean)
     {

        this.sessionBean = sessionBean;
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

   
 
    @RequestMapping(value = "/")   
    public String Splash(Model model, @RequestParam(defaultValue = "noParm", required = false) String q,

           @ModelAttribute("bodyColor") String bodyColor, 
           @ModelAttribute("messageColor") String messageColor,
           @ModelAttribute("startLinkStyle") String startLinkStyle,
           @ModelAttribute("startTextStyle") String startTextStyle, 
           @ModelAttribute("currentDateForStartScreen") String currentDateForStartScreen,
           @ModelAttribute("appsLink") String appsLink,  
           @ModelAttribute("startLink") String startLink,
           @ModelAttribute("bodyStyle") String bodyStyle)
 
{    

        if (q != null)
        {
            sessionBean.setQueryString(q);
        }

        sessionBean.setAppsLink(appsLink);
        sessionBean.setStartLink(startLink);  
        sessionBean.SetRedirect("/start");
        sessionBean.setScreen("/start");  

        // fix for security patch 
        /* 3.0.12 patch
          ref https://github.com/thymeleaf/thymeleaf/issues/816
           */

        String lightMode = lightBean.getLightMode();

        bodyColor = lightBean.getBodyColor();
        String literalColor = lightBean.getLiteralColor();
        String headerColor = lightBean.getHeaderColor();
        messageColor = lightBean.getMessageColor();

        String headerStyle = lightBean.getHeaderStyle();
        startLinkStyle = lightBean.getStartLinkStyle();
        startTextStyle = lightBean.getStartTextStyle();
 

        currentDateForStartScreen = sessionBean.GetCurrentDateForStartScreen();
        // end of security patch fixes 

        // added for upgrade must pass variables directly to layout template
        //String redirect = sessionBean.GetRedirect();
        String redirect = "/start";
        bodyStyle = lightBean.getBodyStyle();
        // end of added fields

        // link fields (include on layout link.html)
        /*
        
            signedIn
            navbarClass
            navClass
            optionalStyle
            showStyleLink
            styleLink
            colorLink
            showColorLink
            custId
            customerName 
        */

        Boolean signedIn = sessionBean.GetSignedIn();
        Boolean signedOut = (signedIn) ? false : true;

        String navbarClass = lightBean.getNavbarClass();
        String navClass = lightBean.getNavClass(); 
        String optionalStyle = lightBean.getOptionalStyle("navajowhite","dodgerblue");
  
        String message = sessionBean.GetMessage();

        /* interbean dependencies are null temp bypass */
        
        Boolean showStyleLink = colorBean.showStyleLink();
        String styleLink = colorBean.getStyleLink();
        Boolean showColorLink = colorBean.showColorLink();
        String colorLink = colorBean.getColorLink();
        String custId = sessionBean.getCustId();
        String customerName = sessionBean.GetCustomerName(); 

        String startScreenDate = sessionBean.GetCurrentDateForStartScreen();
 

        /* handle booleans   

        String tsignedIn = (signedIn) ? "Yes" : "No"; 
        String tshowStyleLink = (showStyleLink) ? "Yes" : "No";
        String tshowColorLink = (showColorLink) ? "Yes" : "No"; */

        /* add attributes */


        model.addAttribute("headerStyle",headerStyle);
        model.addAttribute("literalColor",literalColor);
        model.addAttribute("headerColor",headerColor); 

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

        model.addAttribute("startTextStyle", startTextStyle);
        model.addAttribute("startLinkStyle", startLinkStyle);

        model.addAttribute("appsLink",appsLink);
        model.addAttribute("startLink", startLink);

        model.addAttribute("signedOut",signedOut);
        model.addAttribute("signedIn",signedIn);

        model.addAttribute("message",message); // messageStyle ??

        model.addAttribute("startScreenDate",startScreenDate); 

        model.addAttribute("lightMode",lightMode);

        // ** alert ** 
        // every controller has to set redirect so
        // layout can select screen since it no longer reads the bean
        // due to the upgrade changes 

        model.addAttribute("redirect",redirect);

        return "layout";
    }

    @RequestMapping(value = "/start") 
    public String start(Model model, @ModelAttribute("bodyColor") String bodyColor,
           @ModelAttribute("literalColor") String literalColor,
           @ModelAttribute("headerColor") String headerColor, 
           @ModelAttribute("headerStyle") String headerStyle,
           @ModelAttribute("messageColor") String messageColor,
           @ModelAttribute("startLinkStyle") String startLinkStyle,
           @ModelAttribute("startTextStyle") String startTextStyle, 
           @ModelAttribute("currentDateForStartScreen") String currentDateForStartScreen, 
           @ModelAttribute("appsLink") String appsLink,  
           @ModelAttribute("startLink") String startLink,
           @ModelAttribute("redirect") String redirect,  
           @ModelAttribute("bodyStyle") String bodyStyle)
    {    

        sessionBean.setAppsLink(appsLink);
        sessionBean.setStartLink(startLink);
        sessionBean.SetSignedIn(false); 
        sessionBean.setScreen("/start");
        sessionBean.SetRedirect("/start"); 

         // fix for security patch 
        /* 3.0.12 patch
          ref https://github.com/thymeleaf/thymeleaf/issues/816
           */

        bodyColor = lightBean.getBodyColor();
        literalColor = lightBean.getLiteralColor();  
        headerStyle = lightBean.getHeaderStyle();
        headerColor = lightBean.getHeaderColor();
        messageColor = lightBean.getMessageColor();

        startLinkStyle = lightBean.getStartLinkStyle();
        startTextStyle = lightBean.getStartTextStyle();

        String lightMode = lightBean.getLightMode();

        currentDateForStartScreen = sessionBean.GetCurrentDateForStartScreen();
        // end of security patch fixes 
 
        redirect = sessionBean.GetRedirect(); 
        bodyStyle = lightBean.getBodyStyle(); 

        model.addAttribute("headerStyle",headerStyle);
        model.addAttribute("literalColor",literalColor);
        model.addAttribute("headerColor",headerColor); 
        
        model.addAttribute("startTextStyle", startTextStyle);
        model.addAttribute("startLinkStyle", startLinkStyle);

        model.addAttribute("appsLink",appsLink);
        model.addAttribute("startLink", startLink); 

        model.addAttribute("startScreenDate",currentDateForStartScreen); 

        model.addAttribute("lightMode",lightMode);

        SetLinkAndScreen(model,"/start");

        return "layout";
    }

     @RequestMapping(value = "/notverified")
    public String notverified()
    {   
        sessionBean.setAppsLink(appsLink);
        sessionBean.setStartLink(startLink);
        sessionBean.SetSignedIn(false); 
        sessionBean.setScreen("/notverified");
        sessionBean.SetRedirect("/notverified"); 
        return "layout";
    }

    @RequestMapping(value = "/construction")
    public String construction()
    {   
        // show under construction screen 
        sessionBean.setScreen("/construction");
        sessionBean.SetRedirect("/construction"); 
        return "layout";
    }

    
    @RequestMapping(value = "/switch")
    public String LightSwitch(HttpServletRequest request) 
    {    
        String lightMode = lightBean.FlipTheSwitch(); 
        if (lightMode == "Light")
        {
             colorBean.StoreScreenStyleObjects();
        }
        if (lightMode == "Dark")
        {
             colorBean.RetrieveScreenStyleObjects();
        }   
        // currentStyle will read screen from sessionBean.getScreen()
        // set by each screen to know where to return to.
        return "redirect:currentstyle"; 
    }

    
    @RequestMapping(value = "/menu")
    public String menu() 
    {  
        sessionBean.setScreen("/menu");
        sessionBean.SetRedirect("/menu");
        return "layout";
    }

    @RequestMapping(value = "/classic")
    public String classic(Model model, @ModelAttribute("headerStyle") String headerStyle,
           @ModelAttribute("literalStyle") String literalStyle,
           @ModelAttribute("grayBlueStyle") String grayBlueStyle) 
    { 
        
        sessionBean.setScreen("/classic");
        sessionBean.SetRedirect("/classic");

        // support security fix

        headerStyle = lightBean.getHeaderStyle();
        literalStyle = lightBean.getLiteralStyle();
        grayBlueStyle = lightBean.getOptionalStyle("gray", "blue");

        //String classicheaderstyle = lightBean.getClassicHeaderStyle();
        //String classicfooterstyle = lightBean.getClassicFooterStyle();
 
        model.addAttribute("headerStyle",headerStyle);
        model.addAttribute("literalStyle", literalStyle);
        model.addAttribute("grayBlueStyle", grayBlueStyle);

        /* links */ 

        Boolean signedIn = sessionBean.GetSignedIn();
        Boolean signedOut = (signedIn) ? false : true;

        String navbarClass = lightBean.getNavbarClass();
        String navClass = lightBean.getNavClass(); 
        String optionalStyle = lightBean.getOptionalStyle("navajowhite","dodgerblue");
     
        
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
     

        SetLinkAndScreen(model, "/classic");

        return "layout";
    }

    @RequestMapping(value = "/fullmenu")
    public String fullmenu() 
    { 
        sessionBean.SetRedirect("/fullmenu");
        return "layout";
    }

    @RequestMapping(value = "/info")
    public String info(Model model,@ModelAttribute("headerStyle") String headerStyle,
           @ModelAttribute("literalStyle") String literalStyle) 
    {
        
        sessionBean.setScreen("/info");
        sessionBean.SetRedirect("/info");

          // support security fix

        headerStyle = lightBean.getHeaderStyle();
        literalStyle = lightBean.getLiteralStyle();

        model.addAttribute("redirect","/info");
        model.addAttribute("headerStyle",headerStyle);
        model.addAttribute("literalStyle",literalStyle); 

        SetLinkAndScreen(model,"/info");

           
        return "layout";
    }

    @RequestMapping(value = "/settings")
    public String settings() 
    {
        
        sessionBean.SetRedirect("/settings");
        return "layout";
    }
 

    @RequestMapping(value = "/about")
    public String about(Model model, @ModelAttribute("headerStyle") String headerStyle,
           @ModelAttribute("textStyle") String textStyle) 
    {
        
        sessionBean.setScreen("/about");
        sessionBean.SetRedirect("/about");

           // support security fix

        headerStyle = lightBean.getHeaderStyle();
        textStyle = lightBean.getTextStyle();

        model.addAttribute("textStyle",textStyle);
        model.addAttribute("headerStyle",headerStyle);
        model.addAttribute("redirect","/about");

        SetLinkAndScreen(model, "/about");
        return "layout";
    }

   

    @RequestMapping(value = "/signout")
    public String signout(Model model) 
    { 
        sessionBean.SetCustomerNames("", "");
        sessionBean.SetSignedIn(false); 
        sessionBean.SetRedirect("/start");

        
        String headerStyle = lightBean.getHeaderStyle();   
        String startLinkStyle = lightBean.getStartLinkStyle();
        String startTextStyle = lightBean.getStartTextStyle(); 

        model.addAttribute("headerStyle",headerStyle);
        model.addAttribute("startTextStyle", startTextStyle);
        model.addAttribute("startLinkStyle", startLinkStyle); 
 
        String startScreenDate = sessionBean.GetCurrentDateForStartScreen();
        
        model.addAttribute("startScreenDate",startScreenDate); 

        SetLinkAndScreen(model, "/start");

        return "layout";
    }


     
 



}