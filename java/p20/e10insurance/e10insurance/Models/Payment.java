package p20.e10insurance.e10insurance.Models;

import org.springframework.stereotype.Component;

@Component
public class Payment {
    
     
    private String claimIdNumber; 
    private String paymentAmount;
    private String paymentDate; 

    public String getClaimIdNumber()
    {
        return claimIdNumber;
    }

    public void setClaimIdNumber(String ClaimIdNumber)
    {
        this.claimIdNumber = ClaimIdNumber;
    }

    public String getPaymentAmount()
    {
        return paymentAmount;
    }

    public void setPaymentAmount(String PaymentAmount)
    {
        this.paymentAmount = PaymentAmount;
    }

    public String getPaymentDate()
    {
        return paymentDate;
    }

    public void setPaymentDate(String PaymentDate)
    {
        this.paymentDate = PaymentDate;
    }

    
}
