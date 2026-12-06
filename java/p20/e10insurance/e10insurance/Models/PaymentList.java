package p20.e10insurance.e10insurance.Models;

import java.util.ArrayList;
import java.util.List;

import org.springframework.stereotype.Component;


@Component
public class PaymentList { 
 
    private List<Payment> payments; 

    
    /* button action */
    private String buttonAction;

    public PaymentList()
    {
        payments = new ArrayList<Payment>();
    }

    public int GetCount()
    {

        return payments.size();
    }
    
    

    public void setPaymentList(Payment[] payment)
    {
        for(Payment p : payment )
        {
            this.payments.add(p);
        }
    }

    public List<Payment> getPaymentList()
    {
        return this.payments;
    }
    
    public void setButtonAction(String action)
    {
        this.buttonAction = action;
    }

    public String getButtonAction()
    {
        return this.buttonAction;
    }

}
