package p20.e10insurance.e10insurance.Models; 
import java.util.ArrayList;
import java.util.List; 
import org.springframework.stereotype.Component;

@Component
public class CustomerSelect {

    // this the model for the customer select screen and it 
    // will hold list of customer data items from the CustomerSelectBean
    // and selected plan returned from form. 
    // at this time only the customer id is present in the list but
    // could add first and last name later.

    private String selectedCustomerId;
    private String selectedCustomerName;

    private List<CustomerDataItem> customerDataItems; 

    // constructor
    public CustomerSelect()
    {
        customerDataItems = new ArrayList<CustomerDataItem>(); 
    }  

    // getters and setters

    public void setSelectedCustomerId(String CustomerId)
    {
        selectedCustomerId = CustomerId;
    }
    public String getSelectedCustomerId()
    {
        return selectedCustomerId;
    }

    
    public void setSelectedCustomerName(String name)
    {
        selectedCustomerName = name;
    }
    public String getSelectedCustomerName()
    {
        return selectedCustomerName;
    }

    //  controller loads customer data from CustomerSelectBean
    //  when plan screen is first displayed.

    // controller load section

    public void LoadCustomerList(List<CustomerDataItem> inputCustomerData)
    {
        for (CustomerDataItem d : inputCustomerData)
        {
            customerDataItems.add(d);
        }
    }

    // screen read section

    // screen uses this to load data.
    public List<CustomerDataItem> getCustomerDataItems()
    {
        
        return this.customerDataItems;
    }
 
    
}
