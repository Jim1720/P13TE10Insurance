package p20.e10insurance.e10insurance.Controllers;
 
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod; 

import p20.e10insurance.e10insurance.Beans.AuthUser;
import p20.e10insurance.e10insurance.Beans.ColorBean;
import p20.e10insurance.e10insurance.Beans.LightBean;
import p20.e10insurance.e10insurance.Beans.SessionBean; 

@Controller
public class VerificationController {
     
    private AuthUser authUser;  
     
    private SessionBean sessionBean; 

    private ColorBean colorBean;

    private LightBean lightBean;

    VerificationController(AuthUser authUser,
      SessionBean sessionBean,
      ColorBean colorBean,
      LightBean lightBean
    )
    {
        this.authUser = authUser;
        this.sessionBean = sessionBean;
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

   
    
    @RequestMapping(value = "/signin0", method = RequestMethod.GET)
    public String signin0(Model model) 
    {   
        // 'start' link click come here and 
        // verify user if not verified and then
        // continue to signin screen... 

        String check = sessionBean.getApplicationUser();
        String screen = "signin";
        if (check == null || check.equals(""))
        { 
           String queryString = sessionBean.getQueryString();
           boolean verified = authUser.VerifyUser(queryString);  
           if (verified == false)
           {
                SetLinkAndScreen(model, "/notverified");
                screen = "notverified";
           } 
        }  

         if(screen.equals("signin"))
         {
            // here we call a controler to process signin
            return "redirect:/signin";
         } 

         sessionBean.SetRedirect("/notverified");
         sessionBean.setScreen("/notverified");
         SetLinkAndScreen(model, "/notverified");
         return "layout"; 
    }

    @RequestMapping(value = "/register0", method = RequestMethod.GET)
    public String register0(Model model) 
    {   
         // 'register' link click come here and 
        // verify user if not verified and then
        // continue to signin screen... 

        String check = sessionBean.getApplicationUser();
        String screen = "register";
        if (check == null || check.equals(""))
        { 
           String queryString = sessionBean.getQueryString();
           boolean verified = authUser.VerifyUser(queryString);  
           if (verified == false)
           {
              SetLinkAndScreen(model, "/notverified");
              screen = "notverified";
           } 
        }  

         if(screen.equals("register"))
         {
            // here we call a controler to process register
            return "redirect:/register";
         } 

         sessionBean.SetRedirect("/notverified");
         sessionBean.setScreen("/notverified");  
         SetLinkAndScreen(model, "/notverified");
         return "layout"; 
    }

    @RequestMapping(value = "/admin0", method = RequestMethod.GET)
    public String admin0(Model model) 
    {   
         // 'admin' link click come here and 
        // verify user if not verified and then
        // continue to signin screen... 

        String check = sessionBean.getApplicationUser();
        String screen = "admin";
        if (check == null || check.equals(""))
        { 
           String queryString = sessionBean.getQueryString();
           boolean verified = authUser.VerifyUser(queryString);  
           if (verified == false)
           {
              SetLinkAndScreen(model, "/notverified");
              screen = "notverified";
           } 
        }  

         if(screen.equals("admin"))
         {
            // here we call a controler to process admin
            return "redirect:/admin";
         } 

         sessionBean.SetRedirect("/notverified");
         sessionBean.setScreen("/notverified");  

         SetLinkAndScreen(model, "/notverified");
         return "layout"; 
    }
}
