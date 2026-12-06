package p20.e10insurance.e10insurance.Controllers;
 
  
//import java.time.LocalDateTime;
//import java.time.format.DateTimeFormatter;
import java.util.Arrays; 
 
import org.springframework.beans.factory.annotation.Value; 
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity; 
import org.springframework.stereotype.Controller;
import org.springframework.ui.ExtendedModelMap;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestTemplate;

import p20.e10insurance.e10insurance.Beans.LightBean;
import p20.e10insurance.e10insurance.Beans.SessionBean; 
import p20.e10insurance.e10insurance.Models.ExtendedCustomer; 
import p20.e10insurance.e10insurance.Models.ExtendedCustomers; 

@Controller
public class CustomerListController 
{ 

        @Value("${E10UrlPrefix:notSet}")
        String urlPrefix;   

        @SuppressWarnings("removal")
        private final RestTemplate restTemplate;
             
        private final SessionBean sessionBean;   
  
        private final LightBean lightBean;
   
        private final ExtendedCustomers extendedCustomers; 

        CustomerListController(@SuppressWarnings("removal") RestTemplate restTemplate,
            SessionBean sessionBean, 
            LightBean lightBean,
            ExtendedCustomers extendedCustomers
        )
        {
            this.restTemplate = restTemplate;
            this.sessionBean = sessionBean; 
            this.lightBean = lightBean;
            this.extendedCustomers = extendedCustomers;
        }
                
