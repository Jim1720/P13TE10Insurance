package p20.e10insurance.e10insurance.Models;

public class CustomerDataItem {

    public String CustomerId; 
    
    public String FirstName;
    
    public String LastName;


    public void SetCustomerId(String CustomerId) {

        this.CustomerId = CustomerId;

    }
    public String getCustomerId() {

        return this.CustomerId;
    }

    
    public void SetCustomerFirstName(String name) {

        this.FirstName = name;

    }

    public String GetCustomerFistName() {

        return this.FirstName;

    }

    public void SetCustomerLastName(String name) {

        this.LastName = name;

    }
     public String GetCustomerLastName() {

        return this.LastName;

    }
 
    
}
