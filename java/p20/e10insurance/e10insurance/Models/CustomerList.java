package p20.e10insurance.e10insurance.Models;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

import org.springframework.stereotype.Component;

@Component
public class CustomerList {

        
    private List<Customer> customers; 

    CustomerList()
    {
        customers = new ArrayList<Customer>();
    }



    public void setCustomerList(Customer[] customers)
    {
        // adjust times from UTC to west coast times

        var westCoastAdjustment = +7;

        for(Customer c : customers )
        {
            String addUserTime = c.getAddUserTime();
            //String dateString = "2013-09-18 20:40:00";
            // note: removed 'T' between date and time; dates coming in with blank 

            String y1 = "1753";
            String y2 = "1900"; 

            String na = "n/a";

            DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss.SSS");
             
            try {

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
                }
                
            }
            catch(Exception e) {

                 String msg = "1. addusertime : could not parse date " + addUserTime;
                 System.out.println(msg);
                 c.setAddUserTime(na);
                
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
                }

            } catch (Exception e)
            {
                String msg = "2. updateusertime : could not parse date " + updateUserTime;
                System.out.println(msg);
                c.setUpdateUserTime(na);

            }

            this.customers.add(c);
        }
    }

    public List<Customer> getCustomersInList()
    {

        return this.customers;
    }

    
}
