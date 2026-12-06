package p20.e10insurance.e10insurance.Models;
  
import java.util.ArrayList;
import java.util.List;

import org.springframework.stereotype.Component; 

@Component
public class ExtendedCustomers {
    
    
    private List<ExtendedCustomer> extendedCustomers; 
    private String buttonAction; 
    private String pinCustId;

    ExtendedCustomers()
    {
        extendedCustomers = new ArrayList<ExtendedCustomer>();
    }

    public void setButtonAction(String value)
    {
        this.buttonAction = value;
    }

    public String getButtonAction()
    {
        return this.buttonAction;
    }

    public void setPinCustId(String value)
    {
        this.pinCustId = value;
    }

    public String getPinCustId()
    {
        return this.pinCustId;
    }

    // load display data
    public void setExtendedCustomers(ExtendedCustomer[] extendedCustomer)
    {
        // clear the list first object still in the pool

        this.extendedCustomers.clear();

        for(ExtendedCustomer c : extendedCustomer )
        {
            this.extendedCustomers.add(c);
        }
    }

    // html (template) reads display data
    public List<ExtendedCustomer> getExtendedCustomers()
    {
        return this.extendedCustomers;
    }

    
}
