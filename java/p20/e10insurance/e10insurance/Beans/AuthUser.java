package p20.e10insurance.e10insurance.Beans;

import java.util.Arrays; 
 
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.context.annotation.SessionScope;

import p20.e10insurance.e10insurance.Models.AuthRecord;
 
 
@Component
@SessionScope
public class AuthUser {

     private SessionBean sessionBean;  
   
    @SuppressWarnings("removal")
    private RestTemplate restTemplate; 

     @Value("${E10UrlPrefix:notSet}")
     String urlPrefix;

     AuthUser(SessionBean sessionBean,
        @SuppressWarnings("removal") RestTemplate restTemplate
     ) {
        this.sessionBean = sessionBean;
        this.restTemplate = restTemplate;
     }

     public boolean VerifyUser(String queryString)
     { 
  
         sessionBean.setApplicationUser("");
         //sessionBean.setQueryString("notSet"); 

        // returns null or user if authorized by
        // comparing cookie user/time-stamp
        // to database.

       // System.out.println("query string is:");
        //System.out.println(queryString);

        if (queryString == null || queryString.equals("noParm"))
        {
            //System.out.println("query string is not supplied");
            return false;
        } 

        String decrypted = Decrypt(queryString);

        String queryUser = decrypted.substring(17);

        // changed from 14 to 17 to allow for milliseconds and stamp matching
        // in auth record routine in E20
        String queryTime = decrypted.substring(0,17);

        System.out.println("query User is:" + queryUser);
        System.out.println("query Time is: " + queryTime);

        AuthRecord authRecord = GetAuthRecord(queryUser, queryTime);
        if (authRecord == null)
        {
            //System.out.println("auth record not found");
            return false;
        } 

        sessionBean.setApplicationUser(queryUser);
        //System.out.println("auth record found for user.");

        return true;

        /*  parking JPQL limits subqueries/aggrigates a stored proc must be used for
            not just check existence of user on the auth table */

        /* parking  
        String s = authRecord.getLoginDateTime();
        

        var authTime = s.substring(0,4) + s.substring(5,7) + s.substring(8,10) +
        s.substring(11,13) + s.substring(14,16) + s.substring(17,19);

         System.out.println("fix query before using test here for last record.");

         
         System.out.println("query time is ");
         System.out.println(queryTime);

         System.out.println("auth Time is: " + s);
         System.out.println(authTime);
   

        //int compareLength = 18;
        //String compare_cookie_time = queryTime.substring(0, compareLength);
        //String compare_auth_time = authTime.substring(compareLength, compareLength);

        // users match compare timestamps.
        //boolean result = compare_cookie_time == compare_auth_time;

        // for teting 
       // result = true;
        //

       // if (result == false)
      //  {
       //     return;
      //  } 
     
      var matched = true;
      if( matched == true)
      { 
        
         sessionBean.setApplicationUser(queryUser);  
      } 
   

      return matched;
      * end parking */


     }

      
     private String Decrypt(String rawInput)
     {
        //System.out.println("E10 - decryption");

        if (rawInput == null)
        {
             String warn = "@@@ decrypt has null input  @@@ " ;
             String output = warn;
             return output;
        }

        String offsetValue = rawInput.substring(0,1); // get off set
        String checkNumericValues = "0123456789";
        if (checkNumericValues.indexOf(offsetValue) < 0) 
        {
             String warn = "@@@ [" + offsetValue + "] offsst value not numeric @@@ " ;
             String output = warn;
             return output;
        }

        int offset = Integer.parseInt(offsetValue);
        String input = rawInput.substring(1);

        //System.out.println("raw input: " + rawInput);
        //System.out.println("input: " +  input);
        //System.out.println("offset: " + offset);  
       
        String table = "abcdefghijklmnopqrstuvwxyz1234567890ABCDEFGHIJK";
        int useLength = table.indexOf('0');
        String output = ""; 
      
        for(var i = 0; i < input.length(); i++)
        {   
            String c = input.substring(i, i + 1);
            int position = table.indexOf(c) - offset;
            int out_position = useLength - position - 1;
            if ( out_position > table.length())
            {
                String warn = "@@@ " + out_position + " outside bounds *@@@" ;
                output += warn;
                continue;
            }
            String d = table.substring(out_position, out_position + 1);
            output += d;
        }  
        //System.out.println("decript input " + input);
        //System.out.println("decript output " + output);

        return output;
     }
    

     private AuthRecord GetAuthRecord(String user, String time)
     {

        try
        { 
            final String periods = "...";
            String passedAuthParm = user + periods + time;

            String prefix = urlPrefix; 
            String url = prefix + "/getauthrecord/" + passedAuthParm;
            HttpHeaders headers1 = new HttpHeaders();
            headers1.setAccept(Arrays.asList(MediaType.APPLICATION_JSON));
            HttpEntity <String> entity = new HttpEntity<String>(headers1);
            ResponseEntity<AuthRecord> response = null;


            response = restTemplate.exchange(url,HttpMethod.GET,entity,AuthRecord.class);
            var error = response.getStatusCode() != HttpStatus.FOUND;
            if (error)
            {
                var message = "Unable to read auth record code is: " + response.getStatusCode();
                System.out.println(message);
                return null;
            } 

             AuthRecord authRecord = response.getBody();  
             return authRecord;
        }
        catch(HttpClientErrorException e)
        {
            return null;
        }
        catch(Exception e)
        { 

            return null;
        }   
     }
    
}