        @RequestMapping(value = "/listcustomers", method = RequestMethod.GET)
        public String ActionDisplay(Model model, 
               @ModelAttribute ExtendedModelMap extendedCustomerList)
        {  
            
            try { 

            if(!sessionBean.isAdminSignedIn())
            {
               // shows must be signed in screen with
               // a button to return to start 
               // valid signin check  
               model.addAttribute("CustomerList",extendedCustomerList);
               sessionBean.SetRedirect("/unauth");  
               return "layout";
            }  
   
            sessionBean.setScreen("/listcustomers"); 
          
 
           /* provide section color and data color for each section of the screen 
              based on light mode */

             String sectionLightColor = "Color: black";
             String sectionDarkColor = "Color: white";
             String dataLightColor = "Color: dodgerblue";
             String dataDarkColor = "Color: blue";

            String lightMode = lightBean.getLightMode();

            String sectionColorStyle = (lightMode == "Light") ? sectionLightColor: sectionDarkColor;
            String dataColorStyle = (lightMode == "Light") ? dataLightColor : dataDarkColor;

            model.addAttribute(sectionColorStyle, dataColorStyle); 
            model.addAttribute(dataColorStyle, dataColorStyle);
            
            //*= = = = = = = call server to add custome and check results - - - -  
            String prefix = urlPrefix;  
 
            String custId = sessionBean.getCustomerListCustId();

            // debug
            System.out.println("custId search value: " + custId + ".");
             
            String url = prefix + "/custext/" + custId; 

            HttpHeaders headers = new HttpHeaders();
            headers.setAccept(Arrays.asList(MediaType.APPLICATION_JSON)); 
            HttpEntity <String> entity = new HttpEntity<String>(headers);
            ResponseEntity<ExtendedCustomer[]> response = null;

            // ref: https://www.baeldung.com/spring-rest-template-list
   
            try
            {  
                response = restTemplate.exchange(url,HttpMethod.GET,entity,
                           ExtendedCustomer[].class);
                            
                var error = response.getStatusCode() != HttpStatus.FOUND;
                if (error)
                {
                    var message = "Unable to read extended customers: " + response.getStatusCode();
                    //model.addAttribute("Signin", signin);
                    sessionBean.SetMessage(message);
                    return "layout";
                } 
            }
            catch(HttpClientErrorException e)
            {
                   //* - - - no customers - - - - - 
                   sessionBean.SetMessage("No Customers Found");
                   sessionBean.SetRedirect("/adminaction");
                   return "layout";
   
            }
            catch(Exception e)
            {
    
                if(response == null)
                {
                     // can not connect to server. 
                    var message = "unable to read customers - 3.";
                    sessionBean.SetRedirect("/adminaction");
                    //model.addAttribute("Signin", signin);
                    sessionBean.SetMessage(message);
                    return "layout";
                }
    
                // can not connect to server.
                var message = "unable to read customers - 4.";
                sessionBean.SetRedirect("/adminaction");
                //model.addAttribute("Signin", signin);
                sessionBean.SetMessage(message);
                return "layout";
    
           }
   
           if(response.getBody() == null)
           {
                // can not connect to server.
                var message = "unable to read customers - 5.";
                sessionBean.SetRedirect("/adminaction");
                //model.addAttribute("Signin", signin);
                sessionBean.SetMessage(message);
                return "layout";
           }
   
           ExtendedCustomer[] extendedCustomersList = response.getBody();  

           //var westCoastAdjustment = +7;

           var priorCustId = ""; 

           //int count = 1;
           //System.out.println("");
           //for(ExtendedCustomer a: extendedCustomersList)
           //{
           //    System.out.println(count + " customer: " + a.getCustId() + " claim:" + a.getClaimIdNumber()); 
           //}
           //System.out.println("");

           for(ExtendedCustomer c : extendedCustomersList)
           { 
               c.setCustId(c.getCustId().trim());
               // each record has custmer and claim data only
               // show the customer data one time do this by
               // using the custId field 

               System.out.println("loop: extended customer data:");
               System.out.println(c);
               System.out.println("");

               boolean firstCustIdIngroup = (c.getCustId().trim().equals(priorCustId) == false);
               if(firstCustIdIngroup)
               {
                    c.setShow("Yes");
               }
               else
               {
                    c.setShow("No");
               }
               priorCustId = c.getCustId().trim();

               

                //String addUserTime = c.getAddUserTime();
                //String dateString = "2013-09-18 20:40:00";
                // note: removed 'T' between date and time; dates coming in with blank 

                //String y1 = "1753";
                //String y2 = "1900"; 

                //String na = "n/a";

                //DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss.S");

                //boolean breakLoopBadData = false;
                    
                /* parking   try {

                    // skip 1753 and 1900 dates...
                    // debug
                    //int x = addUserTime.indexOf(y1);
                    //int y = addUserTime.indexOf(y2);
                    if(addUserTime.indexOf(y1) == -1  && addUserTime.indexOf(y2) == -1 )
                    { 
                        LocalDateTime a = LocalDateTime.parse(addUserTime, formatter);
                        LocalDateTime  adjusted_a = a.minusHours(westCoastAdjustment); 
                        String a2 = adjusted_a.format(formatter);
                        c.setAddUserTime(a2);
                        c.setAddUserTime(formatDate(c.getAddUserTime()));
                    }
                    
                }
                catch(Exception e) {

                    String msg = "1. addusertime : could not parse date " + addUserTime;
                    System.out.println(msg);
                    c.setAddUserTime(na);
                    breakLoopBadData = true;
                    
                }

                if(breakLoopBadData)
                {
                    System.out.println("skipping loop bad add user time");
                    continue;
                } 
                
                String updateUserTime = c.getUpdateUserTime(); 

                try { 
                    // debug
                    //int z = updateUserTime.indexOf(y1);
                    //int w = updateUserTime.indexOf(y2);
                    if(updateUserTime.indexOf(y1) == -1 && updateUserTime.indexOf(y2) == -1 )
                    {   

                        //String dateString = "2013-09-18 20:40:00";
                        // DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss.SSS");
                        LocalDateTime b = LocalDateTime.parse(updateUserTime, formatter);
                        LocalDateTime adjusted_b = b.minusHours(westCoastAdjustment); 
                        String b2 = adjusted_b.format(formatter);
                        c.setUpdateUserTime(b2);

                        c.setUpdateUserTime(formatDate(c.getUpdateUserTime()));
                    }

                } catch (Exception e)
                {
                    String msg = "2. updateusertime : could not parse date " + updateUserTime;
                    System.out.println(msg);
                    c.setUpdateUserTime(na);

                }
                end park */

                
                c.setCustFirst(c.getCustFirst().trim() + ' ' + c.getCustLast().trim());
                //c.setCustLast(c.getCustLast().trim());
                c.setAddUser((c.getAddUser().trim()));
                c.setAddUserTime(formatDate(c.getAddUserTime()).trim());
                c.setAddApp(c.getAddApp().trim());
                c.setUpdateUser(c.getUpdateUser().trim());
                c.setUpdateUserTime(formatDate(c.getUpdateUserTime()).trim());
                c.setUpdateApp(c.getUpdateApp().trim());

                c.setAppId(c.getAppId().trim()); 
                c.setCustPhone(c.getCustPhone().trim());
                c.setCustEmail(c.getCustEmail().trim());
                c.setCustPassword(c.getCustPassword().trim());

                c.setCustAddr1(c.getCustAddr1().trim() + ' ' +
                c.getCustAddr2().trim() + ' ' +
                c.getCustCity().trim() + ' ' +
                c.getCustState().trim() + ' ' +
                c.getCustZip().trim());

                /*
                 * 
                 *   logic for 0 claims
                 *   logic for claim dates
                 */

                var claimsPresent = c.getClaimIdNumber() == null ? false : true;
                c.setClaimsPresent(claimsPresent);
                if(claimsPresent)
                { 
                    c.setClaimIdNumber(c.getClaimIdNumber().trim());
                    c.setClaimDescription(c.getClaimDescription().trim());
                    c.setPatientFirst(c.getPatientFirst().trim() + ' ' + c.getPatientLast().trim());
                    c.setPatientFirst(c.getPatientFirst().trim());
                    c.setPatientLast(c.getPatientLast().trim());
                    String status = c.getClaimStatus().trim();
                    var type = "Unknown";
                    var inputType = c.getClaimType().trim();
                    switch(inputType)
                    { 
                        case "m":
                          type = "Medical";
                          break;
                        case "d":
                           type = "Dental";
                           break;
                        case "v":
                           type = "Vision";
                           break;
                        case "x":
                            type = "Drug";
                            break; 
                    }
                    c.setClaimType(type + " " + status);
                    c.setService(c.getService().trim());
                    c.setPlanId(c.getPlanId().trim());

                    c.setCAddUser((c.getCAddUser().trim()));
                    c.setCAddUserTime(formatDate(c.getCAddUserTime()).trim());
                    c.setCAddApp(c.getCAddApp().trim());
                    c.setCUpdateUser(c.getCUpdateUser().trim());
                    c.setCUpdateUserTime(formatDate(c.getCUpdateUserTime()).trim());
                    c.setCUpdateApp(c.getCUpdateApp().trim());
                }

                /* format customer dates */

                /* if claims present - format claim dates  */

                // debug display
                System.out.println("--- row --");
                System.out.println(" cust " + c.getCustId() + " claim " + c.getClaimIdNumber());
                System.out.println("");

                // set screen literals 
                var currentPin = sessionBean.getPinCustId();
                var pinLit = (currentPin.equals("")) ? "Pinned Off" : "Pinned On";
                sessionBean.setPinLit(pinLit);
                //
                var currentStamps = sessionBean.getShowStamps();
                var stampLit = (currentStamps == "Yes") ? "Show Stamps On" : "Show Stamps Off";
                sessionBean.setShowStampLit(stampLit);
              
           }

           // load screen display object - history 
           extendedCustomers.setExtendedCustomers(extendedCustomersList); 

            // load screen display object -customer list
              
            model.addAttribute("extendedcustomers", extendedCustomers); 
            
            sessionBean.SetMessage("");
            sessionBean.SetRedirect("/listcustomers");
            return "layout"; 

        } catch (Exception e) {

                System.out.println("Exeption in cust extension:");
                System.out.println(e.getMessage());
                System.out.println(e);

                var message = "unable to read customers - 5.";
                sessionBean.SetRedirect("/adminaction");
                //model.addAttribute("Signin", signin);
                sessionBean.SetMessage(message);
                return "layout";
            }

            
       
        }

