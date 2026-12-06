package p20.e10insurance.e10insurance.Controllers;
 
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model; 
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;

import p20.e10insurance.e10insurance.Beans.ColorBean;
import p20.e10insurance.e10insurance.Beans.SessionBean;   

@Controller
public class StyleController {

     
    SessionBean sessionBean; 
 
    ColorBean colorBean;

    StyleController(SessionBean sessionBean,
       ColorBean colorBean
    )
    {
     this.sessionBean = sessionBean;
     this.colorBean = colorBean;
    }
      

    @RequestMapping(value = "/style", method = RequestMethod.GET)  
    public String Style(Model model) 
    { 
         var screen = sessionBean.GetRedirect(); // do not clear rdirect field.
         if(!colorBean.showStyleLink())
         {
             return "layout";
         }
         var action = "nextStyle";    
         colorBean.setStyle(screen, action);
         // set redirect for controllers 
         sessionBean.SetRedirect(screen);
         // redirect back to current screen so it's controller can be called to
         // load screen model.
         var destination = "redirect:" + screen;
         return destination; 
    }

    @RequestMapping(value = "/currentstyle", method = RequestMethod.GET)  
    public String CurrentStyle(Model model) 
    { 
         var screen = sessionBean.getScreen();  
         // did current screen have a style ?
          var currentScreenStyle = colorBean.FindCurrentStyle();
          if (currentScreenStyle != null)
          { 
               // yes, reset style to one used before light mode
               var action = "currentStyle";    
               colorBean.setStyle(screen, action);
          } 
         // set redirect for controllers 
         sessionBean.SetRedirect(screen);
         // redirect back to current screen so it's controller can be called to
         // load screen model.
         var destination = "redirect:" + screen;
         return destination; 
    }

    
    @RequestMapping(value = "/color", method = RequestMethod.GET)  
    public String Color(Model model) 
    {
        String screen = sessionBean.GetRedirect(); // do not clear rdirect field.
        String action = "nextColor";     
        colorBean.setStyle(screen, action);
         // redirect back to current screen so it's controller can be called to
         // load screen model.
         var destination = "redirect:" + screen;
         return destination;
    } 
    
}
