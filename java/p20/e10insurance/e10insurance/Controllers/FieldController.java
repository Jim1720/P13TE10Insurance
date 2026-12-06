package p20.e10insurance.e10insurance.Controllers;
 
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;

import p20.e10insurance.e10insurance.Beans.ColorBean;
import p20.e10insurance.e10insurance.Beans.LightBean;
import p20.e10insurance.e10insurance.Beans.SessionBean;
import p20.e10insurance.e10insurance.Models.FieldControl; 

@Controller
public class FieldController {

     
    private final SessionBean sessionBean;  
          
    private final LightBean lightBean;  

    private final ColorBean colorBean;
 
    FieldControl fieldcontrol;
  
    FieldController(SessionBean sessionBean,
                  ColorBean colorBean,
                  LightBean lightBean)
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

   

    @RequestMapping(value = "/fieldcontrol", method = RequestMethod.GET)
    public String signin(Model m, @ModelAttribute FieldControl fieldcontrol)
    {  

        SetLinkAndScreen(m, "/fieldcontrol");

        String currentFieldSetting = lightBean.getInputFieldSetting();
        fieldcontrol.setFieldSetting(currentFieldSetting);
        //
        m.addAttribute("fieldcontrol", fieldcontrol);  

        m.addAttribute("headerStyle", lightBean.getHeaderStyle());
        m.addAttribute("labelStyle",lightBean.getLabelStyle());
        m.addAttribute("textStyle",lightBean.getTextStyle()); 

        SetLinkAndScreen(m, "/fieldcontrol");

        sessionBean.SetRedirect("/fieldcontrol");
        sessionBean.setScreen("/fieldcontrol");
        return "layout";
    }

    
    @RequestMapping(value = "/fieldcontrol", method = RequestMethod.POST)  
    public String SigninProcess(Model model, @ModelAttribute FieldControl fieldcontrol) 
    {
         
        // update input field value in the light bean.
        lightBean.setInputFieldSetting(fieldcontrol.getFieldSetting());

        sessionBean.SetRedirect("/menu");
        sessionBean.setScreen("/menu");

        
        SetLinkAndScreen(model, "/menu");
        return "layout";
         
    }    
    
}
