package p20.e10insurance.e10insurance.Beans;

import org.springframework.stereotype.Component;
import org.springframework.web.context.annotation.SessionScope;

@Component
@SessionScope 
public class LightBean { 

   private String lightMode = "Dark";

   private String headerColor = "";
   private String litColor = "";
   private String messageColor = "";
   private String labelColor = "dodgerblue";
   private String textColor = "white";
   private String textBackgroundColor = "black";
   private String inputFieldsetting = "Dark"; 

 

   LightBean() 
   {
        headerColor = "navajowhite";
        litColor = "white";
        messageColor = "navajowhite"; 
        lightMode = "Dark";
        labelColor = "dodgerblue";
        textColor = "white";
        textBackgroundColor = "black"; 
        inputFieldsetting = "Dark"; 

   }

   private void setColors()
   {

          if (this.lightMode.equals("Light"))
          {

               headerColor = "blue";
               litColor = "dodgerblue";
               messageColor = "blue";
               labelColor = "blue";
               textColor = "black";
               textBackgroundColor = "white";  
          }
          if(this.lightMode.equals("Dark"))
          {

               headerColor = "navajowhite";
               litColor = "white";
               messageColor = "navajowhite";
               labelColor = "dodgerblue";
               textColor = "white";
               textBackgroundColor = "black"; 
          }

   }

   
   public String getInputFieldSetting()
   {
        return this.inputFieldsetting;
   }
   public void setInputFieldSetting(String inputFieldSettingValue)
   {
        this.inputFieldsetting = inputFieldSettingValue;
   }

   public String getNavbarClass()
   {
      String darkClass="navbar navbar-dark bg-dark stuck mb-3 bottom-white";
      String lightClass="navbar navbar-light bg-light stuck mb-3 bottom-blue";

      String returnClass = (this.lightMode.equals("Light"))
      ? lightClass : darkClass;

      return returnClass;
   }

   public String getNavClass()
   {
        String darkNavClass="nav-item  black-bar";
        String lightNavClass="nav-item black-bar blue-link";
        String returnClass = (this.lightMode.equals("Light"))
      ? lightNavClass : darkNavClass;

      return returnClass;
   }


   public String FlipTheSwitch() 
   { 
        this.lightMode = (this.lightMode == "Light") ? "Dark" : "Light"; 
        setColors();
        return this.lightMode;
   }

   public void setColorMode(String colorMode)
   {
       this.lightMode = colorMode;
   }

   public String getColorMode()
   {
       return this.lightMode;
   }

   public String getLightMode()
   {
        return this.lightMode;
   }

   public void setLightMode(String lightMode) 
   {
        this.lightMode = lightMode;
   }

   public String getBodyColor()
   {

      return (this.lightMode == "Light") ? "white" : "black";

   } 

   public String getHeaderColor()
   {
       return this.headerColor;
   }
 
   
   public String getHeaderStyle()
   {
       String style = "color:" + this.headerColor;
       return style;
   }

   
   public String getLiteralStyle()
   {
       String style = "color:" + this.litColor;
       return style;
   }

   
   public String getLabelStyle()
   {
       String style = "color:" + this.labelColor;
       return style;
   }

   
   public String getTextStyle()
   {
       // when in Dark mode and input field setting is set to Light 
       // override the text field colors on the text input fields.

         if(this.lightMode.equals("Dark") && inputFieldsetting.equals("Light"))
         {
            
           String style = "color:black;background-color:white";
           return style; 
         }


       String style = "color:" + this.textColor + ";background-color:" + this.textBackgroundColor;
       return style;
   }

    
   public String getMessageStyle()
   {
       String style = "color:" + this.messageColor;
       return style;
   }

   public String getLiteralColor()
   {
        return this.litColor;
   }
    

   public String getMessageColor()
   {
        return this.messageColor;
   }

   public String getBodyStyle()
   {
       String color = (this.lightMode.equals("Dark")) ? "black" : "white";
       String style = "background-color:" + color;
       return style;
   }

   public String getStartTextStyle()
   {
       String color = (this.lightMode.equals("Dark")) ? "gray" : "dodgerblue";
       String style = "color:" + color;
       return style;
   }

   public String getStartLinkStyle()
   { 
       String color = (this.lightMode.equals("Dark")) ? "navajowhite" : "blue";
       String style = "color:" + color;
       return style;
   }

   public String getAboutTextStyle()
   { 
       String color = (this.lightMode.equals("Dark")) ? "white" : "blue";
       String style = "color:" + color;
       return style;
   }

   public String getHistoryStyle(String defaultColor)
   {
       // call with dark mode color to return correct color
       //System.out.println("ghs");
       //System.out.println(defaultColor);
       //System.out.println(this.lightMode);
       if (defaultColor == null)
       {
           return "color:red";
       }
       if (defaultColor.equals("white"))
       {
          // used history headers updated to header blue for light mode
          return (this.lightMode.equals("Dark")) ? "color:white" : "color:blue";
       }
       if (defaultColor.equals("dodgerblue"))
       {
          // used for history data updated to black for light mode
          return (this.lightMode.equals("Dark")) ? "color:dodgerblue" : "color:black";
       }
       if (defaultColor.equals("goldenrod"))
       {
          return (this.lightMode.equals("Dark")) ? "color:goldenrod" : "color:brown";
       }
       if (defaultColor.equals("burleywood"))
       {
          return (this.lightMode.equals("Dark")) ? "color:burleywood" : "color:blue";
       }
       return "color:pink";

   }

   public String getOptionalStyle(String defaultColor, String lightColor)
   {   
       // pass two colors and the correct one will be returned for the color mode  
       // default color is for dark mode.

       String color = (this.lightMode.equals("Dark")) ? defaultColor : lightColor;

       String style = "color:" + color;

       return style;
   }

   
   public String getButtonStyle(String color, String backColor, 
         String lightColor, 
         String lightBackColor)
   {
         String useColor = "";
         String useBackgroundColor = "";
         if(this.lightMode.equals("Dark")) 
         {
             useColor = color;
             useBackgroundColor = backColor; 
         } 
         else
         {
            useColor = lightColor;
            useBackgroundColor = lightBackColor;  
         }

         String style = "color:" + useColor + ";" + "background-color:" + useBackgroundColor;
         return style;
   }   

   public String getHistoryButtonStyle(String color,   
   String lightColor, 
   String lightBorderColor)
{
   String useColor = ""; 
   String useBorderColor = "";
   String style =""; 
   String marginLeft = "margin-left: 10px";
   if(this.lightMode.equals("Dark")) 
   {
       useColor = color;  
       style = "color:" + useColor + ";" + "background-color:black" +
          ";" + "border-color:white" + ";" + marginLeft;
           
   } 
   else
   {
      // light mode set text and border color back color is white.
      useColor = lightColor;
      useBorderColor = lightBorderColor;   
      style = "color:" + useColor + ";" + "background-color: white" + 
           ";" + "border-color:" + useBorderColor + ";" + marginLeft;
   }
 
   return style;
}   
}


    
 