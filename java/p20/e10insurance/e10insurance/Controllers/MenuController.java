package p20.e10insurance.e10insurance.Controllers;
 
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;

import p20.e10insurance.e10insurance.Beans.ColorBean;
import p20.e10insurance.e10insurance.Beans.LightBean;
import p20.e10insurance.e10insurance.Beans.SessionBean;

@Controller
public class MenuController {
 
    private final SessionBean sessionBean;

    private final LightBean lightBean;

    private final ColorBean colorBean;

    MenuController(SessionBean sessionBean, LightBean lightBean, ColorBean colorBean) {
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

   

    // shows messages prefixed by asterisk only.

    @RequestMapping(value = "/menu", method = RequestMethod.GET)
    public String ShowMenu(Model model,

          @ModelAttribute("message") String message,
          @ModelAttribute("messageStyle") String messageStyle,
          @ModelAttribute("redirect") String redirect,  
          @ModelAttribute("bodyStyle") String bodyStyle

    )
    {
        // explaination: we want success and system error messages to show up
        // on the other hand edit messages should not so we use * to hide the
        // edit messages.
        
         message = sessionBean.GetMessage();
         messageStyle = lightBean.getMessageStyle();
        
        var nothing = "";
        final var MINIMUM_LENGTH = 5; // arbitrary number!
        final var HIDE_INDICATOR = "*";

        if(message != null && !message.equals(""))
        {
            if(message.length() > MINIMUM_LENGTH && message.startsWith(HIDE_INDICATOR))
            {
                message = nothing; // if message has (*) suppress it.
            } 

        }
        else
        {
            message = nothing;
        }

        sessionBean.setScreen("/menu");
        sessionBean.SetMessage(message);
        sessionBean.SetRedirect("/menu");

          // added for upgrade must pass variables directly to layout template
        redirect = "/menu";
        bodyStyle = lightBean.getBodyStyle();
        // end of added fields

        SetLinkAndScreen(model, "/menu");

        return "layout";

    }
    
}