        @RequestMapping(value = "/listcustomers", method = RequestMethod.POST)
        public String adjustment(Model model, @ModelAttribute ExtendedCustomers extendedCustomers)
        {   
            if(!sessionBean.isAdminSignedIn())
            {
               // shows must be signed in screen with
               // a button to return to start 
               // valid signin check   
               sessionBean.SetRedirect("/unauth");  
               return "layout";
            }   

            sessionBean.setScreen("/listcustomers"); 

            // change display based on selected button
            // javascript sets button action 
            
            var buttonAction = extendedCustomers.getButtonAction();  

            if(buttonAction.equals(""))
            {
                // when invalid value keyed...
                System.out.println("3. warning: button action is empty");
                model.addAttribute("extendedcustomers", extendedCustomers); 
                // this should not happen not using message here

                // use focus so we can reposition at the claim being paid...
                sessionBean.SetRedirect("/listcustomers");
                return "layout";
            }

            
            // process display setting changes
            var yes = "Yes";
            var no = "No"; 
 
          
            //
            // extended customers has 2 fields map from hidden fields - 
            // pinCustId and buttonAction
            //
            var customerIdOnThePinButton = extendedCustomers.getPinCustId();
            var currentPin = sessionBean.getPinCustId();
            var pinned = (currentPin.equals("")) ? no : yes;
            var newStamps = "";


            switch(buttonAction)
            {
                // manipulate summary and detail claim lines - turn on or off
                case "summary": 
                    sessionBean.setClaimSummary(yes);
                    sessionBean.setClaimDetail(no);
                    break;
                case "detail":
                    sessionBean.setClaimSummary(no);
                    sessionBean.setClaimDetail(yes);
                    break;
                case "none":
                    sessionBean.setClaimSummary(no);
                    sessionBean.setClaimDetail(no);
                    break;

                // show or hide stamps
                case "stamps":
                    var currentStamps = sessionBean.getShowStamps();
                     newStamps = (currentStamps == yes) ? no : yes;
                     sessionBean.setShowStamps(newStamps);
                     break;
                    
                // pin or unpin -- 
                case "pin": 
                      
                    if(pinned == yes)
                    { 
                        // turn pin off
                        sessionBean.setPinCustId("");   
                    }
                    else 
                    { 
                         // turn pin on
                         sessionBean.setPinCustId(customerIdOnThePinButton);  
                    } 
                    break;

                default:
                     break;
            } 

             model.addAttribute("extendedcustomers", extendedCustomers); 
             sessionBean.SetRedirect("/listcustomers");
             return "redirect:/listcustomers";
          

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
